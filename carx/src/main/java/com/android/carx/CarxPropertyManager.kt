package com.android.carx

import android.car.Car
import android.car.hardware.CarPropertyConfig
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class CarxPropertyManager(
    context: Context
) {
    private val car = callbackFlow {
        val car = Car.createCar(
            context,
            null,
            Long.MAX_VALUE
        ) { car, isReady ->
            trySend(car.takeIf { isReady })
        }

        awaitClose { car.disconnect() }
    }

    private val carPropertyManager = car.map {
        it?.getCarManager(CarPropertyManager::class.java)
    }.filterNotNull()

    val properties = carPropertyManager.map {
        it.propertyList.toList()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeProperty(propertyId: Int, areaId: Int = 0): Flow<CarPropertyValue<*>> =
        carPropertyManager.flatMapLatest { manager ->
            callbackFlow {
                val callback = object : CarPropertyManager.CarPropertyEventCallback {
                    override fun onChangeEvent(value: CarPropertyValue<*>) {
                        if (value.propertyId == propertyId && (areaId == 0 || value.areaId == areaId)) {
                            trySend(value)
                        }
                    }

                    override fun onErrorEvent(propId: Int, zone: Int) {}
                }
                manager.subscribePropertyEvents(
                    propertyId,
                    CarPropertyManager.SENSOR_RATE_ONCHANGE,
                    callback
                )
                awaitClose { manager.unsubscribePropertyEvents(callback) }
            }
        }

    suspend fun setProperty(propertyId: Int, areaId: Int, value: Any) {
        carPropertyManager.first().let { manager ->
            when (value) {
                is Int -> manager.setIntProperty(propertyId, areaId, value)
                is Float -> manager.setFloatProperty(propertyId, areaId, value)
                is Boolean -> manager.setBooleanProperty(propertyId, areaId, value)
            }
        }
    }

    suspend fun getPropertyConfig(propId: Int): CarPropertyConfig<*>? =
        carPropertyManager.first().getCarPropertyConfig(propId)
}
