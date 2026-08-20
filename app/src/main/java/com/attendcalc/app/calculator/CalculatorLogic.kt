package com.attendcalc.app.calculator

import kotlin.math.ceil

object CalculatorLogic {
    fun calculateAttendancePercentage(total: Int, attended: Int): Double {
        if (total == 0) return 0.0
        return (attended.toDouble() / total.toDouble()) * 100
    }

    fun calculateSafeBunk(total: Int, attended: Int, targetPercentage: Double): Int {
        if (total == 0) return 0
        var currentTotal = total
        var maxBunk = 0
        
        while (true) {
            val nextPercentage = (attended.toDouble() / (currentTotal + 1).toDouble()) * 100
            if (nextPercentage >= targetPercentage) {
                maxBunk++
                currentTotal++
            } else {
                break
            }
        }
        return maxBunk
    }

    fun calculateClassesNeeded(total: Int, attended: Int, targetPercentage: Double): Int {
        val currentPercentage = calculateAttendancePercentage(total, attended)
        if (currentPercentage >= targetPercentage) return 0
        
        // (attended + x) / (total + x) = targetPercentage / 100
        // attended + x = (targetPercentage / 100) * (total + x)
        // attended + x = (targetPercentage * total / 100) + (targetPercentage * x / 100)
        // x * (1 - targetPercentage / 100) = (targetPercentage * total / 100) - attended
        // x = ((targetPercentage * total / 100) - attended) / (1 - targetPercentage / 100)

        val targetRatio = targetPercentage / 100.0
        val needed = ((targetRatio * total) - attended) / (1 - targetRatio)
        
        return if (needed > 0) ceil(needed).toInt() else 0
    }
}
