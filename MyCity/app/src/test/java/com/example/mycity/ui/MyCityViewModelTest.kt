package com.example.mycity.ui

import com.example.mycity.data.LocalPlacesDataProvider
import com.example.mycity.data.PlaceCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MyCityViewModelTest {

    @Test
    fun initialState_restaurantsWithoutSelectedPlace() {
        val state = MyCityViewModel().uiState.value
        assertEquals(PlaceCategory.RESTAURANTS, state.selectedCategory)
        assertNull(state.selectedPlace)
    }

    @Test
    fun onCategorySelected_updatesCategoryAndClearsPlace() {
        val viewModel = MyCityViewModel()
        viewModel.onPlaceSelected(LocalPlacesDataProvider.places.first())
        viewModel.onCategorySelected(PlaceCategory.PARKS)
        val state = viewModel.uiState.value
        assertEquals(PlaceCategory.PARKS, state.selectedCategory)
        assertNull(state.selectedPlace)
    }

    @Test
    fun onPlaceSelected_storesPlaceAndItsCategory() {
        val viewModel = MyCityViewModel()
        val place = LocalPlacesDataProvider.placesFor(PlaceCategory.CINEMAS).last()
        viewModel.onPlaceSelected(place)
        val state = viewModel.uiState.value
        assertEquals(PlaceCategory.CINEMAS, state.selectedCategory)
        assertEquals(place.id, state.selectedPlace?.id)
    }

    @Test
    fun onPlaceSelectedById_resolvesPlaceFromDataLayer() {
        val viewModel = MyCityViewModel()
        viewModel.onPlaceSelectedById("gallery")
        val state = viewModel.uiState.value
        assertEquals(PlaceCategory.SHOPPING, state.selectedCategory)
        assertEquals("gallery", state.selectedPlace?.id)
    }

    @Test
    fun clearSelectedPlace_keepsCategory() {
        val viewModel = MyCityViewModel()
        viewModel.onCategorySelected(PlaceCategory.COFFEE)
        viewModel.onPlaceSelectedById("morning")
        viewModel.clearSelectedPlace()
        val state = viewModel.uiState.value
        assertEquals(PlaceCategory.COFFEE, state.selectedCategory)
        assertNull(state.selectedPlace)
    }

    @Test
    fun dataProvider_containsAtLeastThreePlacesInEveryCategory() {
        assertEquals(5, PlaceCategory.entries.size)
        PlaceCategory.entries.forEach { category ->
            val places = LocalPlacesDataProvider.placesFor(category)
            assert(places.size in 3..5) { "Ожидалось от 3 до 5 мест в категории $category" }
            assert(places.all { it.category == category })
        }
        assertEquals(17, LocalPlacesDataProvider.places.size)
    }
}
