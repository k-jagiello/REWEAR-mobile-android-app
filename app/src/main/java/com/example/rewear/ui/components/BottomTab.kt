package com.example.rewear.ui.components

import androidx.annotation.DrawableRes
import com.example.rewear.R

enum class BottomTab(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    WARDROBE("wardrobe", "Garderoba", R.drawable.garderoba),
    CREATOR("creator", "Kreator", R.drawable.kreator),
    ASSISTANT("assistant", "Asystent", R.drawable.asystant),
    MAP("map", "Mapa", R.drawable.map),
    PROFILE("profile", "Konto", R.drawable.konto)
}