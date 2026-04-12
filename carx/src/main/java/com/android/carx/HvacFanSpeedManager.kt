package com.android.carx

import android.car.VehiclePropertyIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HvacFanSpeedManager(
    private val carxPropertyManager: CarxPropertyManager
) {
    companion object {
        private const val PROP_ID = VehiclePropertyIds.HVAC_FAN_SPEED
        private const val DEFAULT_AREA_ID = 1
        const val MIN_SPEED = 1
        const val MAX_SPEED = 6
    }

    fun observeFanSpeed(areaId: Int = DEFAULT_AREA_ID): Flow<Int> =
        carxPropertyManager.observeProperty(PROP_ID, areaId)
            .map { it.value as Int }


    suspend fun setFanSpeed(speed: Int, areaId: Int = DEFAULT_AREA_ID) {
        val speedCoerced = speed.coerceIn(MIN_SPEED, MAX_SPEED)

        carxPropertyManager.setProperty(PROP_ID, areaId, speedCoerced)
    }
}
