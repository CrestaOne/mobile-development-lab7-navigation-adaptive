package com.example.mycity.ui

import com.example.mycity.data.Place
import com.example.mycity.data.PlaceCategory

/**
 * Единое неизменяемое состояние приложения.
 */
data class MyCityUiState(
    val selectedCategory: PlaceCategory = PlaceCategory.RESTAURANTS,
    val selectedPlace: Place? = null
)
