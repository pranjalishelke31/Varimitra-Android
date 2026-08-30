package com.example.varimitra

sealed class AppAction {
    object WaterNearby : AppAction()
    object FoodNearby : AppAction()
    object MedicineNearby : AppAction()
    object WomenSafetyNearby : AppAction()
    object StayNearby : AppAction()
    object EmergencyHelp : AppAction()
    object Routes : AppAction()
    object Info : AppAction()
    object Help : AppAction()
    data class Unknown(val rawText: String) : AppAction()
}
