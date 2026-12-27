package com.example.mycity.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.mycity.R

/**
 * Категории путеводителя. Модель не зависит от Compose: здесь только
 * идентификаторы строк и изображений.
 */
enum class PlaceCategory(
    @StringRes val titleRes: Int,
    @StringRes val shortTitleRes: Int,
    @StringRes val taglineRes: Int
) {
    RESTAURANTS(R.string.category_restaurants, R.string.nav_restaurants, R.string.tagline_restaurants),
    PARKS(R.string.category_parks, R.string.nav_parks, R.string.tagline_parks),
    COFFEE(R.string.category_coffee, R.string.nav_coffee, R.string.tagline_coffee),
    CINEMAS(R.string.category_cinemas, R.string.nav_cinemas, R.string.tagline_cinemas),
    SHOPPING(R.string.category_shopping, R.string.nav_shopping, R.string.tagline_shopping)
}

/**
 * Неизменяемое описание интересного места города.
 */
data class Place(
    val id: String,
    val category: PlaceCategory,
    @DrawableRes val imageRes: Int,
    @StringRes val nameRes: Int,
    @StringRes val summaryRes: Int,
    @StringRes val addressRes: Int,
    val rating: Double
)
