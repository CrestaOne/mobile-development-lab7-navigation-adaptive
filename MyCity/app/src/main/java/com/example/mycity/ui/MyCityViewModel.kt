package com.example.mycity.ui

import androidx.lifecycle.ViewModel
import com.example.mycity.data.LocalPlacesDataProvider
import com.example.mycity.data.Place
import com.example.mycity.data.PlaceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel — единственный владелец выбранной категории и места.
 * UI отправляет события вверх и рисует только то, что пришло из StateFlow.
 */
class MyCityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MyCityUiState())
    val uiState: StateFlow<MyCityUiState> = _uiState.asStateFlow()

    fun onCategorySelected(category: PlaceCategory) {
        _uiState.update { state ->
            if (state.selectedCategory == category && state.selectedPlace == null) {
                state
            } else {
                state.copy(selectedCategory = category, selectedPlace = null)
            }
        }
    }

    fun onPlaceSelected(place: Place) {
        _uiState.update { state ->
            state.copy(selectedCategory = place.category, selectedPlace = place)
        }
    }

    fun onPlaceSelectedById(placeId: String) {
        val place = LocalPlacesDataProvider.findPlace(placeId) ?: return
        onPlaceSelected(place)
    }

    fun clearSelectedPlace() {
        _uiState.update { it.copy(selectedPlace = null) }
    }
}
