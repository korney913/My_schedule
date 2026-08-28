package com.example.myschedule.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myschedule.domain.User
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.presentation.components.LanguageFlipButton
import com.example.myschedule.presentation.components.ThemeToggleButton
import com.example.myschedule.presentation.components.UserAvatarButton

@Composable
fun CalendarScreen(
    currentUser: User?,
    selectedDate: LocalDate?,
    isDarkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    currentLanguage: String,
    onLanguageChanged: (String) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onSignInWithToken: (String) -> Unit,
    onSignOutClick: () -> Unit,
    dayBoundsMap: MutableMap<LocalDate, Rect> = remember { mutableStateMapOf() },
    appliedTemplates: Map<LocalDate, DayTemplate> = emptyMap()
) {
    val today = remember { LocalDate.now() }
    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(100) }
    val endMonth = remember { currentMonth.plusMonths(100) }
    val firstDayOfWeek = remember { firstDayOfWeekFromLocale(Locale("ru")) }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = firstDayOfWeek,
        outDateStyle = OutDateStyle.EndOfGrid
    )

    Column(
        modifier = Modifier.padding(8.dp).padding(start = 8.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val visibleMonth = state.firstVisibleMonth.yearMonth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                text = "${visibleMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, LocalConfiguration.current.locales[0])} ${visibleMonth.year}".capitalize(Locale("ru")),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemeToggleButton(
                    isDarkTheme = isDarkTheme,
                    onThemeChanged = onThemeChanged
                )
                LanguageFlipButton(
                    currentLanguage = currentLanguage,
                    onLanguageChanged = onLanguageChanged
                )
                UserAvatarButton(
                    currentUser = currentUser,
                    onSignInWithToken = { idToken ->
                        onSignInWithToken(idToken)
                    },
                    onSignOutClick = { onSignOutClick() }
                )
            }
        }

        HorizontalCalendar(
            state = state,
            dayContent = { day ->
                val templateForDay = appliedTemplates[day.date]
                val templateColor = templateForDay?.let { Color(it.colorHex.toInt()) }
                DayCell(
                    day = day,
                    isSelected = selectedDate == day.date,
                    isToday = day.date == today,
                    appliedTemplateColor = templateColor,
                    onPositioned = { bounds ->
                        dayBoundsMap[day.date] = bounds
                    },
                    onClick = { clickedDay ->
                         onDateSelected(clickedDay.date)
                    }
                )
            },
            monthHeader = { month ->
                MonthHeader(daysOfWeek = month.weekDays.first().map { it.date.dayOfWeek })
            }
        )
    }
}

@Composable
fun MonthHeader(daysOfWeek: List<DayOfWeek>) {
    val locale = LocalConfiguration.current.locales[0]
    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun DayCell(
    day: CalendarDay,
    isSelected: Boolean,
    isToday: Boolean,
    appliedTemplateColor: Color?,
    onPositioned: (Rect) -> Unit,
    onClick: (CalendarDay) -> Unit
) {
    val isCurrentMonth = day.position == DayPosition.MonthDate

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .onGloballyPositioned { coordinates ->
                if (isCurrentMonth) {
                    onPositioned(coordinates.boundsInWindow())
                }
            }
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                } else Modifier
            )
            .clip(CircleShape)
            .background(color = appliedTemplateColor?.copy(alpha = 0.5f) ?: Color.Transparent)
            .clickable(enabled = isCurrentMonth) { onClick(day) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            fontWeight = FontWeight.SemiBold,
            color = when {
                !isCurrentMonth -> Color.Gray.copy(alpha = 0.3f)
                isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}