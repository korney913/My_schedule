package com.example.myschedule.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.*
import com.example.myschedule.domain.AppIconType

fun AppIconType.toImageVector(): ImageVector {
    return when (this) {
        AppIconType.STAR -> Icons.Default.Star
        AppIconType.BED -> Icons.Default.Bed
        AppIconType.RESTAURANT -> Icons.Default.Restaurant
        AppIconType.LUNCH -> Icons.Default.LunchDining
        AppIconType.COFFEE -> Icons.Default.LocalCafe
        AppIconType.BAR -> Icons.Default.LocalBar
        AppIconType.WATER -> Icons.Default.WaterDrop
        AppIconType.WORK -> Icons.Default.Work
        AppIconType.SCHOOL -> Icons.Default.School
        AppIconType.LAPTOP -> Icons.Default.Laptop
        AppIconType.FITNESS -> Icons.Default.FitnessCenter
        AppIconType.RUN -> Icons.Default.DirectionsRun
        AppIconType.BIKE -> Icons.Default.DirectionsBike
        AppIconType.SWIM -> Icons.Default.Pool
        AppIconType.SOCCER -> Icons.Default.SportsSoccer
        AppIconType.MEDICINE -> Icons.Default.MedicalServices
        AppIconType.HOME -> Icons.Default.Home
        AppIconType.CLEANING -> Icons.Default.CleaningServices
        AppIconType.SHOPPING -> Icons.Default.ShoppingCart
        AppIconType.LAUNDRY -> Icons.Default.LocalLaundryService
        AppIconType.BUILD -> Icons.Default.Build
        AppIconType.PETS -> Icons.Default.Pets
        AppIconType.CAR -> Icons.Default.DirectionsCar
        AppIconType.FLIGHT -> Icons.Default.Flight
        AppIconType.MOVIE -> Icons.Default.Movie
        AppIconType.MUSIC -> Icons.Default.MusicNote
        AppIconType.GAME -> Icons.Default.SportsEsports
        AppIconType.CAMERA -> Icons.Default.CameraAlt
        AppIconType.BRUSH -> Icons.Default.Brush
        AppIconType.CELEBRATION -> Icons.Default.Celebration
        AppIconType.NOTIFICATIONS -> Icons.Default.NotificationsActive
        AppIconType.ALARM -> Icons.Default.Alarm
        AppIconType.PHONE -> Icons.Default.Phone
        AppIconType.EMAIL -> Icons.Default.Email
        AppIconType.MESSAGE -> Icons.Default.Message
    }
}