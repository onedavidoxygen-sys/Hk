package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "world_cities")
data class WorldCityEntity(
    @PrimaryKey val zoneId: String,
    val cityName: String,
    val displayOrder: Int
)

data class CityOption(
    val cityName: String,
    val zoneId: String,
    val regionLabel: String
)

object WorldCityCatalog {
    val defaultCities = listOf(
        WorldCityEntity(zoneId = "Asia/Kolkata", cityName = "Kolkata", displayOrder = 0),
        WorldCityEntity(zoneId = "Europe/London", cityName = "London", displayOrder = 1),
        WorldCityEntity(zoneId = "America/New_York", cityName = "New York", displayOrder = 2),
        WorldCityEntity(zoneId = "Asia/Tokyo", cityName = "Tokyo", displayOrder = 3)
    )

    val allOptions = listOf(
        CityOption("Kolkata", "Asia/Kolkata", "India"),
        CityOption("London", "Europe/London", "United Kingdom"),
        CityOption("New York", "America/New_York", "United States"),
        CityOption("Tokyo", "Asia/Tokyo", "Japan"),
        CityOption("San Francisco", "America/Los_Angeles", "United States"),
        CityOption("Chicago", "America/Chicago", "United States"),
        CityOption("Denver", "America/Denver", "United States"),
        CityOption("Toronto", "America/Toronto", "Canada"),
        CityOption("São Paulo", "America/Sao_Paulo", "Brazil"),
        CityOption("Paris", "Europe/Paris", "France"),
        CityOption("Berlin", "Europe/Berlin", "Germany"),
        CityOption("Zurich", "Europe/Zurich", "Switzerland"),
        CityOption("Madrid", "Europe/Madrid", "Spain"),
        CityOption("Rome", "Europe/Rome", "Italy"),
        CityOption("Cairo", "Africa/Cairo", "Egypt"),
        CityOption("Dubai", "Asia/Dubai", "United Arab Emirates"),
        CityOption("Singapore", "Asia/Singapore", "Singapore"),
        CityOption("Hong Kong", "Asia/Hong_Kong", "China"),
        CityOption("Seoul", "Asia/Seoul", "South Korea"),
        CityOption("Bangkok", "Asia/Bangkok", "Thailand"),
        CityOption("Sydney", "Australia/Sydney", "Australia"),
        CityOption("Auckland", "Pacific/Auckland", "New Zealand"),
        CityOption("Honolulu", "Pacific/Honolulu", "United States"),
        CityOption("Mexico City", "America/Mexico_City", "Mexico")
    )
}
