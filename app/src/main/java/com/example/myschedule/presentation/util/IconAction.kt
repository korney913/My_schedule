package com.example.myschedule.presentation.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.net.toUri
import com.example.myschedule.R
import com.example.myschedule.domain.AppIconType

sealed class IconAction(@get:StringRes val buttonTextRes: Int?) {
    data object SendEmail : IconAction(R.string.action_send_email)
    data object OrderFood : IconAction(R.string.action_order_food)
    data object MakeCall : IconAction(R.string.action_make_call)
    data object OpenMaps : IconAction(R.string.action_open_maps)
    data object None : IconAction(null)
}


fun AppIconType.getAction(): IconAction {
    return when (this) {
        AppIconType.EMAIL -> IconAction.SendEmail
        AppIconType.RESTAURANT, AppIconType.LUNCH, AppIconType.COFFEE -> IconAction.OrderFood
        AppIconType.PHONE -> IconAction.MakeCall
        AppIconType.CAR -> IconAction.OpenMaps
        else -> IconAction.None
    }
}

fun Context.executeIconAction(action: IconAction) {
    try {
        when (action) {
            IconAction.SendEmail -> {
                val intent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
                startActivity(Intent.createChooser(intent, getString(R.string.title_choose_email_app)))
            }

            IconAction.OrderFood -> {
                val launchIntent = packageManager.getLaunchIntentForPackage("com.yandex.eda")
                    ?: Intent(Intent.ACTION_VIEW, "https://eda.yandex.ru".toUri())
                startActivity(launchIntent)
            }

            IconAction.MakeCall -> {
                val intent = Intent(Intent.ACTION_DIAL)
                startActivity(intent)
            }

            IconAction.OpenMaps -> {
                val intent = Intent(Intent.ACTION_VIEW, "geo:0,0".toUri())
                startActivity(intent)
            }

            IconAction.None -> {}
        }
    } catch (e: Exception) {
        Toast.makeText(this, getString(R.string.error_cannot_open_app), Toast.LENGTH_SHORT).show()
    }
}