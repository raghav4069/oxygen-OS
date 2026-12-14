package com.oxygen.experience.ui.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oxygen.experience.data.AppInfo
import com.oxygen.experience.ui.components.GlassAppMenu
import com.oxygen.experience.ui.components.toBitmapForCompose
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel()
    val apps by viewModel.apps.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var menuTarget by remember { mutableStateOf<AppInfo?>(null) }
    var menuAnchor by remember { mutableStateOf(IntOffset.Zero) }
    var infoTarget by remember { mutableStateOf<AppInfo?>(null) }

    Box(
        modifier = modifier
            .background(
                // Placeholder wallpaper gradient. Replace with the real
                // Wallpaper Manager bitmap once the Personalization module
                // (section 11) lands — BlurUtils already expects a Bitmap
                // source and will slot straight in.
                Brush.verticalGradient(listOf(Color(0xFF1B1035), Color(0xFF0A0A12)))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ClockHeader(modifier = Modifier.padding(top = 56.dp, start = 24.dp, end = 24.dp))

            SearchBar(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        var iconOffset by remember { mutableStateOf(IntOffset.Zero) }
                        AppIcon(
                            app = app,
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    iconOffset = IntOffset(pos.x.toInt(), pos.y.toInt())
                                }
                                .combinedClickable(
                                    onClick = { viewModel.launchApp(app.packageName) },
                                    onLongClick = {
                                        menuAnchor = iconOffset
                                        menuTarget = app
                                    }
                                )
                        )
                    }
                }
            }

            Dock(apps = apps.take(5), onLaunch = viewModel::launchApp)
        }

        menuTarget?.let { app ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    ) { menuTarget = null }
            ) {
                Box(
                    modifier = Modifier.offset {
                        // Anchor roughly below-right of the long-pressed icon;
                        // clamped so the panel never renders off-screen.
                        IntOffset(
                            (menuAnchor.x).coerceAtMost(240),
                            (menuAnchor.y + 60),
                        )
                    }
                ) {
                    GlassAppMenu(
                        app = app,
                        visible = true,
                        anchorOffset = menuAnchor,
                        onDismiss = { menuTarget = null },
                        onOpen = { viewModel.launchApp(app.packageName); menuTarget = null },
                        onAppInfo = { infoTarget = app; menuTarget = null },
                        onAppLock = { toast(context, "App Lock module: next build"); menuTarget = null },
                        onHideApp = { toast(context, "Hide App: next build"); menuTarget = null },
                        onUninstall = { uninstall(context, app.packageName); menuTarget = null },
                        onShare = { share(context, app); menuTarget = null },
                        onEditIcon = { toast(context, "Edit Icon: Personalization module, next build"); menuTarget = null },
                        onAddToFolder = { toast(context, "Folders: next build"); menuTarget = null },
                        onCreateShortcut = { toast(context, "Shortcut: next build"); menuTarget = null },
                        onWidget = null,
                    )
                }
            }
        }

        infoTarget?.let { app ->
            com.oxygen.experience.ui.appinfo.AppInfoScreen(
                app = app,
                onDismiss = { infoTarget = null },
            )
        }
    }
}

@Composable
private fun ClockHeader(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(Date()) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    Column(modifier = modifier) {
        Text(
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
        )
        Text(
            text = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.75f),
        )
    }
}

@Composable
private fun SearchBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.12f)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            "  Search apps",
            color = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

@Composable
private fun AppIcon(app: AppInfo, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(4.dp),
    ) {
        Image(
            bitmap = app.icon.toBitmapForCompose().asImageBitmap(),
            contentDescription = app.label,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp)),
        )
        Text(
            text = app.label,
            color = Color.White,
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun Dock(apps: List<AppInfo>, onLaunch: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.10f)),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            apps.forEach { app ->
                Image(
                    bitmap = app.icon.toBitmapForCompose().asImageBitmap(),
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                            .clickable { onLaunch(app.packageName) },
                )
            }
        }
    }
}

private fun toast(context: android.content.Context, msg: String) =
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

private fun uninstall(context: android.content.Context, packageName: String) {
    val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun share(context: android.content.Context, app: AppInfo) {
    // Third-party apps can't export another app's APK without special
    // permissions on Android 10 — sharing the Play Store link is the
    // real, working equivalent stock launchers use.
    val playStoreUrl = "https://play.google.com/store/apps/details?id=${app.packageName}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, playStoreUrl)
    }
    context.startActivity(Intent.createChooser(intent, "Share ${app.label}").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    })
}
