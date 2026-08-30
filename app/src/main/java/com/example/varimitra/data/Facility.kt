package com.example.varimitra.data

import com.example.varimitra.FacilityType

data class Facility(
    val id: String,
    val name: String,
    val category: FacilityType,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val distance: String,
    val availability: String,
    val phone: String = "112"
)
