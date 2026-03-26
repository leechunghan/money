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
}
