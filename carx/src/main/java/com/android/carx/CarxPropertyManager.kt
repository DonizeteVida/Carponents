package com.android.carx

import android.car.Car
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.filterNotNull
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
}