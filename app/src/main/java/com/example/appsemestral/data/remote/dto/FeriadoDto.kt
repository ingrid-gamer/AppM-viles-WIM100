package com.example.appsemestral.data.remote.dto

data class FeriadoDto(
    val date: String,
    val name: String,
    val countryCode: String,
    val nationalHoliday: Boolean,
    val subdivisionCodes: List<String>?,
    val holidayTypes: List<String>
)
