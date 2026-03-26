package com.money.app.sms

import com.money.app.model.Category
import com.money.app.model.Transaction
import com.money.app.model.TransactionType

class SmsTransactionParser(
    private val ruleProfiles: List<SmsRuleProfile> = emptyList()
) {
    private val amountPattern = Regex("""(\d{1,3}(?:,\d{3})+|\d+)\s*원""")

    fun parse(body: String, sender: String?): Transaction? {
        val type = inferType(body, sender) ?: return null
        val amount = extractAmount(body) ?: return null
        val category = inferCategory(body, type, sender)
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
        val matches = amountPattern.findAll(text).toList()
        if (matches.isEmpty()) return null

        // 잔액(잔액/남은금액) 키워드가 금액 바로 앞에 붙은 경우는 거래금액 후보에서 제외한다.
        val candidates = matches.filterNot { match ->
            val head = text.substring((match.range.first - 8).coerceAtLeast(0), match.range.first)
            val headContext = head.lowercase()
            headContext.contains("잔액") || headContext.contains("남은") || headContext.contains("가능금액")
        }
        val target = candidates.firstOrNull() ?: matches.firstOrNull() ?: return null

        return parseAmount(target.value)
    }

    private fun parseAmount(raw: String): Long? {
        return raw.replace("원", "").replace(",", "").trim().toLongOrNull()
    }

    private fun inferType(text: String, sender: String?): TransactionType? {
        val normalized = text.lowercase()
        val candidateRules = pickCandidateRules(sender)

        candidateRules.forEach { rule ->
            rule.inferType(normalized)?.let { return it }
        }

        val incomeKeywords = listOf(
            "입금", "급여", "환급", "이체입금", "입급", "송금받음", "급여이체", "캐시백", "정산입금"
        )
        val expenseKeywords = listOf(
            "출금", "결제", "승인", "사용", "자동이체", "납부", "매입", "인출", "카드", "체크"
        )

        if (incomeKeywords.any { normalized.contains(it) }) return TransactionType.INCOME
        if (expenseKeywords.any { normalized.contains(it) }) return TransactionType.EXPENSE
        return null
    }

    private fun inferCategory(text: String, type: TransactionType, sender: String?): Category {
        val normalized = text.lowercase()

        if (type == TransactionType.INCOME) {
            if (listOf("급여", "월급", "salary", "상여").any { normalized.contains(it) }) {
                return Category.SALARY
            }
            return Category.EXTRA_INCOME
        }

        val candidateRules = pickCandidateRules(sender)
        candidateRules.forEach { rule ->
            rule.inferCategory(normalized)?.let { return it }
        }

        return when {
            listOf("편의점", "식당", "카페", "배달", "푸드", "치킨", "커피", "버거", "음식", "스타벅스").any { normalized.contains(it) } -> Category.FOOD
            listOf("버스", "지하철", "택시", "주유", "고속도로", "교통").any { normalized.contains(it) } -> Category.TRANSPORT
            listOf("쿠팡", "마켓", "쇼핑", "스토어", "백화점", "네이버", "11번가", "지마켓").any { normalized.contains(it) } -> Category.SHOPPING
            listOf("월세", "관리비", "전기", "수도", "가스", "통신", "인터넷").any { normalized.contains(it) } -> Category.HOUSING
            listOf("병원", "약국", "의원", "진료", "약제", "치과", "한의원").any { normalized.contains(it) } -> Category.MEDICAL
            listOf("영화", "넷플릭스", "게임", "여행", "공연", "여가", "티빙", "왓챠").any { normalized.contains(it) } -> Category.LEISURE
            listOf("마트", "생활", "다이소", "올리브영").any { normalized.contains(it) } -> Category.LIVING
            else -> Category.ETC_EXPENSE
        }
    }

    private fun pickCandidateRules(sender: String?): List<SmsRuleProfile> {
        val senderMatched = ruleProfiles.filter { it.matchesSender(sender) }
        return if (senderMatched.isNotEmpty()) senderMatched else ruleProfiles
    }
}
