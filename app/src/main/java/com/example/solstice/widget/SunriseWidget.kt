package com.example.solstice.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.*
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.solstice.MainActivity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object WidgetPrefKeys {
    val LAT = doublePreferencesKey("latitude")
    val LON = doublePreferencesKey("longitude")
    val CITY = stringPreferencesKey("city_name")
}

/**
 * Generated for Solstice 4×2 Full Card (Material You Light)
 * Format: 12-hour AM/PM | Corner radius: 28dp
 */
class SunriseWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val lat = prefs[WidgetPrefKeys.LAT] ?: 37.7749
            val lon = prefs[WidgetPrefKeys.LON] ?: -122.4194
            val city = prefs[WidgetPrefKeys.CITY] ?: "Current Location"

            val zone = ZoneId.systemDefault()
            val today = SolarCalculator.calculate(
                date = LocalDate.now(zone),
                latitude = lat,
                longitude = lon,
                zoneId = zone
            )

            SunriseWidgetContent(city = city, solar = today)
        }
    }
}

@Composable
private fun SunriseWidgetContent(city: String, solar: SolarTimes) {
    val bgColor = Color(0xFFF6F7F9)
    val textColor = Color(0xFF0F172A)
    val mutedColor = Color(0xFF475569)
    val accentColor = Color(0xFFD97706)
    val timeFormatter = DateTimeFormatter.ofPattern(
        "h:mm a",
        Locale.getDefault()
    )

    val sunriseStr = solar.sunrise?.format(timeFormatter) ?: "—"
    val sunsetStr = solar.sunset?.format(timeFormatter) ?: "—"
    val nextEvent = SolarCalculator.nextEventLabel(LocalTime.now(), solar)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(bgColor)
            .clickable(actionStartActivity<MainActivity>())
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = city,
                    style = TextStyle(
                        color = ColorProvider(mutedColor),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Sunrise",
                        style = TextStyle(color = ColorProvider(mutedColor), fontSize = 11.sp)
                    )
                    Text(
                        text = sunriseStr,
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Sunset",
                        style = TextStyle(color = ColorProvider(mutedColor), fontSize = 11.sp)
                    )
                    Text(
                        text = sunsetStr,
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
            
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = listOfNotNull(
                        "Daylight ${solar.daylightFormatted}",
                        "${nextEvent}",
                        "Golden ${solar.goldenEvening?.format(timeFormatter) ?: "—"}"
                    ).joinToString(" · "),
                    style = TextStyle(
                        color = ColorProvider(accentColor),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
