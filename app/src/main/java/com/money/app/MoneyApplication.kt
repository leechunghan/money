package com.money.app

import android.app.Application
import com.money.app.data.RoomTransactionRepository
import com.money.app.data.TransactionRepository
import com.money.app.data.local.MoneyDatabase

class MoneyApplication : Application() {
    val repository: TransactionRepository by lazy {
        val db = MoneyDatabase.getInstance(this)
        RoomTransactionRepository(db.transactionDao())
    }
}
