package com.automotive.kitchensink

import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyConfig
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.carx.CarxPropertyManager
import com.automotive.kitchensink.ui.theme.CarponentsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val carxPropertyManager = CarxPropertyManager(this)

        setContent {
            CarponentsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val properties by carxPropertyManager
                        .properties
                        .collectAsStateWithLifecycle(emptyList())

                    LazyColumn(
                        Modifier.padding(innerPadding)
                    ) {
                        items(properties) { carPropertyConfig ->
                            CarPropertyConfigItem(
                                Modifier.padding(16.dp).fillMaxWidth(),
                                carPropertyConfig
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CarPropertyConfigItem(
    modifier: Modifier = Modifier,
    carPropertyConfig: CarPropertyConfig<*>
) {
    Card(modifier) {
        Text("PropertyId: " + VehiclePropertyIds.toString(carPropertyConfig.propertyId))
        Text("Type: " + carPropertyConfig.propertyType)
    }
}