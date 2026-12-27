package com.tj.expensetracker.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryConfig {

    val EXPENSE_CATEGORIES = listOf(
        "Food",
        "Groceries",
        "Travel",
        "Shopping",
        "Bills",
        "Electricity",
        "Education",
        "Health",
        "Entertainment",
        "Mobile & Internet",
        "Personal Care",
        "Home",
        "Transport",
        "Gifts",
        "Other"
    )

    val INCOME_CATEGORIES = listOf(
        "Salary",
        "Freelance",
        "Business",
        "Scholarship",
        "Investment Income",
        "Gift",
        "Refund",
        "Other"
    )

    fun getCategoriesForType(type: String): List<String> {
        return if (type == "Income") INCOME_CATEGORIES else EXPENSE_CATEGORIES
    }

    fun getCategoryIcon(categoryName: String): ImageVector {
        return when (categoryName.lowercase().trim()) {
            "food" -> Icons.Default.Fastfood
            "groceries" -> Icons.Default.ShoppingCart
            "travel" -> Icons.Default.DirectionsCar
            "shopping" -> Icons.Default.ShoppingBag
            "bills" -> Icons.Default.ReceiptLong
            "electricity" -> Icons.Default.Bolt
            "education", "scholarship" -> Icons.Default.School
            "health" -> Icons.Default.MedicalServices
            "entertainment" -> Icons.Default.Movie
            "mobile & internet", "mobile", "internet" -> Icons.Default.Wifi
            "personal care" -> Icons.Default.Face
            "home" -> Icons.Default.Home
            "transport" -> Icons.Default.Commute
            "gifts", "gift" -> Icons.Default.CardGiftcard
            "salary" -> Icons.Default.Payments
            "freelance" -> Icons.Default.Work
            "business" -> Icons.Default.BusinessCenter
            "investment income" -> Icons.Default.TrendingUp
            "refund" -> Icons.Default.Redeem
            else -> Icons.Default.Category
        }
    }
}
