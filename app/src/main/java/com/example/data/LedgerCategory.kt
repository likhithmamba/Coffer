package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

enum class AccentTone {
    TERRACOTTA,
    SAGE,
    AMBER,
    PLUM,
    INK
}

enum class LedgerCategory(
    val id: String,
    val label: String,
    val type: TransactionType,
    val icon: ImageVector,
    val tone: AccentTone
) {
    // Expense categories
    GROCERIES("groceries", "Groceries", TransactionType.EXPENSE, Icons.Outlined.ShoppingCart, AccentTone.SAGE),
    DINING("dining", "Dining", TransactionType.EXPENSE, Icons.Outlined.Restaurant, AccentTone.TERRACOTTA),
    HOUSING("housing", "Housing", TransactionType.EXPENSE, Icons.Outlined.Home, AccentTone.AMBER),
    TRANSPORT("transport", "Transport", TransactionType.EXPENSE, Icons.Outlined.DirectionsCar, AccentTone.INK),
    UTILITIES("utilities", "Utilities", TransactionType.EXPENSE, Icons.Outlined.Bolt, AccentTone.AMBER),
    HEALTHCARE("healthcare", "Healthcare", TransactionType.EXPENSE, Icons.Outlined.LocalHospital, AccentTone.TERRACOTTA),
    ENTERTAINMENT("entertainment", "Leisure", TransactionType.EXPENSE, Icons.Outlined.TheaterComedy, AccentTone.PLUM),
    SHOPPING("shopping", "Shopping", TransactionType.EXPENSE, Icons.Outlined.ShoppingBag, AccentTone.PLUM),
    TRAVEL("travel", "Travel", TransactionType.EXPENSE, Icons.Outlined.Flight, AccentTone.INK),
    EDUCATION("education", "Education", TransactionType.EXPENSE, Icons.Outlined.School, AccentTone.SAGE),
    SAVINGS("savings", "Savings", TransactionType.EXPENSE, Icons.Outlined.Savings, AccentTone.SAGE),
    OTHER_EXPENSE("other_expense", "Other", TransactionType.EXPENSE, Icons.Outlined.MoreHoriz, AccentTone.INK),

    // Income categories
    SALARY("salary", "Salary", TransactionType.INCOME, Icons.Outlined.WorkOutline, AccentTone.SAGE),
    FREELANCE("freelance", "Freelance", TransactionType.INCOME, Icons.Outlined.LaptopMac, AccentTone.AMBER),
    INVESTMENT("investment", "Investment", TransactionType.INCOME, Icons.Outlined.TrendingUp, AccentTone.SAGE),
    GIFT("gift", "Gift", TransactionType.INCOME, Icons.Outlined.CardGiftcard, AccentTone.PLUM),
    REFUND("refund", "Refund", TransactionType.INCOME, Icons.Outlined.Replay, AccentTone.INK),
    OTHER_INCOME("other_income", "Other Income", TransactionType.INCOME, Icons.Outlined.AccountBalance, AccentTone.SAGE);

    companion object {
        val expenseCategories: List<LedgerCategory> = entries.filter { it.type == TransactionType.EXPENSE }
        val incomeCategories: List<LedgerCategory> = entries.filter { it.type == TransactionType.INCOME }

        fun forType(type: TransactionType): List<LedgerCategory> =
            if (type == TransactionType.INCOME) incomeCategories else expenseCategories

        fun byId(id: String): LedgerCategory =
            entries.firstOrNull { it.id == id } ?: OTHER_EXPENSE
    }
}
