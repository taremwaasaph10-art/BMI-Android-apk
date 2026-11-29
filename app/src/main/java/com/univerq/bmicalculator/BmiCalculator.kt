package com.univerq.bmicalculator

enum class BmiCategory { UNDERWEIGHT, NORMAL, OVERWEIGHT, OBESE }

enum class InputError { EMPTY, NOT_A_NUMBER, NOT_POSITIVE, TOO_LARGE }

sealed interface ParsedInput {
    data class Valid(val value: Double) : ParsedInput
    data class Invalid(val error: InputError) : ParsedInput
}

object BmiCalculator {

    const val MAX_WEIGHT_KG = 500.0
    const val MAX_HEIGHT_M = 3.0

    /**
     * Parses what the user typed. Accepts a decimal comma as well as a decimal point.
     * [max] catches a wrong unit, such as a height typed in centimetres.
     */
    fun parse(text: String, max: Double): ParsedInput {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ParsedInput.Invalid(InputError.EMPTY)

        val value = trimmed.replace(',', '.').toDoubleOrNull()
        if (value == null || !value.isFinite()) return ParsedInput.Invalid(InputError.NOT_A_NUMBER)
        if (value <= 0.0) return ParsedInput.Invalid(InputError.NOT_POSITIVE)
        if (value > max) return ParsedInput.Invalid(InputError.TOO_LARGE)
        return ParsedInput.Valid(value)
    }

    fun calculate(weightKg: Double, heightM: Double): Double {
        require(weightKg > 0.0 && heightM > 0.0) { "Weight and height must be positive" }
        return weightKg / (heightM * heightM)
    }

    fun categorize(bmi: Double): BmiCategory = when {
        bmi < 18.5 -> BmiCategory.UNDERWEIGHT
        bmi < 25.0 -> BmiCategory.NORMAL
        bmi < 30.0 -> BmiCategory.OVERWEIGHT
        else -> BmiCategory.OBESE
    }
}
