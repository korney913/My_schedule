
package com.example.myschedule.domain

enum class AppIconType {
    STAR,
    BED,
    RESTAURANT,
    LUNCH,
    COFFEE,
    BAR,
    WATER,
    WORK,
    SCHOOL,
    LAPTOP,
    FITNESS,
    RUN,
    BIKE,
    SWIM,
    SOCCER,
    MEDICINE,
    HOME,
    CLEANING,
    SHOPPING,
    LAUNDRY,
    BUILD,
    PETS,
    CAR,
    FLIGHT,
    MOVIE,
    MUSIC,
    GAME,
    CAMERA,
    BRUSH,
    CELEBRATION,
    NOTIFICATIONS,
    ALARM,
    PHONE,
    EMAIL,
    MESSAGE;

    companion object {
        fun fromKey(key: String?): AppIconType {
            return entries.find { it.name.equals(key, ignoreCase = true) } ?: STAR
        }
    }
}
