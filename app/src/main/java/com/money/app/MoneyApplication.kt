package com.money.app

import android.app.Application
import com.money.app.data.InMemoryTransactionRepository
import com.money.app.data.TransactionRepository

class MoneyApplication : Application() {
    val repository: TransactionRepository by lazy { InMemoryTransactionRepository() }
}
