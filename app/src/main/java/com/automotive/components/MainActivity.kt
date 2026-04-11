package com.automotive.components

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.carx.CarxPropertyManager
import com.android.carx.HvacFanSpeedManager
import com.automotive.components.compose.CircularAirControl
import com.automotive.components.ui.theme.CarponentsTheme
import com.automotive.components.ui.theme.Purple40
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val carxPropertyManager = CarxPropertyManager(this)
        val fanSpeedManager = HvacFanSpeedManager(carxPropertyManager)

        setContent {
            CarponentsTheme {
                val scope = rememberCoroutineScope()
                val fanSpeed by fanSpeedManager.observeFanSpeed().collectAsStateWithLifecycle(1)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        CircularAirControl(
                            progressValue = fanSpeed / HvacFanSpeedManager.MAX_SPEED.toFloat(),
                            displayValue = fanSpeed.toString(),
                            label = stringResource(R.string.hvac_fan_speed_label),
                            accentColor = Purple40,
                            onPlusPressed = {
                                scope.launch {
                                    fanSpeedManager.setFanSpeed((fanSpeed + 1))
                                }
                            },
                            onLessPressed = {
                                scope.launch {
                                    fanSpeedManager.setFanSpeed((fanSpeed - 1))
                                }
                            },
                            modifier = Modifier.padding(start = 32.dp)
                        )
                    }
                }
            }
        }
    }
}
