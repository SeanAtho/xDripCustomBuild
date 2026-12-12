package com.eveningoutpost.dexdrip.modernhome

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.eveningoutpost.dexdrip.AlertList
import com.eveningoutpost.dexdrip.SnoozeActivity
import com.eveningoutpost.dexdrip.eassist.EmergencyAssistActivity
import com.eveningoutpost.dexdrip.glucomate.ui.theme.GlucoMateTheme
import com.eveningoutpost.dexdrip.glucomate.ui.theme.Space
import java.text.DateFormat
import java.util.Date

/**
 * Fork: Alerts. Whether each kind of alert is on or snoozed and until when, and one place to
 * snooze them or change them. Snoozing opens xDrip's own snooze screen, with its own choices.
 */
@Composable
fun AlertsTab(snapshot: HomeSnapshot?, onOpen: (Intent) -> Unit) {
    val c = GlucoMateTheme.colors; val context = LocalContext.current
    if (snapshot == null) return
    val now = snapshot.loadedAt
    val time = DateFormat.getTimeInstance(DateFormat.SHORT)

    fun state(until: Long): Pair<String, Boolean> =
        if (until > now) "Snoozed until ${time.format(Date(until))}" to true else "On" to false

    Column(verticalArrangement = Arrangement.spacedBy(Space.md)) {
        snapshot.alertSounding?.let { name ->
            HomeCard("Sounding now", c.low) {
                NavRow(name, detail = "Tap to snooze", accent = c.low) { onOpen(HomeIntents.screen(context, SnoozeActivity::class.java)) }
            }
        }

        HomeCard("Status") {
            val all = state(snapshot.snooze.allUntil)
            val low = state(snapshot.snooze.lowUntil)
            val high = state(snapshot.snooze.highUntil)
            NavRow("All alerts", all.first, accent = if (all.second) c.high else c.inRange) { onOpen(HomeIntents.screen(context, SnoozeActivity::class.java)) }
            NavRow("Low alerts", low.first, accent = if (low.second || all.second) c.high else c.inRange) { onOpen(HomeIntents.screen(context, SnoozeActivity::class.java)) }
            NavRow("High alerts", high.first, accent = if (high.second || all.second) c.high else c.inRange) { onOpen(HomeIntents.screen(context, SnoozeActivity::class.java)) }
        }

        HomeCard("Snooze and change alerts") {
            NavRow("Snooze or silence alerts", "Choose which alerts and for how long") { onOpen(HomeIntents.screen(context, SnoozeActivity::class.java)) }
            NavRow("Glucose alert levels", "Low, high and urgent thresholds and sounds") { onOpen(HomeIntents.screen(context, AlertList::class.java)) }
            NavRow("Alarm and alert settings") { onOpen(HomeIntents.settings(context, "whole_alerts_screen")) }
            NavRow("Missed reading alert") { onOpen(HomeIntents.settings(context, "missed_readings_screen")) }
            NavRow("Emergency messages", "Text contacts when you need help") { onOpen(HomeIntents.screen(context, EmergencyAssistActivity::class.java)) }
        }

        Text("Alerts keep working whether or not this screen is open.", color = c.textDim,
            fontSize = com.eveningoutpost.dexdrip.glucomate.ui.theme.Type.caption, modifier = Modifier.fillMaxWidth())
    }
}
