package com.example.mycity.data

import com.example.mycity.R

/**
 * Локальный источник данных. В реальном приложении его можно заменить
 * репозиторием без изменения UI-слоя.
 */
object LocalPlacesDataProvider {

    val places: List<Place> = listOf(
        Place(
            "bereg", PlaceCategory.RESTAURANTS, R.drawable.rest_1,
            R.string.place_bereg_name, R.string.place_bereg_summary,
            R.string.place_bereg_address, 4.8
        ),
        Place(
            "taiga", PlaceCategory.RESTAURANTS, R.drawable.rest_2,
            R.string.place_taiga_name, R.string.place_taiga_summary,
            R.string.place_taiga_address, 4.7
        ),
        Place(
            "pasta", PlaceCategory.RESTAURANTS, R.drawable.rest_3,
            R.string.place_pasta_name, R.string.place_pasta_summary,
            R.string.place_pasta_address, 4.6
        ),
        Place(
            "east", PlaceCategory.RESTAURANTS, R.drawable.rest_4,
            R.string.place_east_name, R.string.place_east_summary,
            R.string.place_east_address, 4.5
        ),
        Place(
            "pine_forest", PlaceCategory.PARKS, R.drawable.park_1,
            R.string.place_bor_name, R.string.place_bor_summary,
            R.string.place_bor_address, 4.9
        ),
        Place(
            "autumn_park", PlaceCategory.PARKS, R.drawable.park_2,
            R.string.place_autumn_park_name, R.string.place_autumn_park_summary,
            R.string.place_autumn_park_address, 4.7
        ),
        Place(
            "botanical", PlaceCategory.PARKS, R.drawable.park_3,
            R.string.place_botanical_name, R.string.place_botanical_summary,
            R.string.place_botanical_address, 4.8
        ),
        Place(
            "sculpture_park", PlaceCategory.PARKS, R.drawable.park_4,
            R.string.place_sculpture_park_name, R.string.place_sculpture_park_summary,
            R.string.place_sculpture_park_address, 4.6
        ),
        Place(
            "grains", PlaceCategory.COFFEE, R.drawable.coffee_1,
            R.string.place_grains_name, R.string.place_grains_summary,
            R.string.place_grains_address, 4.8
        ),
        Place(
            "steam", PlaceCategory.COFFEE, R.drawable.coffee_2,
            R.string.place_steam_name, R.string.place_steam_summary,
            R.string.place_steam_address, 4.7
        ),
        Place(
            "morning", PlaceCategory.COFFEE, R.drawable.coffee_3,
            R.string.place_morning_name, R.string.place_morning_summary,
            R.string.place_morning_address, 4.5
        ),
        Place(
            "premiere", PlaceCategory.CINEMAS, R.drawable.cinema_1,
            R.string.place_premiere_name, R.string.place_premiere_summary,
            R.string.place_premiere_address, 4.7
        ),
        Place(
            "illusion", PlaceCategory.CINEMAS, R.drawable.cinema_2,
            R.string.place_illusion_name, R.string.place_illusion_summary,
            R.string.place_illusion_address, 4.8
        ),
        Place(
            "open_screen", PlaceCategory.CINEMAS, R.drawable.cinema_3,
            R.string.place_open_screen_name, R.string.place_open_screen_summary,
            R.string.place_open_screen_address, 4.9
        ),
        Place(
            "gallery", PlaceCategory.SHOPPING, R.drawable.mall_1,
            R.string.place_gallery_name, R.string.place_gallery_summary,
            R.string.place_gallery_address, 4.6
        ),
        Place(
            "northern", PlaceCategory.SHOPPING, R.drawable.mall_2,
            R.string.place_northern_name, R.string.place_northern_summary,
            R.string.place_northern_address, 4.5
        ),
        Place(
            "river_quarter", PlaceCategory.SHOPPING, R.drawable.mall_3,
            R.string.place_river_quarter_name, R.string.place_river_quarter_summary,
            R.string.place_river_quarter_address, 4.6
        )
    )

    fun placesFor(category: PlaceCategory): List<Place> =
        places.filter { it.category == category }

    fun findPlace(id: String): Place? = places.firstOrNull { it.id == id }
}
