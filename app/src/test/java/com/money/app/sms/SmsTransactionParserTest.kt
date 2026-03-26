package com.money.app.sms

import com.money.app.model.Category
import com.money.app.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SmsTransactionParserTest {

    private val parser = SmsTransactionParser()

    @Test
    fun parse_expense_sms_returns_food_expense() {
        val body = "[카드승인] 스타벅스 결제 5,600원 일시불"

        val transaction = parser.parse(body = body, sender = "15881234")

        assertNotNull(transaction)
        assertEquals(5600L, transaction?.amount)
        assertEquals(TransactionType.EXPENSE, transaction?.type)
        assertEquals(Category.FOOD, transaction?.category)
    }

    @Test
    fun parse_income_sms_returns_salary_income() {
        val body = "[입금] 2,500,000원 급여 이체입금"

        val transaction = parser.parse(body = body, sender = "국민은행")

        assertNotNull(transaction)
        assertEquals(2_500_000L, transaction?.amount)
        assertEquals(TransactionType.INCOME, transaction?.type)
        assertEquals(Category.SALARY, transaction?.category)
    }

    @Test
    fun parse_unrecognized_sms_returns_null() {
        val body = "안녕하세요 이벤트 안내 문자입니다."

        val transaction = parser.parse(body = body, sender = "광고")

        assertNull(transaction)
    }

    @Test
    fun parse_expense_sms_with_balance_uses_payment_amount() {
        val body = "[카드] 승인 12,300원 잔액 1,245,900원"

        val transaction = parser.parse(body = body, sender = "카드사")

        assertNotNull(transaction)
        assertEquals(12_300L, transaction?.amount)
        assertEquals(TransactionType.EXPENSE, transaction?.type)
    }

    @Test
    fun parse_bank_style_debit_sms_returns_expense() {
        val body = "[OO은행] 체크카드 사용 8,900원 (버스)"

        val transaction = parser.parse(body = body, sender = "OO은행")

        assertNotNull(transaction)
        assertEquals(8_900L, transaction?.amount)
        assertEquals(TransactionType.EXPENSE, transaction?.type)
        assertEquals(Category.TRANSPORT, transaction?.category)
    }

    @Test
    fun parse_with_profile_rule_applies_profile_keywords() {
        val profile = SmsRuleProfile(
            name = "TEST_PROFILE",
            senderKeywords = listOf("테스트카드"),
            incomeKeywords = listOf("테스트입금"),
            expenseKeywords = listOf("테스트결제"),
            categoryKeywords = mapOf(
                Category.FOOD to listOf("테스트식당")
            )
        )
        val profiledParser = SmsTransactionParser(ruleProfiles = listOf(profile))
        val body = "[테스트카드] 테스트결제 9,900원 테스트식당"

        val transaction = profiledParser.parse(body = body, sender = "테스트카드")

        assertNotNull(transaction)
        assertEquals(TransactionType.EXPENSE, transaction?.type)
        assertEquals(Category.FOOD, transaction?.category)
        assertEquals(9_900L, transaction?.amount)
    }
}
