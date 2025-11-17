package com.gautam.basiccalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gautam.basiccalculator.ui.theme.BasicCalculatorTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasicCalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    /**
     * This is the main screen of the calculator.
     * It displays the current value and the calculator buttons.
     *
     * To extend this to a scientific calculator, you could:
     * 1. Add more buttons for scientific functions (sin, cos, log, etc.).
     *    You could use a second row of buttons or a separate screen.
     * 2. In CalculatorViewModel, add the logic for these new functions in the `onButtonClick` and `performCalculation` methods.
     */
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = viewModel.displayText.value,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp) // Set a fixed height for the display
                .padding(bottom = 16.dp),
            fontSize = 48.sp,
            textAlign = TextAlign.End,
            maxLines = 2 // Allow the expression to wrap to a second line
        )

        val buttonRows = listOf(
            listOf("C", "^", "/", "*"),
            listOf("7", "8", "9", "-"),
            listOf("4", "5", "6", "+"),
            listOf("1", "2", "3", "="),
            listOf("0", ".")
        )

        buttonRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { buttonText ->
                    CalculatorButton(buttonText) {
                        viewModel.onButtonClick(buttonText)
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(4.dp)
            .size(80.dp)
    ) {
        Text(text = text, fontSize = 24.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    BasicCalculatorTheme {
        CalculatorScreen(CalculatorViewModel())
    }
}
