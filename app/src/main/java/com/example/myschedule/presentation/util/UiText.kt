package com.example.myschedule.presentation.util

import android.content.Context
import androidx.annotation.StringRes
import java.time.LocalDate
import java.time.format.DateTimeFormatter

sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    class StringResource(
        @StringRes val resId: Int,
        vararg val args: Any
    ) : UiText


    fun asString(context: Context): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> {
                val currentLocale = context.resources.configuration.locales[0]
                val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", currentLocale)

                val formattedArgs = args.map { arg ->
                    if (arg is LocalDate) {
                        arg.format(dateFormatter)
                    } else {
                        arg
                    }
                }.toTypedArray()

                context.getString(resId, *formattedArgs)
            }        }
    }
}