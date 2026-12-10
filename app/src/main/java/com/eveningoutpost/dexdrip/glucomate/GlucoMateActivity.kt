package com.eveningoutpost.dexdrip.glucomate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eveningoutpost.dexdrip.glucomate.ui.screens.MainScreen
import com.eveningoutpost.dexdrip.glucomate.ui.theme.GlucoMateTheme

/**
 * Fork: GlucoMate's screens inside xDrip. Opened from xDrip's home menu, or from its own
 * "GlucoMate" launcher icon.
 *
 * The standalone app's activity also started a background service to receive readings and
 * asked for battery and notification exemptions for it. Inside xDrip none of that is needed:
 * the screens read xDrip's database, and xDrip looks after its own background running.
 */
class GlucoMateActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { enableEdgeToEdge() } catch (_: Exception) {}
        setContent {
            GlucoMateTheme {
                Surface(Modifier.fillMaxSize(), color = GlucoMateTheme.colors.background) { MainScreen() }
            }
        }
    }

    companion object {
        @JvmStatic
        fun start(context: Context) {
            context.startActivity(Intent(context, GlucoMateActivity::class.java))
        }
    }
}
