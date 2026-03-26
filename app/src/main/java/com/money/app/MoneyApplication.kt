package com.money.app

import android.app.Application
import com.money.app.data.RoomTransactionRepository
import com.money.app.data.TransactionRepository
import com.money.app.data.local.MoneyDatabase
import com.money.app.sms.SmsRuleLoader
import com.money.app.sms.SmsRuleProfile

class MoneyApplication : Application() {
    val smsRules: List<SmsRuleProfile> by lazy { SmsRuleLoader.load(this) }

    val repository: TransactionRepository by lazy {
        val db = MoneyDatabase.getInstance(this)
        RoomTransactionRepository(
            transactionDao = db.transactionDao(),
            customCategoryDao = db.customCategoryDao()
        )
    }
}
