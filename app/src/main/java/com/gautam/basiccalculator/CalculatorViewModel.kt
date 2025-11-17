package com.gautam.basiccalculator

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import java.math.BigDecimal
import java.math.RoundingMode

class CalculatorViewModel : ViewModel() {
    val displayText = mutableStateOf("0")

    private var currentInput = ""
    private var previousInput = ""
    private var operator = ""
    private var isResultDisplayed = false

    fun onButtonClick(buttonText: String) {
        when (buttonText) {
            in "0".."9" -> {
                if (isResultDisplayed) {
                    // Start new calculation after a result
                    currentInput = buttonText
                    isResultDisplayed = false
                } else {
                    if (currentInput.length < 15) { // Increased length
                        currentInput += buttonText
                    }
                }
            }
            "." -> {
                if (isResultDisplayed) {
                    currentInput = "0."
                    isResultDisplayed = false
                } else if (!currentInput.contains(".")) {
                    currentInput += if (currentInput.isEmpty()) "0." else "."
                }
            }
            in listOf("+", "-", "*", "/", "^") -> {
                if (currentInput.isEmpty() && previousInput.isNotEmpty()) {
                    // Allows changing the operator, e.g., 5 + * -> 5 *
                    operator = buttonText
                } else if (currentInput.isNotEmpty()) {
                    // If there's a full expression, calculate it first (immediate execution)
                    if (previousInput.isNotEmpty()) {
                        val result = performCalculation()
                        if (result == "Error") {
                           // Handle error state
                           currentInput = ""
                           previousInput = ""
                           operator = ""
                           displayText.value = "Error"
                           return
                        }
                        previousInput = result
                    } else {
                        previousInput = currentInput
                    }
                    currentInput = ""
                    operator = buttonText
                }
                isResultDisplayed = false
            }
            "=" -> {
                if (currentInput.isNotEmpty() && previousInput.isNotEmpty()) {
                    val result = performCalculation()
                    displayText.value = result
                    currentInput = result
                    previousInput = ""
                    operator = ""
                    isResultDisplayed = true
                    // Don't update display at the end, as we just set it.
                    return 
                }
            }
            "C" -> {
                currentInput = ""
                previousInput = ""
                operator = ""
                isResultDisplayed = false
            }
        }
        // Update display after every button press (except for '=')
        updateDisplayText()
    }

    private fun updateDisplayText() {
        val text = if (operator.isEmpty()) {
            currentInput.ifEmpty { "0" }
        } else {
            "$previousInput $operator $currentInput"
        }
        displayText.value = text
    }

    private fun performCalculation(): String {
        val prev = previousInput.toBigDecimalOrNull() ?: return "Error"
        val current = currentInput.toBigDecimalOrNull() ?: return "Error"
        
        val result = try {
            when (operator) {
                "+" -> prev + current
                "-" -> prev - current
                "*" -> prev * current
                "/" -> {
                    if (current == BigDecimal.ZERO) return "Error"
                    // Give enough precision for division
                    prev.divide(current, 10, RoundingMode.HALF_UP)
                }
                "^" -> prev.pow(current.toInt()) // Note: toInt() can lose precision/fail for large numbers
                else -> return "Error"
            }
        } catch (e: Exception) {
            return "Error"
        }
        
        // Strip trailing zeros to make output cleaner, e.g., 9.0 -> 9
        return result.stripTrailingZeros().toPlainString()
    }
}
