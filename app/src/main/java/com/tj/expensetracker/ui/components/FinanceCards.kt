package com.tj.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tj.expensetracker.ui.theme.AppVisualStyle
import com.tj.expensetracker.ui.theme.ExpenseContainerDark
import com.tj.expensetracker.ui.theme.ExpenseContainerLight
import com.tj.expensetracker.ui.theme.ExpenseRed
import com.tj.expensetracker.ui.theme.ExpenseRedDark
import com.tj.expensetracker.ui.theme.GlassSurface
import com.tj.expensetracker.ui.theme.IncomeContainerDark
import com.tj.expensetracker.ui.theme.IncomeContainerLight
import com.tj.expensetracker.ui.theme.IncomeGreen
import com.tj.expensetracker.ui.theme.IncomeGreenDark
import com.tj.expensetracker.ui.theme.LocalIsDarkTheme
import com.tj.expensetracker.util.CurrencyFormatter

@Composable
fun FinanceSurface(
    visualStyle: AppVisualStyle,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()

    if (visualStyle == AppVisualStyle.GLASS) {
        GlassSurface(
            modifier = modifier,
            shape = shape,
            content = content
        )
    } else {
        // Soft Claymorphic 3D Bubble Surface
        val bubbleGradient = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1E293B),
                    Color(0xFF0F172A)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFF8FAFC)
                )
            )
        }

        val bubbleBorder = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.20f),
                    Color.White.copy(alpha = 0.05f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFE2E8F0)
                )
            )
        }

        Box(
            modifier = modifier
                .shadow(
                    elevation = if (isDark) 10.dp else 6.dp,
                    shape = shape,
                    ambientColor = if (isDark) Color(0xFF0284C7).copy(alpha = 0.25f) else Color(0xFF0284C7).copy(alpha = 0.10f),
                    spotColor = if (isDark) Color.Black.copy(alpha = 0.40f) else Color(0xFF0F172A).copy(alpha = 0.08f)
                )
                .clip(shape)
                .background(bubbleGradient)
                .border(width = 1.5.dp, brush = bubbleBorder, shape = shape),
            content = content
        )
    }
}

@Composable
fun FinanceBalanceCard(
    currentBalance: Long,
    bankBalance: Long,
    visualStyle: AppVisualStyle,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current ?: false

    FinanceSurface(
        visualStyle = visualStyle,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(36.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "Total Balance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "INR (₹)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = CurrencyFormatter.formatInr(currentBalance),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bank Starting Balance",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = CurrencyFormatter.formatInr(bankBalance),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun FinanceSummaryCard(
    title: String,
    amount: Long,
    isIncome: Boolean,
    visualStyle: AppVisualStyle,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current ?: false

    val accentColor = if (isIncome) {
        if (isDark) IncomeGreenDark else IncomeGreen
    } else {
        if (isDark) ExpenseRedDark else ExpenseRed
    }

    val containerColor = if (isIncome) {
        if (isDark) IncomeContainerDark else IncomeContainerLight
    } else {
        if (isDark) ExpenseContainerDark else ExpenseContainerLight
    }

    FinanceSurface(
        visualStyle = visualStyle,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = CurrencyFormatter.formatInr(amount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}
