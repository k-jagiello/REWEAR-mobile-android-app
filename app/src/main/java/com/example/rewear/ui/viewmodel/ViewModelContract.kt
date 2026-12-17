package com.example.rewear.ui.viewmodel

sealed interface SaveStatus {
    data object Idle : SaveStatus
    data object Saving : SaveStatus
    data object Success : SaveStatus
    data class Error(val message: String) : SaveStatus
}

data class ValidationError(
    val field: String,
    val code: String,
    val message: String
)

object ValidationCodes {
    const val NAME_REQUIRED = "NAME_REQUIRED"
    const val RATING_RANGE = "RATING_RANGE"
    const val ITEM_UNAVAILABLE = "ITEM_UNAVAILABLE"
    const val EMPTY_OUTFIT = "EMPTY_OUTFIT"
    const val POINT_REQUIRED = "POINT_REQUIRED"
    const val POINT_RANGE = "POINT_RANGE"
}

object ValidationMessages {
    const val NAME_REQUIRED = "Podaj nazwę ubrania"
    const val RATING_RANGE = "Wybierz ocenę od 1 do 5"
    const val ITEM_UNAVAILABLE = "Ubranie jest niedostępne"
    const val EMPTY_OUTFIT = "Dodaj co najmniej jedno ubranie"
    const val POINT_REQUIRED = "Wybierz punkt na mapie"
    const val POINT_RANGE = "Wybierz poprawny punkt"
    const val GENERIC_SAVE_ERROR = "Nie udało się zapisać. Spróbuj ponownie"
}
