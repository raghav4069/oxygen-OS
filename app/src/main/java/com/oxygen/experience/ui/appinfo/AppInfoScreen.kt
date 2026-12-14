package com.oxygen.experience.ui.appinfo

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oxygen.experience.data.AppInfo
import com.oxygen.experience.data.AppRepository
import com.oxygen.experience.ui.components.GlassPanel
import com.oxygen.experience.ui.components.toBitmapForCompose
import java.text.DateFormat
import java.util.Date

/**
 * Full-screen glass App Info surface (spec section 4). Every value shown
 * here is read live from PackageManager — nothing is mocked. Actions the
 * platform doesn't let a normal third-party app perform on Android 10
 * (Force Stop, per-category storage/battery breakdowns) deep-link to the
 * real native Settings page instead of faking a result — see section 15's
 * "Native Settings shortcut" status.
 */
@Composable
fun AppInfoScreen(app: AppInfo, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val packageInfo = remember(app.packageName) {
        runCatching { repository.getPackageInfo(app.packageName) }.getOrNull()
    }
    val permissions = remember(app.packageName) {
        runCatching { repository.getRequestedPermissions(app.packageName) }.getOrDefault(emptyList())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss), // tap outside to dismiss
    ) {
        GlassPanel(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp)
                .clickable(enabled = false) {}, // swallow clicks so the panel itself doesn't dismiss
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        bitmap = app.icon.toBitmapForCompose().asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)),
                    )
                    Spacer(Modifier.size(14.dp))
                    Column {
                        Text(app.label, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            app.packageName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                }

                Spacer(Modifier.size(20.dp))

                InfoRow("Version", packageInfo?.versionName ?: "Unavailable")
                InfoRow(
                    "Installed",
                    packageInfo?.firstInstallTime?.let { DateFormat.getDateInstance().format(Date(it)) } ?: "Unavailable"
                )
                InfoRow("System app", if (app.isSystemApp) "Yes" else "No")

                Spacer(Modifier.size(20.dp))
                Text("Permissions requested", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(8.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    if (permissions.isEmpty()) {
                        item { Text("None declared", color = Color.White.copy(alpha = 0.6f)) }
                    }
                    items(permissions) { perm ->
                        Text(
                            perm.substringAfterLast('.'),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.size(12.dp))
                ActionButton("Open") {
                    repository.getLaunchIntent(app.packageName)?.let { context.startActivity(it) }
                    onDismiss()
                }
                ActionButton("Open native App Info") {
                    openNativeAppInfo(context, app.packageName); onDismiss()
                }
                ActionButton("Uninstall") {
                    context.startActivity(
                        Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    onDismiss()
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color.White.copy(alpha = 0.6f))
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label)
    }
}

private fun openNativeAppInfo(context: android.content.Context, packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:$packageName")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}
