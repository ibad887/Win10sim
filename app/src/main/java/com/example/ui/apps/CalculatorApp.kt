package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

@Composable
fun CalculatorApp(modifier: Modifier = Modifier) {
    var displayValue by remember { mutableStateOf("0") }
    var expressionHistory by remember { mutableStateOf("") }
    var storedOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var isNewInput by remember { mutableStateOf(true) }
    var historyList by remember { mutableStateOf(listOf<String>()) }
    var showHistory by remember { mutableStateOf(false) }

    fun onDigit(digit: String) {
        if (isNewInput || displayValue == "0") {
            displayValue = digit
            isNewInput = false
        } else {
            if (displayValue.length < 16) {
                displayValue += digit
            }
        }
    }

    fun onDecimal() {
        if (isNewInput) {
            displayValue = "0."
            isNewInput = false
        } else if (!displayValue.contains(".")) {
            displayValue += "."
        }
    }

    fun onClear() {
        displayValue = "0"
        expressionHistory = ""
        storedOperand = null
        pendingOperator = null
        isNewInput = true
    }

    fun onClearEntry() {
        displayValue = "0"
        isNewInput = true
    }

    fun onBackspace() {
        if (!isNewInput && displayValue.length > 1) {
            displayValue = displayValue.dropLast(1)
        } else {
            displayValue = "0"
            isNewInput = true
        }
    }

    fun calculate(op: String, a: Double, b: Double): Double {
        return when (op) {
            "+" -> a + b
            "−" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else 0.0
            else -> b
        }
    }

    fun formatNumber(num: Double): String {
        return if (num % 1.0 == 0.0 && num < 1e12 && num > -1e12) {
            num.toLong().toString()
        } else {
            String.format("%.6g", num).trimEnd('0').trimEnd('.')
        }
    }

    fun onOperator(op: String) {
        val currentVal = displayValue.toDoubleOrNull() ?: 0.0
        if (storedOperand != null && pendingOperator != null && !isNewInput) {
            val result = calculate(pendingOperator!!, storedOperand!!, currentVal)
            storedOperand = result
            displayValue = formatNumber(result)
        } else {
            storedOperand = currentVal
        }
        pendingOperator = op
        expressionHistory = "${formatNumber(storedOperand!!)} $op"
        isNewInput = true
    }

    fun onEquals() {
        if (storedOperand != null && pendingOperator != null) {
            val currentVal = displayValue.toDoubleOrNull() ?: 0.0
            val result = calculate(pendingOperator!!, storedOperand!!, currentVal)
            val fullExpr = "${formatNumber(storedOperand!!)} $pendingOperator ${formatNumber(currentVal)} = ${formatNumber(result)}"
            historyList = listOf(fullExpr) + historyList.take(9)
            expressionHistory = fullExpr
            displayValue = formatNumber(result)
            storedOperand = null
            pendingOperator = null
            isNewInput = true
        }
    }

    fun onUnary(func: String) {
        val currentVal = displayValue.toDoubleOrNull() ?: 0.0
        val result = when (func) {
            "sqr" -> currentVal * currentVal
            "sqrt" -> if (currentVal >= 0) sqrt(currentVal) else 0.0
            "recip" -> if (currentVal != 0.0) 1.0 / currentVal else 0.0
            "neg" -> -currentVal
            "pct" -> currentVal / 100.0
            else -> currentVal
        }
        displayValue = formatNumber(result)
        isNewInput = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1F1F24))
            .padding(6.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Menu, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Standard", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { showHistory = !showHistory }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.History, contentDescription = "History", tint = if (showHistory) Color(0xFF0078D7) else Color.LightGray, modifier = Modifier.size(16.dp))
            }
        }

        if (showHistory && historyList.isNotEmpty()) {
            Surface(
                color = Color(0xFF181820),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().height(70.dp).padding(vertical = 2.dp)
            ) {
                LazyColumn(modifier = Modifier.padding(4.dp)) {
                    items(historyList) { item ->
                        Text(item, color = Color.LightGray, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }

        // Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expressionHistory,
                color = Color.Gray,
                fontSize = 11.sp,
                maxLines = 1
            )
            Text(
                text = displayValue,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("calculator_display")
            )
        }

        // Memory row
        Row(
            modifier = Modifier.fillMaxWidth().height(22.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("MC", "MR", "M+", "M-", "MS").forEach { m ->
                Text(m, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Keypad Grid
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Row 1: %, CE, C, Backspace
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("%", Color(0xFF2B2B36), Modifier.weight(1f)) { onUnary("pct") }
                CalcBtn("CE", Color(0xFF2B2B36), Modifier.weight(1f)) { onClearEntry() }
                CalcBtn("C", Color(0xFF2B2B36), Modifier.weight(1f)) { onClear() }
                CalcBtn("⌫", Color(0xFF2B2B36), Modifier.weight(1f)) { onBackspace() }
            }
            // Row 2: 1/x, x², √x, ÷
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("¹/x", Color(0xFF2B2B36), Modifier.weight(1f)) { onUnary("recip") }
                CalcBtn("x²", Color(0xFF2B2B36), Modifier.weight(1f)) { onUnary("sqr") }
                CalcBtn("√x", Color(0xFF2B2B36), Modifier.weight(1f)) { onUnary("sqrt") }
                CalcBtn("÷", Color(0xFF2B2B36), Modifier.weight(1f)) { onOperator("÷") }
            }
            // Row 3: 7, 8, 9, ×
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("7", Color(0xFF383848), Modifier.weight(1f)) { onDigit("7") }
                CalcBtn("8", Color(0xFF383848), Modifier.weight(1f)) { onDigit("8") }
                CalcBtn("9", Color(0xFF383848), Modifier.weight(1f)) { onDigit("9") }
                CalcBtn("×", Color(0xFF2B2B36), Modifier.weight(1f)) { onOperator("×") }
            }
            // Row 4: 4, 5, 6, -
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("4", Color(0xFF383848), Modifier.weight(1f)) { onDigit("4") }
                CalcBtn("5", Color(0xFF383848), Modifier.weight(1f)) { onDigit("5") }
                CalcBtn("6", Color(0xFF383848), Modifier.weight(1f)) { onDigit("6") }
                CalcBtn("−", Color(0xFF2B2B36), Modifier.weight(1f)) { onOperator("−") }
            }
            // Row 5: 1, 2, 3, +
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("1", Color(0xFF383848), Modifier.weight(1f)) { onDigit("1") }
                CalcBtn("2", Color(0xFF383848), Modifier.weight(1f)) { onDigit("2") }
                CalcBtn("3", Color(0xFF383848), Modifier.weight(1f)) { onDigit("3") }
                CalcBtn("+", Color(0xFF2B2B36), Modifier.weight(1f)) { onOperator("+") }
            }
            // Row 6: +/-, 0, ., =
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CalcBtn("±", Color(0xFF383848), Modifier.weight(1f)) { onUnary("neg") }
                CalcBtn("0", Color(0xFF383848), Modifier.weight(1f)) { onDigit("0") }
                CalcBtn(".", Color(0xFF383848), Modifier.weight(1f)) { onDecimal() }
                CalcBtn("=", Color(0xFF0078D7), Modifier.weight(1f)) { onEquals() }
            }
        }
    }
}

@Composable
private fun CalcBtn(
    text: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(3.dp))
            .background(containerColor)
            .clickable { onClick() }
            .testTag("calc_btn_$text"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (text == "=") FontWeight.Bold else FontWeight.Medium
        )
    }
}
