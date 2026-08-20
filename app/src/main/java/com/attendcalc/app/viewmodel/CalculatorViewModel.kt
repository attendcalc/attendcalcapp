package com.attendcalc.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendcalc.app.calculator.CalculatorLogic
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculationResult(
    val attendancePercentage: Double,
    val safeBunks: Int,
    val classesNeeded: Int,
    val status: AttendanceStatus
)

enum class AttendanceStatus(val label: String, val message: String) {
    EXCELLENT("Excellent", "Great Job! You're comfortably above your target."),
    SAFE("Safe", "Looking Good! You are meeting your attendance goals."),
    WARNING("Warning", "Almost There! Attend a few more classes to stay safe."),
    CRITICAL("Critical", "Your attendance is below target. Attend the next few classes to recover.")
}

data class CalculatorState(
    val totalClasses: String = "",
    val attendedClasses: String = "",
    val targetPercentage: String = "75",
    val isCalculating: Boolean = false,
    val error: String? = null,
    val result: CalculationResult? = null
)

class CalculatorViewModel : ViewModel() {
    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    fun updateTotalClasses(value: String) {
        _state.update { it.copy(totalClasses = value, error = null, result = null) }
    }

    fun updateAttendedClasses(value: String) {
        _state.update { it.copy(attendedClasses = value, error = null, result = null) }
    }

    fun updateTargetPercentage(value: String) {
        _state.update { it.copy(targetPercentage = value, error = null, result = null) }
    }

    private fun validateInputs(): Boolean {
        val total = _state.value.totalClasses.toIntOrNull()
        val attended = _state.value.attendedClasses.toIntOrNull()
        val target = _state.value.targetPercentage.toDoubleOrNull()

        if (total == null || attended == null || target == null) {
            _state.update { it.copy(error = "Please fill all fields", result = null) }
            return false
        }
        if (total <= 0) {
            _state.update { it.copy(error = "Total classes must be greater than 0", result = null) }
            return false
        }
        if (attended < 0) {
            _state.update { it.copy(error = "Attended classes cannot be negative", result = null) }
            return false
        }
        if (attended > total) {
            _state.update { it.copy(error = "Attended classes cannot be greater than total", result = null) }
            return false
        }
        if (target <= 0.0 || target > 100.0) {
            _state.update { it.copy(error = "Target percentage must be between 1 and 100", result = null) }
            return false
        }

        _state.update { it.copy(error = null) }
        return true
    }

    fun calculateAll() {
        if (!validateInputs()) return

        _state.update { it.copy(isCalculating = true) }

        viewModelScope.launch {
            // Fake loading delay for premium feeling animation
            delay(400)

            val total = _state.value.totalClasses.toInt()
            val attended = _state.value.attendedClasses.toInt()
            val target = _state.value.targetPercentage.toDouble()

            val percentage = CalculatorLogic.calculateAttendancePercentage(total, attended)
            val bunks = CalculatorLogic.calculateSafeBunk(total, attended, target)
            val needed = CalculatorLogic.calculateClassesNeeded(total, attended, target)

            val status = when {
                percentage >= target + 10 -> AttendanceStatus.EXCELLENT
                percentage >= target -> AttendanceStatus.SAFE
                percentage >= target - 5 -> AttendanceStatus.WARNING
                else -> AttendanceStatus.CRITICAL
            }

            val result = CalculationResult(
                attendancePercentage = percentage,
                safeBunks = bunks,
                classesNeeded = needed,
                status = status
            )

            _state.update { it.copy(isCalculating = false, result = result) }
        }
    }
}
