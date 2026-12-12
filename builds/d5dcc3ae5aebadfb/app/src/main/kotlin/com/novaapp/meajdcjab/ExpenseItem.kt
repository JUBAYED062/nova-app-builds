package com.novaapp.meajdcjab

data class ExpenseItem(
    val id: Long,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String
)