package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CalculatorScreen()
            }
        }
    }
}

// A gorgeous Slate & Amber theme color palette styled for Clean Minimalism
object CalcColors {
    // Clean Minimalism Theme - Dark Theme Colors
    val darkBg = Color(0xFF141216)            // bg-[#141216] complementary to fdf8fd
    val darkSurface = Color(0xFF211F24)       // bg-[#211F24] complementary to f3edf7
    val darkTextPrimary = Color(0xFFE6E1E5)   // Light text
    val darkTextSecondary = Color(0xFF938F99) // Secondary text

    // Clean Minimalism Theme - Light Theme Colors
    val lightBg = Color(0xFFFDF8FD)           // bg-[#fdf8fd]
    val lightSurface = Color(0xFFF3EDF7)      // bg-[#f3edf7]
    val lightTextPrimary = Color(0xFF1D1B1E)  // text-[#1d1b1e]
    val lightTextSecondary = Color(0xFF484649)// text-[#484649]

    val redAccent = Color(0xFFFF4D4D)
}

data class ButtonColors(val container: Color, val content: Color)

@Composable
fun getButtonColors(key: String, isDark: Boolean): ButtonColors {
    return if (isDark) {
        when (key) {
            "AC" -> ButtonColors(container = Color(0xFF850A2E), content = Color(0xFFFFD8E4)) // Dark Rose
            "⌫" -> ButtonColors(container = Color(0xFF211F24), content = Color(0xFF938F99)) // Blending in dark surface
            "=" -> ButtonColors(container = Color(0xFFD0BCFF), content = Color(0xFF381E72)) // Dark Lavender accent
            "÷", "×", "-", "+", "( )", "%" -> ButtonColors(container = Color(0xFF4A4458), content = Color(0xFFE8DEF8)) // Dark Slate-violet utils
            else -> ButtonColors(container = Color(0x19FFFFFF), content = Color(0xFFE6E1E5)) // Dark digits
        }
    } else {
        when (key) {
            "AC" -> ButtonColors(container = Color(0xFFFFD8E4), content = Color(0xFF31111D)) // Light Rose
            "⌫" -> ButtonColors(container = Color(0xFFF3EDF7), content = Color(0xFF484649)) // Blending in light surface
            "=" -> ButtonColors(container = Color(0xFFD0BCFF), content = Color(0xFF381E72)) // Soft lavender focus
            "÷", "×", "-", "+", "( )", "%" -> ButtonColors(container = Color(0xFFE8DEF8), content = Color(0xFF1D192B)) // Light slate-violet utils
            else -> ButtonColors(container = Color(0x99FFFFFF), content = Color(0xFF1D1B1E)) // Translucent white digits for card-layering
        }
    }
}

data class HistoryItem(val id: Long, val expression: String, val result: String)

// --- CUSTOM CANVAS VECTOR ICONS (Zero external package dependencies) ---

@Composable
fun CanvasLightModeIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val center = size.width / 2
        val radius = size.width / 4
        // Sun center
        drawCircle(
            color = tint,
            radius = radius,
            center = Offset(center, center)
        )
        // Rays
        for (i in 0..7) {
            val angle = i * (Math.PI / 4)
            val startX = center + (radius + 2.dp.toPx()) * Math.cos(angle).toFloat()
            val startY = center + (radius + 2.dp.toPx()) * Math.sin(angle).toFloat()
            val endX = center + (radius + 6.dp.toPx()) * Math.cos(angle).toFloat()
            val endY = center + (radius + 6.dp.toPx()) * Math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CanvasDarkModeIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val center = size.width / 2
        val r = size.width / 3
        val path = Path().apply {
            moveTo(center - r * 0.5f, center - r)
            cubicTo(
                center + r * 0.8f, center - r,
                center + r * 0.8f, center + r,
                center - r * 0.5f, center + r
            )
            cubicTo(
                center - r * 0.1f, center + r * 0.6f,
                center - r * 0.1f, center - r * 0.6f,
                center - r * 0.5f, center - r
            )
        }
        drawPath(
            path = path,
            color = tint
        )
    }
}

