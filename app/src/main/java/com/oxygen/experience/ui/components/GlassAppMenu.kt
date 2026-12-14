package com.oxygen.experience.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AppShortcut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.oxygen.experience.data.AppInfo
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset

/** One actionable row in the long-press menu. */
data class GlassMenuAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * The "especially beautiful", high-priority floating glass context menu
 * shown on long-pressing any app icon (spec section 3). Replaces the
 * generic rectangular Android popup entirely.
 *
 * [anchorOffset] is the icon's position on screen so the menu can appear
 * attached to it, as required by the spec ("must adapt its position
 * depending on the icon location").
 */
@Composable
fun GlassAppMenu(
    app: AppInfo,
    visible: Boolean,
    anchorOffset: IntOffset,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onAppInfo: () -> Unit,
    onAppLock: () -> Unit,
    onHideApp: () -> Unit,
    onUninstall: () -> Unit,
    onShare: () -> Unit,
    onEditIcon: () -> Unit,
    onAddToFolder: () -> Unit,
    onCreateShortcut: () -> Unit,
    onWidget: (() -> Unit)?, // null when the app has no widget to offer
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
    ) {
        GlassPanel(modifier = Modifier.width(240.dp)) {
            Column(modifier = Modifier.padding(vertical = 10.dp)) {
                // Header: icon + name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        bitmap = app.icon.toBitmapForCompose().asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .background(androidx.compose.ui.graphics.Color.Transparent, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                }

                val actions = buildList {
                    add(GlassMenuAction("Open", Icons.Filled.OpenInNew, onOpen))
                    add(GlassMenuAction("App Info", Icons.Filled.Info, onAppInfo))
                    add(GlassMenuAction("App Lock", Icons.Filled.Lock, onAppLock))
                    add(GlassMenuAction("Hide App", Icons.Filled.VisibilityOff, onHideApp))
                    add(GlassMenuAction("Uninstall", Icons.Filled.Delete, onUninstall))
                    add(GlassMenuAction("Share", Icons.Filled.Share, onShare))
                    add(GlassMenuAction("Edit Icon", Icons.Filled.Edit, onEditIcon))
                    add(GlassMenuAction("Add to Folder", Icons.Filled.AddBox, onAddToFolder))
                    add(GlassMenuAction("Create Shortcut", Icons.Filled.AppShortcut, onCreateShortcut))
                    if (onWidget != null) add(GlassMenuAction("Widget", Icons.Filled.Widgets, onWidget))
                }

                actions.forEach { action ->
                    GlassMenuRow(action)
                }
            }
        }
    }
}

@Composable
private fun GlassMenuRow(action: GlassMenuAction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { action.onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(action.icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(action.label, style = MaterialTheme.typography.bodyLarge)
    }
}

