package com.univerq.bmicalculator

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var weightLayout: TextInputLayout
    private lateinit var heightLayout: TextInputLayout
    private lateinit var weightInput: TextInputEditText
    private lateinit var heightInput: TextInputEditText
    private lateinit var resultCard: View
    private lateinit var resultValue: TextView
    private lateinit var resultCategory: TextView
    private lateinit var resultRange: TextView

    /** The BMI currently on screen, kept so it survives a rotation. */
    private var shownBmi: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        weightLayout = findViewById(R.id.weightLayout)
        heightLayout = findViewById(R.id.heightLayout)
        weightInput = findViewById(R.id.weightInput)
        heightInput = findViewById(R.id.heightInput)
        resultCard = findViewById(R.id.resultCard)
        resultValue = findViewById(R.id.resultValue)
        resultCategory = findViewById(R.id.resultCategory)
        resultRange = findViewById(R.id.resultRange)

        savedInstanceState
            ?.takeIf { it.containsKey(KEY_BMI) }
            ?.let { showResult(it.getDouble(KEY_BMI)) }

        // Registered after the saved text is restored, so restoring does not clear the result.
        weightInput.post {
            weightInput.doAfterTextChanged { onInputEdited(weightLayout) }
            heightInput.doAfterTextChanged { onInputEdited(heightLayout) }
        }

        heightInput.setOnEditorActionListener { _, actionId, event ->
            // Done on the on-screen keyboard, or Enter on a physical one.
            val enterPressed = event?.keyCode == KeyEvent.KEYCODE_ENTER
            if (actionId == EditorInfo.IME_ACTION_DONE || enterPressed) {
                if (event == null || event.action == KeyEvent.ACTION_DOWN) calculate()
                true
            } else {
                false
            }
        }
        findViewById<View>(R.id.calculateButton).setOnClickListener { calculate() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        shownBmi?.let { outState.putDouble(KEY_BMI, it) }
    }

    /** A result no longer matches the fields once either of them is edited. */
    private fun onInputEdited(layout: TextInputLayout) {
        layout.error = null
        hideResult()
    }

    private fun calculate() {
        val weight = BmiCalculator.parse(weightInput.text.toString(), BmiCalculator.MAX_WEIGHT_KG)
        val height = BmiCalculator.parse(heightInput.text.toString(), BmiCalculator.MAX_HEIGHT_M)

        weightLayout.error = (weight as? ParsedInput.Invalid)?.let {
            errorMessage(it.error, R.string.error_weight_empty, R.string.error_weight_too_large)
        }
        heightLayout.error = (height as? ParsedInput.Invalid)?.let {
            errorMessage(it.error, R.string.error_height_empty, R.string.error_height_too_large)
        }

        if (weight is ParsedInput.Valid && height is ParsedInput.Valid) {
            hideKeyboard()
            showResult(BmiCalculator.calculate(weight.value, height.value))
        } else {
            hideResult()
            (if (weight is ParsedInput.Invalid) weightInput else heightInput).requestFocus()
        }
    }

    private fun errorMessage(error: InputError, emptyRes: Int, tooLargeRes: Int): String =
        getString(
            when (error) {
                InputError.EMPTY -> emptyRes
                InputError.NOT_A_NUMBER -> R.string.error_not_a_number
                InputError.NOT_POSITIVE -> R.string.error_not_positive
                InputError.TOO_LARGE -> tooLargeRes
            }
        )

    private fun showResult(bmi: Double) {
        shownBmi = bmi
        val (nameRes, rangeRes, colorRes) = when (BmiCalculator.categorize(bmi)) {
            BmiCategory.UNDERWEIGHT ->
                Triple(R.string.category_underweight, R.string.range_underweight, R.color.bmi_underweight)
            BmiCategory.NORMAL ->
                Triple(R.string.category_normal, R.string.range_normal, R.color.bmi_normal)
            BmiCategory.OVERWEIGHT ->
                Triple(R.string.category_overweight, R.string.range_overweight, R.color.bmi_overweight)
            BmiCategory.OBESE ->
                Triple(R.string.category_obese, R.string.range_obese, R.color.bmi_obese)
        }
        resultValue.text = String.format(Locale.getDefault(), "%.2f", bmi)
        resultCategory.setText(nameRes)
        resultCategory.setTextColor(ContextCompat.getColor(this, colorRes))
        resultRange.setText(rangeRes)
        resultCard.visibility = View.VISIBLE
    }

    private fun hideResult() {
        shownBmi = null
        resultCard.visibility = View.GONE
    }

    private fun hideKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        imm.hideSoftInputFromWindow(heightInput.windowToken, 0)
    }

    private companion object {
        const val KEY_BMI = "shown_bmi"
    }
}