@Composable
fun CanvasHistoryIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val center = size.width / 2
        val r = size.width * 0.35f
        // Clock circle outline
        drawCircle(
            color = tint,
            radius = r,
            style = Stroke(width = 2.dp.toPx())
        )
        // Clock hands
        drawLine(
            color = tint,
            start = Offset(center, center),
            end = Offset(center, center - r * 0.6f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(center, center),
            end = Offset(center + r * 0.4f, center),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var lastValidResult by remember { mutableStateOf("") }
    var historyList by remember { mutableStateOf(listOf<HistoryItem>()) }
    var isHistoryOpen by remember { mutableStateOf(false) }
    var isDarkTheme by remember { mutableStateOf(true) }

    // Derive current colors based on manual toggle
    val bgColor = if (isDarkTheme) CalcColors.darkBg else CalcColors.lightBg
    val surfaceColor = if (isDarkTheme) CalcColors.darkSurface else CalcColors.lightSurface
    val textPrimaryColor = if (isDarkTheme) CalcColors.darkTextPrimary else CalcColors.lightTextPrimary
    val textSecondaryColor = if (isDarkTheme) CalcColors.darkTextSecondary else CalcColors.lightTextSecondary

    // Live preview evaluation as the user types
    val livePreview = remember(expression) {
        tryEvaluateLive(expression)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // --- HEADER ACTION ROW ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Calculator",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = textPrimaryColor,
                        letterSpacing = 0.5.sp
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Theme Toggle Button
                    IconButton(
                        onClick = { isDarkTheme = !isDarkTheme },
                        modifier = Modifier
                            .testTag("theme_toggle")
                            .background(
                                color = surfaceColor,
                                shape = CircleShape
                            )
                    ) {
                        if (isDarkTheme) {
                            CanvasLightModeIcon(tint = textPrimaryColor)
                        } else {
                            CanvasDarkModeIcon(tint = textPrimaryColor)
                        }
                    }

                    // History Shelf Toggle Button
                    IconButton(
                        onClick = { isHistoryOpen = true },
                        modifier = Modifier
                            .testTag("history_button")
                            .background(
                                color = surfaceColor,
                                shape = CircleShape
                            )
                    ) {
                        CanvasHistoryIcon(tint = textPrimaryColor)
                    }
                }
            }

            // --- MAIN DISPLAY AREA ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                val formulaScrollState = rememberScrollState()
                LaunchedEffect(expression) {
                    formulaScrollState.animateScrollTo(formulaScrollState.maxValue)
                }

                if (livePreview.isNotEmpty()) {
                    // Formula on top (24.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(formulaScrollState),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = expression,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Normal,
                                color = textSecondaryColor.copy(alpha = 0.7f),
                                letterSpacing = (-0.5).sp
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("display_expression")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Prominent output below (72.sp or 64.sp)
                    Text(
                        text = livePreview.removePrefix("= ").trim(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Light,
                            color = textPrimaryColor,
                            letterSpacing = (-2).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_preview")
                    )
                } else {
                    // Normal typing formula as prominent text when no active operators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(formulaScrollState),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (expression.isEmpty()) "0" else expression,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Light,
                                color = if (expression.isEmpty()) textSecondaryColor else textPrimaryColor,
                                letterSpacing = (-2).sp
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("display_expression")
                        )
                    }
                }
            }

            // --- SYSTEM BUTTONS GRID CONTAINER (Bottom Sheet Layout) ---
            Card(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = surfaceColor
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // drag handle
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 12.dp, top = 4.dp)
                            .width(48.dp)
                            .height(4.dp)
                            .background(
                                color = textSecondaryColor.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                    )

                    val buttonRows = listOf(
                        listOf("AC", "( )", "%", "÷"),
                        listOf("7", "8", "9", "×"),
                        listOf("4", "5", "6", "-"),
                        listOf("1", "2", "3", "+"),
                        listOf("0", ".", "⌫", "=")
                    )

                    for (row in buttonRows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (key in row) {
                                val buttonCols = getButtonColors(key, isDarkTheme)
                                val tagValue = when (key) {
                                    "AC" -> "btn_clear"
                                    "( )" -> "btn_parenthesis"
                                    "%" -> "btn_percent"
                                    "÷" -> "btn_divide"
                                    "×" -> "btn_multiply"
                                    "-" -> "btn_subtract"
                                    "+" -> "btn_add"
                                    "." -> "btn_decimal"
                                    "⌫" -> "btn_backspace"
                                    "=" -> "btn_equals"
                                    else -> "btn_$key"
                                }

                                val isDigit = key.length == 1 && key[0].isDigit() || key == "."
                                val shadowElevation = if (!isDarkTheme && isDigit) 1.dp else 0.dp

                                CalculatorButton(
                                    text = key,
                                    containerColor = buttonCols.container,
                                    contentColor = buttonCols.content,
                                    modifier = Modifier.weight(1f),
                                    testTag = tagValue,
                                    elevation = shadowElevation,
                                    onClick = {
                                        val currentExpr = expression
                                        when (key) {
                                            "AC" -> {
                                                expression = ""
                                                lastValidResult = ""
                                            }
                                            "⌫" -> {
                                                expression = removeLastChar(currentExpr)
                                            }
                                            "( )" -> {
                                                expression = appendParenthesis(currentExpr)
                                            }
                                            "%" -> {
                                                if (currentExpr.isNotEmpty() && (currentExpr.last().isDigit() || currentExpr.last() == ')')) {
                                                    expression = "$currentExpr %"
                                                }
                                            }
                                            "÷" -> {
                                                expression = appendOperator(currentExpr, " ÷ ")
                                            }
                                            "×" -> {
                                                expression = appendOperator(currentExpr, " × ")
                                            }
                                            "-" -> {
                                                expression = appendOperator(currentExpr, " - ")
                                            }
                                            "+" -> {
                                                expression = appendOperator(currentExpr, " + ")
                                            }
                                            "." -> {
                                                expression = appendDecimal(currentExpr)
                                            }
                                            "=" -> {
                                                if (currentExpr.isNotEmpty()) {
                                                    try {
                                                        // Evaluate final expression
                                                        var cleanFormula = currentExpr
                                                        // Smart auto-balance parentheses before parsing
                                                        val openCount = cleanFormula.count { it == '(' }
                                                        val closeCount = cleanFormula.count { it == ')' }
                                                        if (openCount > closeCount) {
                                                            cleanFormula += ")".repeat(openCount - closeCount)
                                                        }
                                                        
                                                        val parser = ExpressionParser(cleanFormula)
                                                        val res = parser.parse()
                                                        val formatted = formatResult(res)
                                                        
                                                        // Save to history list
                                                        val newItem = HistoryItem(
                                                            id = System.currentTimeMillis(),
                                                            expression = cleanFormula,
                                                            result = formatted
                                                        )
                                                        historyList = listOf(newItem) + historyList
                                                        
                                                        expression = formatted
                                                        lastValidResult = formatted
                                                    } catch (e: Exception) {
                                                        expression = "Error"
                                                    }
                                                }
                                            }
                                            else -> {
                                                expression = appendDigit(currentExpr, key)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- HISTORY DRAWER PANEL OVERLAY ---
        AnimatedVisibility(
            visible = isHistoryOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it })
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .testTag("history_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header row in history panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Calculation History",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimaryColor
                            )
                        )

                        Row {
                            if (historyList.isNotEmpty()) {
                                IconButton(
                                    onClick = { historyList = emptyList() },
                                    modifier = Modifier.testTag("clear_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Clear History",
                                        tint = CalcColors.redAccent
                                    )
                                }
                            }

                            IconButton(
                                onClick = { isHistoryOpen = false },
                                modifier = Modifier.testTag("close_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = textPrimaryColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (historyList.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "No history yet",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = textSecondaryColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Text(
                                    text = "Your completed operations will appear here.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = textSecondaryColor.copy(alpha = 0.7f)
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(historyList, key = { it.id }) { item ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = surfaceColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            // Click history item to set formula back as active
                                            expression = item.result
                                            isHistoryOpen = false
                                        }
                                        .testTag("history_item_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = item.expression,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = textSecondaryColor,
                                                fontWeight = FontWeight.Light
                                            ),
                                            textAlign = TextAlign.End,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "= ${item.result}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = textPrimaryColor,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    elevation: androidx.compose.ui.unit.Dp = 0.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "button_scale_anim"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        shadowElevation = if (isPressed) 0.dp else elevation,
        modifier = modifier
            .padding(4.dp)
            .aspectRatio(1f)
            .scale(scale)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = if (text == "=") FontWeight.Bold else FontWeight.Medium,
                    fontSize = if (text.length > 1) 20.sp else 24.sp
                )
            )
        }
    }
}

// --- INTELLIGENT STRING AND PARSING UTILITIES ---

fun appendDigit(expression: String, digit: String): String {
    if (expression == "Error" || expression == "Infinity" || expression == "NaN" || expression == "0") {
        return digit
    }
    return expression + digit
}

fun appendParenthesis(expression: String): String {
    if (expression.isEmpty()) return "("
    val last = expression.last()
    val openCount = expression.count { it == '(' }
    val closeCount = expression.count { it == ')' }

    return if (openCount > closeCount && (last.isDigit() || last == ')' || last == '%')) {
        expression + ")"
    } else {
        if (last.isDigit() || last == ')' || last == '%') {
            expression + " × ("
        } else {
            expression + "("
        }
    }
}

fun appendDecimal(expression: String): String {
    if (expression.isEmpty()) return "0."
    val lastChar = expression.last()
    if (lastChar == ' ' || lastChar == '(') {
        return expression + "0."
    }
    if (lastChar == '.') return expression

    // Find the current active partial number Term
    val parts = expression.split(" + ", " - ", " × ", " ÷ ", " % ")
    val lastSegment = parts.lastOrNull() ?: ""
    if (!lastSegment.contains(".")) {
        return expression + "."
    }
    return expression
}

fun appendOperator(expression: String, operator: String): String {
    if (expression.isEmpty()) {
        if (operator == " - ") return "-"
        return expression
    }
    if (expression == "Error" || expression == "Infinity" || expression == "NaN") {
        return ""
    }

    // Check if the input ends with any operator
    val trimmed = expression.trimEnd()
    if (trimmed.endsWith("+") || trimmed.endsWith("-") || trimmed.endsWith("×") || trimmed.endsWith("÷") || trimmed.endsWith("%")) {
        // If it's a leading unary-minus, don't replace
        if (expression == "-") return expression

        // Find the index of the last space to replace the padded operator
        val lastSpaceIndex = expression.lastIndexOf(' ')
        if (lastSpaceIndex != -1) {
            val baseExpr = expression.substring(0, lastSpaceIndex).trimEnd()
            return baseExpr + operator
        }
    }

    return expression + operator
}

fun removeLastChar(expression: String): String {
    if (expression.isEmpty()) return ""

    val operatorSuffixes = listOf(" + ", " - ", " × ", " ÷ ", " % ")
    for (suffix in operatorSuffixes) {
        if (expression.endsWith(suffix)) {
            return expression.substring(0, expression.length - suffix.length)
        }
    }

    return expression.substring(0, expression.length - 1)
}

fun formatResult(value: Double): String {
    if (value.isNaN()) return "Error"
    if (value.isInfinite()) return "Infinity"

    // If it is a whole number, cast to Long to exclude trailing .0
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        // Format decimal representation to at most 8 significant fractional figures
        val s = String.format(java.util.Locale.US, "%.8f", value)
        // Strip out trailing zeroes and points
        s.replace("0*$".toRegex(), "").replace("\\.$".toRegex(), "")
    }
}

fun tryEvaluateLive(expr: String): String {
    if (expr.isEmpty() || expr == "Error" || expr == "Infinity" || expr == "NaN") return ""

    // Do not show live calculation if the expression is just a single standalone number
    if (expr.toDoubleOrNull() != null) return ""

    var cleanExpr = expr.trim()

    // Smartly balance unclosed open parentheses before trying to live evaluate
    val openCount = cleanExpr.count { it == '(' }
    val closeCount = cleanExpr.count { it == ')' }
    if (openCount > closeCount) {
        cleanExpr += ")".repeat(openCount - closeCount)
    }

    // Strip trailing operators so live calculation succeeds during fluid typing
    while (cleanExpr.endsWith(" +") || cleanExpr.endsWith(" -") || cleanExpr.endsWith(" ×") || cleanExpr.endsWith(" ÷") || cleanExpr.endsWith(" %")) {
        val lastSpace = cleanExpr.lastIndexOf(' ')
        if (lastSpace != -1) {
            cleanExpr = cleanExpr.substring(0, lastSpace).trim()
        } else {
            break
        }
    }

    // Standalone number check after cleaning operators
    if (cleanExpr.toDoubleOrNull() != null) return ""

    return try {
        val parser = ExpressionParser(cleanExpr)
        val result = parser.parse()
        "= ${formatResult(result)}"
    } catch (e: Exception) {
        ""
    }
}

// --- MATHEMATICAL RECURSIVE-DESCENT PARSER ENGINE ---

class ExpressionParser(private val str: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        pos++
        ch = if (pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < str.length) throw RuntimeException("Unexpected expression character")
        return x
    }

    // Expression = Term | Expression `+` Term | Expression `-` Term
    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else break
        }
        return x
    }

    // Term = Factor | Term `*` Factor | Term `/` Factor | Term `%` Factor
    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('×'.code) || eat('*'.code)) {
                x *= parseFactor()
            } else if (eat('÷'.code) || eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor
            } else if (eat('%'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Modulo by zero")
                x %= divisor
            } else {
                break
            }
        }
        return x
    }

    // Factor = `+` Factor | `-` Factor | `(` Expression `)` | Number
    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = this.pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                nextChar()
            }
            val numStr = str.substring(startPos, this.pos)
            x = numStr.toDoubleOrNull() ?: 0.0
        } else {
            throw RuntimeException("Unexpected: " + ch.toChar())
        }

        // Postfix percentage evaluation (e.g., 50% = 0.5)
        while (true) {
            // Skip spaces to peek if '%' is next
            var peekPos = pos
            var peekCh = ch
            while (peekCh == ' '.code) {
                peekPos++
                peekCh = if (peekPos < str.length) str[peekPos].code else -1
            }
            if (peekCh == '%'.code) {
                // Peek the non-space char after '%' to see if it is binary
                var nextPos = peekPos + 1
                var nextCh = if (nextPos < str.length) str[nextPos].code else -1
                while (nextCh == ' '.code) {
                    nextPos++
                    nextCh = if (nextPos < str.length) str[nextPos].code else -1
                }
                val isBinary = (nextCh >= '0'.code && nextCh <= '9'.code) || nextCh == '('.code || nextCh == '-'.code || nextCh == '+'.code
                if (isBinary) {
                    // It is binary modulo, do not eat it here in parseFactor
                    break
                } else {
                    // It is postfix percentage. Consume up to and including '%'
                    pos = peekPos
                    ch = peekCh
                    nextChar() // consume '%'
                    x /= 100.0
                }
            } else {
                break
            }
        }

        return x
    }
}
