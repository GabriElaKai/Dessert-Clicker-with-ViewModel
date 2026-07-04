package com.example.dessertclicker

import androidx.lifecycle.ViewModel
import com.example.dessertclicker.data.Datasource
import com.example.dessertclicker.model.Dessert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DessertViewModel : ViewModel() {

    private val desserts = Datasource.dessertList

    // Interner veränderbarer State - initialisiert mit dem ersten Dessert
    private val _uiState = MutableStateFlow(
        DessertUiState(
            currentDessertPrice = desserts[0].price,
            currentDessertImageId = desserts[0].imageId
        )
    )
    // Öffentlich lesbarer State für die UI
    val uiState: StateFlow<DessertUiState> = _uiState.asStateFlow()

    /**
     * Logik für den Klick auf ein Dessert
     */
    fun onDessertClicked() {
        _uiState.update { currentState ->
            val newDessertsSold = currentState.dessertsSold + 1
            val newRevenue = currentState.revenue + currentState.currentDessertPrice

            // Bestimme das nächste Dessert basierend auf den verkauften Stückzahlen
            val dessertToShow = determineDessertToShow(newDessertsSold)

            currentState.copy(
                revenue = newRevenue,
                dessertsSold = newDessertsSold,
                currentDessertPrice = dessertToShow.price,
                currentDessertImageId = dessertToShow.imageId
            )
        }
    }

    /**
     * Bestimmt, welches Dessert angezeigt werden soll (Aus MainActivity ausgelagert)
     */
    private fun determineDessertToShow(dessertsSold: Int): Dessert {
        var dessertToShow = desserts.first()
        for (dessert in desserts) {
            if (dessertsSold >= dessert.startProductionAmount) {
                dessertToShow = dessert
            } else {
                break
            }
        }
        return dessertToShow
    }
}