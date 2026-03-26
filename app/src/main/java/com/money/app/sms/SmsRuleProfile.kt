package com.money.app.sms

import com.money.app.model.Category
import com.money.app.model.TransactionType

data class SmsRuleProfile(
    val name: String,
    val senderKeywords: List<String>,
    val incomeKeywords: List<String>,
    val expenseKeywords: List<String>,
    val categoryKeywords: Map<Category, List<String>>
) {
    fun matchesSender(sender: String?): Boolean {
        if (sender.isNullOrBlank()) return false
        val normalized = sender.lowercase()
        return senderKeywords.any { normalized.contains(it.lowercase()) }
    }

    fun inferType(normalizedBody: String): TransactionType? {
        if (incomeKeywords.any { normalizedBody.contains(it.lowercase()) }) return TransactionType.INCOME
        if (expenseKeywords.any { normalizedBody.contains(it.lowercase()) }) return TransactionType.EXPENSE
        return null
    }

    fun inferCategory(normalizedBody: String): Category? {
        return categoryKeywords.entries.firstOrNull { (_, keywords) ->
            keywords.any { normalizedBody.contains(it.lowercase()) }
        }?.key
    }
}
