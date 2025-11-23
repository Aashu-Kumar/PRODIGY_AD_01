package com.aashu.calculator

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.view.View
import android.widget.Button
import android.widget.TextView


class MainActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var tvInput: TextView

    private var firstNumber: Double? = null
    private var currentOperator: Char? = null
    private var isNewInput: Boolean = true   // when true, next digit clears previous number

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvInput = findViewById(R.id.tvInput)

        // All button IDs
        val buttonIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply,
            R.id.btnDivide, R.id.btnEquals, R.id.btnClear, R.id.btnBack,
            R.id.btnPercent
        )

        // Set click listener for all buttons
        buttonIds.forEach { id ->
            findViewById<View>(id).setOnClickListener(this)
        }
    }

    override fun onClick(view: View?) {
        if (view !is Button) return

        when (view.id) {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9 -> onDigitPressed(view.text.toString())
            R.id.btnDot -> onDotPressed()
            R.id.btnPlus -> onOperatorPressed('+')
            R.id.btnMinus -> onOperatorPressed('-')
            R.id.btnMultiply -> onOperatorPressed('*')
            R.id.btnDivide -> onOperatorPressed('/')
            R.id.btnPercent -> onPercentPressed()
            R.id.btnEquals -> onEqualsPressed()
            R.id.btnClear -> onClearPressed()
            R.id.btnBack -> onBackspacePressed()
        }
    }

    private fun onDigitPressed(digit: String) {
        if (isNewInput || tvInput.text.toString() == "0" || tvInput.text.toString() == "Error") {
            tvInput.text = digit
            isNewInput = false
        } else {
            tvInput.append(digit)
        }
    }

    private fun onDotPressed() {
        val current = tvInput.text.toString()
        if (isNewInput) {
            tvInput.text = "0."
            isNewInput = false
        } else if (!current.contains(".")) {
            tvInput.append(".")
        }
    }

    private fun onOperatorPressed(op: Char) {
        val currentValue = tvInput.text.toString().toDoubleOrNull()
        if (currentValue != null) {
            if (firstNumber == null) {
                firstNumber = currentValue
            } else if (!isNewInput) {
                // If user presses another operator after entering second number,
                // calculate intermediate result
                firstNumber = calculate(firstNumber!!, currentValue, currentOperator)
                tvInput.text = formatResult(firstNumber)
            }
        }
        currentOperator = op
        isNewInput = true
    }

    private fun onEqualsPressed() {
        val secondNumber = tvInput.text.toString().toDoubleOrNull()
        if (firstNumber != null && currentOperator != null && secondNumber != null) {
            val result = calculate(firstNumber!!, secondNumber, currentOperator)
            if (result == null) {
                tvInput.text = "Error"
            } else {
                tvInput.text = formatResult(result)
                firstNumber = result
            }
            isNewInput = true
        }
    }

    private fun onPercentPressed() {
        val value = tvInput.text.toString().toDoubleOrNull() ?: return
        val result = value / 100.0
        tvInput.text = formatResult(result)
        isNewInput = true
    }

    private fun onClearPressed() {
        firstNumber = null
        currentOperator = null
        isNewInput = true
        tvInput.text = "0"
    }

    private fun onBackspacePressed() {
        if (isNewInput) return
        val text = tvInput.text.toString()
        when {
            text.length <= 1 -> tvInput.text = "0"
            else -> tvInput.text = text.dropLast(1)
        }
    }

    private fun calculate(a: Double, b: Double, op: Char?): Double? {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> if (b == 0.0) null else a / b
            else -> b
        }
    }

    private fun formatResult(value: Double?): String {
        if (value == null) return "Error"
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}