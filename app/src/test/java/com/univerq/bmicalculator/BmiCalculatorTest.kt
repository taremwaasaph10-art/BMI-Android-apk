package com.univerq.bmicalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BmiCalculatorTest {

    private fun parseWeight(text: String) = BmiCalculator.parse(text, BmiCalculator.MAX_WEIGHT_KG)
    private fun parseHeight(text: String) = BmiCalculator.parse(text, BmiCalculator.MAX_HEIGHT_M)

    // Test 1: a weight of 70 kg is accepted
    @Test
    fun weight70_isAccepted() {
        assertEquals(ParsedInput.Valid(70.0), parseWeight("70"))
    }

    // Test 2: a height of 1.75 m is accepted
    @Test
    fun height175_isAccepted() {
        assertEquals(ParsedInput.Valid(1.75), parseHeight("1.75"))
    }

    // Test 3: the BMI is calculated
    @Test
    fun bmi_for70kgAnd175m_is22_86() {
        assertEquals(22.86, BmiCalculator.calculate(70.0, 1.75), 0.005)
    }

    // Test 4: an empty weight is an error
    @Test
    fun emptyInput_isRejected() {
        assertEquals(ParsedInput.Invalid(InputError.EMPTY), parseWeight(""))
        assertEquals(ParsedInput.Invalid(InputError.EMPTY), parseWeight("   "))
    }

    // Test 5: a negative value is refused
    @Test
    fun negativeInput_isRejected() {
        assertEquals(ParsedInput.Invalid(InputError.NOT_POSITIVE), parseWeight("-70"))
        assertEquals(ParsedInput.Invalid(InputError.NOT_POSITIVE), parseHeight("-1.75"))
    }

    // Test 6: a height of zero is refused
    @Test
    fun zeroInput_isRejected() {
        assertEquals(ParsedInput.Invalid(InputError.NOT_POSITIVE), parseHeight("0"))
        assertEquals(ParsedInput.Invalid(InputError.NOT_POSITIVE), parseHeight("0,00"))
    }

    @Test
    fun decimalComma_isAccepted() {
        assertEquals(ParsedInput.Valid(1.75), parseHeight("1,75"))
        assertEquals(ParsedInput.Valid(70.5), parseWeight(" 70,5 "))
    }

    @Test
    fun nonNumericInput_isRejected() {
        for (text in listOf("abc", "1.7.5", ".", "NaN", "Infinity")) {
            assertEquals(text, ParsedInput.Invalid(InputError.NOT_A_NUMBER), parseWeight(text))
        }
    }

    @Test
    fun heightInCentimetres_isRejectedAsTooLarge() {
        assertEquals(ParsedInput.Invalid(InputError.TOO_LARGE), parseHeight("175"))
        assertEquals(ParsedInput.Invalid(InputError.TOO_LARGE), parseWeight("501"))
        assertEquals(ParsedInput.Valid(3.0), parseHeight("3"))
    }

    @Test
    fun calculate_refusesNonPositiveValues() {
        assertThrows(IllegalArgumentException::class.java) { BmiCalculator.calculate(70.0, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { BmiCalculator.calculate(-1.0, 1.75) }
    }

    @Test
    fun categories_followTheStandardThresholds() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCalculator.categorize(18.49))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categorize(18.5))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categorize(22.86))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categorize(24.99))
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categorize(25.0))
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categorize(29.99))
        assertEquals(BmiCategory.OBESE, BmiCalculator.categorize(30.0))
    }
}
