package com.example.lunchtray.ui

import com.example.lunchtray.datasource.DataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OrderViewModelTest {

    @Test
    fun initialState_isEmpty() {
        val state = OrderViewModel().uiState.value
        assertNull(state.entree)
        assertNull(state.sideDish)
        assertNull(state.accompaniment)
        assertEquals(0.0, state.itemTotalPrice, 0.0001)
        assertEquals(0.0, state.orderTax, 0.0001)
        assertEquals(0.0, state.orderTotalPrice, 0.0001)
    }

    @Test
    fun selectingAllCourses_calculatesTaxAndTotal() {
        val viewModel = OrderViewModel()
        val entree = DataSource.entreeMenuItems.first() // 7.00
        val side = DataSource.sideDishMenuItems.first() // 2.50
        val extra = DataSource.accompanimentMenuItems.first() // 0.50

        viewModel.updateEntree(entree)
        viewModel.updateSideDish(side)
        viewModel.updateAccompaniment(extra)

        val state = viewModel.uiState.value
        assertEquals(10.0, state.itemTotalPrice, 0.0001)
        assertEquals(0.8, state.orderTax, 0.0001)
        assertEquals(10.8, state.orderTotalPrice, 0.0001)
        assertEquals(entree, state.entree)
        assertEquals(side, state.sideDish)
        assertEquals(extra, state.accompaniment)
    }

    @Test
    fun replacingEntree_doesNotCountPreviousItemTwice() {
        val viewModel = OrderViewModel()
        viewModel.updateEntree(DataSource.entreeMenuItems[0]) // 7.00
        viewModel.updateEntree(DataSource.entreeMenuItems[1]) // 4.00
        val state = viewModel.uiState.value
        assertEquals(4.0, state.itemTotalPrice, 0.0001)
        assertEquals(0.32, state.orderTax, 0.0001)
        assertEquals(4.32, state.orderTotalPrice, 0.0001)
    }

    @Test
    fun resetOrder_clearsSelection() {
        val viewModel = OrderViewModel()
        viewModel.updateEntree(DataSource.entreeMenuItems[2])
        viewModel.resetOrder()
        val state = viewModel.uiState.value
        assertNull(state.entree)
        assertEquals(0.0, state.itemTotalPrice, 0.0001)
    }
}
