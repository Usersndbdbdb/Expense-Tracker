package com.tj.expensetracker.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Claymorphism Color Tokens
val ClayMintLight = Color(0xFFD1FAE5)
val ClayMintDark = Color(0xFF065F46)
val ClaySkyLight = Color(0xFFE0F2FE)
val ClaySkyDark = Color(0xFF075985)
val ClayRoseLight = Color(0xFFFFE4E6)
val ClayRoseDark = Color(0xFF9F1239)
val ClayLavenderLight = Color(0xFFEDE9FE)
val ClayLavenderDark = Color(0xFF5B21B6)

@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    containerColor: Color? = null,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()

    val surfaceColor = containerColor ?: if (isDark) {
        Color(0xFF1E293B)
    } else {
        Color(0xFFFFFFFF)
    }

    val clayGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                surfaceColor.copy(alpha = 0.95f),
                Color(0xFF0F172A)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White,
                surfaceColor.copy(alpha = 0.88f)
            )
        )
    }

    val clayBorder = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color.Black.copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White,
                Color(0xFFCBD5E1).copy(alpha = 0.8f)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.35f) else Color(0xFF0284C7).copy(alpha = 0.15f),
                spotColor = if (isDark) Color.Black.copy(alpha = 0.50f) else Color(0xFF0F172A).copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(clayGradient)
            .border(width = 2.dp, brush = clayBorder, shape = shape),
        content = content
    )
}

@Composable
fun ClayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    containerColor: Color = Color(0xFF0284C7),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ClayButtonPressScale"
    )

    val shadowElevation = if (isPressed) 2.dp else 8.dp

    val buttonGradient = Brush.verticalGradient(
        colors = listOf(
            containerColor.copy(alpha = 0.95f),
            containerColor
        )
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = containerColor.copy(alpha = 0.4f),
                spotColor = Color.Black.copy(alpha = 0.3f)
            )
            .clip(shape)
            .background(buttonGradient)
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.5f), Color.Transparent)
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        content = content
    )
}

@Composable
fun ClayIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color? = null
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val bg = containerColor ?: if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)

    ClayButton(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        containerColor = bg
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun ClayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    prefix: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val shape = RoundedCornerShape(26.dp)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 4.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.1f)
            ),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        prefix = prefix?.let { { Text(it) } },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF8FAFC),
            unfocusedContainerColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9)
        )
    )
}

@Composable
fun ClayNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val shape = CircleShape

    Surface(
        shape = shape,
        color = if (isDark) Color(0xFF1E293B) else Color.White,
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.35f else 0.9f),
                        Color.Transparent
                    )
                ),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun ClayChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ChipPressScale"
    )

    val bg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
        label = "ChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "ChipText"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isSelected) 6.dp else 2.dp,
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
fun ClayTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val isExpense = selectedType == "Expense"

    val expenseColor = if (isDark) ExpenseRedDark else ExpenseRed
    val incomeColor = if (isDark) IncomeGreenDark else IncomeGreen

    val expenseBg = if (isDark) ClayRoseDark else ClayRoseLight
    val incomeBg = if (isDark) ClayMintDark else ClayMintLight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(if (isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9))
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.4f), Color.Transparent)
                ),
                shape = CircleShape
            )
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val activeExpenseBg by animateColorAsState(
            targetValue = if (isExpense) expenseBg else Color.Transparent,
            label = "ExpenseBg"
        )
        val activeExpenseText by animateColorAsState(
            targetValue = if (isExpense) expenseColor else MaterialTheme.colorScheme.onSurfaceVariant,
            label = "ExpenseText"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .shadow(if (isExpense) 4.dp else 0.dp, CircleShape)
                .clip(CircleShape)
                .background(activeExpenseBg)
                .clickable { onTypeSelected("Expense") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Expense",
                fontWeight = if (isExpense) FontWeight.Bold else FontWeight.Medium,
                color = activeExpenseText,
                fontSize = 15.sp
            )
        }

        val activeIncomeBg by animateColorAsState(
            targetValue = if (!isExpense) incomeBg else Color.Transparent,
            label = "IncomeBg"
        )
        val activeIncomeText by animateColorAsState(
            targetValue = if (!isExpense) incomeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            label = "IncomeText"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .shadow(if (!isExpense) 4.dp else 0.dp, CircleShape)
                .clip(CircleShape)
                .background(activeIncomeBg)
                .clickable { onTypeSelected("Income") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Income",
                fontWeight = if (!isExpense) FontWeight.Bold else FontWeight.Medium,
                color = activeIncomeText,
                fontSize = 15.sp
            )
        }
    }
}
