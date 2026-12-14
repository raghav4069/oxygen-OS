package com.oxygen.experience.data

import android.graphics.drawable.Drawable

/**
 * Lightweight, UI-facing representation of an installed, launchable app.
 * Deliberately holds a resolved Drawable (not a resource id) because icons
 * come from arbitrary installed packages, not our own resources.
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable,
    val isSystemApp: Boolean,
)
