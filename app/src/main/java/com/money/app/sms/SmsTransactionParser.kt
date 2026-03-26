package com.money.app.sms

import com.money.app.model.Category
import com.money.app.model.Transaction
import com.money.app.model.TransactionType

class SmsTransactionParser {
    private val amountPattern = Regex("""(\d{1,3}(?:,\d{3})+|\d+)\s*원""")

    fun parse(body: String, sender: String?): Transaction? {
        val amount = extractAmount(body) ?: return null
        val type = inferType(body) ?: return null
        val category = inferCategory(body, type)
        val memo = body.lines().firstOrNull().orEmpty().take(80)

        return Transaction(
            amount = amount,
            type = type,
            category = category,
            memo = memo,
            source = "SMS",
            sender = sender
        )
    }

    private fun extractAmount(text: String): Long? {
        return amountPattern.find(text)
            ?.groupValues
            ?.getOrNull(1)
            ?.replace(",", "")
            ?.toLongOrNull()
    }

    private fun inferType(text: String): TransactionType? {
        val normalized = text.lowercase()
        val incomeKeywords = listOf("입금", "급여", "환급", "이체입금", "입급")
        val expenseKeywords = listOf("출금", "결제", "승인", "사용", "자동이체", "납부")

        if (incomeKeywords.any { normalized.contains(it) }) return TransactionType.INCOME
        if (expenseKeywords.any { normalized.contains(it) }) return TransactionType.EXPENSE
        return null
    }

    private fun inferCategory(text: String, type: TransactionType): Category {
        val normalized = text.lowercase()

        if (type == TransactionType.INCOME) {
            if (listOf("급여", "월급", "salary", "상여").any { normalized.contains(it) }) {
                return Category.SALARY
            }
            return Category.EXTRA_INCOME
        }

        return when {
            listOf("편의점", "식당", "카페", "배달", "푸드", "치킨", "커피", "버거", "음식").any { normalized.contains(it) } -> Category.FOOD
            listOf("버스", "지하철", "택시", "주유", "고속도로", "교통").any { normalized.contains(it) } -> Category.TRANSPORT
            listOf("쿠팡", "마켓", "쇼핑", "스토어", "백화점", "네이버").any { normalized.contains(it) } -> Category.SHOPPING
            listOf("월세", "관리비", "전기", "수도", "가스", "통신", "인터넷").any { normalized.contains(it) } -> Category.HOUSING
            listOf("병원", "약국", "의원", "진료", "약제").any { normalized.contains(it) } -> Category.MEDICAL
            listOf("영화", "넷플릭스", "게임", "여행", "공연", "여가").any { normalized.contains(it) } -> Category.LEISURE
            listOf("마트", "생활", "다이소", "올리브영").any { normalized.contains(it) } -> Category.LIVING
            else -> Category.ETC_EXPENSE
        }
    }
}
