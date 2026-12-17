package com.example.rewear.ui.viewmodel

data class ClothingFilters(
    val category: String? = null,
    val color: String? = null,
    val season: String? = null, // "Wiosna", "Lato", "Jesień", "Zima"
    val isClean: Boolean? = null
)