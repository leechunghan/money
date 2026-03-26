package com.money.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import com.money.app.ui.BookkeepingUiState
import com.money.app.ui.BookkeepingViewModel
import com.money.app.ui.BookkeepingViewModelFactory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: BookkeepingViewModel by viewModels {
        val app = application as MoneyApplication
        BookkeepingViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            SmsPermissionGate {
                MoneyScreen(uiState = uiState)
            }
        }
    }
}

@Composable
private fun SmsPermissionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        val receiveGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED

        val readGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (!receiveGranted || !readGranted) {
            launcher.launch(arrayOf(
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS
            ))
        }
    }

    content()
}

@Composable
private fun MoneyScreen(uiState: BookkeepingUiState) {
    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SummaryCards(uiState = uiState)
            }
            item {
                CategorySummary(uiState = uiState)
            }
            item {
                Text(
                    text = "거래 내역",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(uiState.transactions, key = { it.id }) { tx ->
                TransactionRow(tx)
            }
        }
    }
}

@Composable
private fun SummaryCards(uiState: BookkeepingUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "수입", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
            Text(text = formatMoney(uiState.totalIncome), style = MaterialTheme.typography.titleLarge)
            Divider()
            Text(text = "지출", color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
            Text(text = formatMoney(uiState.totalExpense), style = MaterialTheme.typography.titleLarge)
            Divider()
            Text(text = "잔액", fontWeight = FontWeight.Bold)
            Text(text = formatMoney(uiState.balance), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun CategorySummary(uiState: BookkeepingUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "카테고리별 합계",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (uiState.categoryTotals.isEmpty()) {
                Text(text = "아직 자동 입력된 거래가 없습니다.")
            } else {
                uiState.categoryTotals.entries
                    .sortedByDescending { it.value }
                    .forEach { (category, amount) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = category.label)
                            Text(text = formatMoney(amount))
                        }
                    }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: Transaction) {
    val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.KOREA)
    val sign = if (tx.type == TransactionType.INCOME) "+" else "-"
    val color = if (tx.type == TransactionType.INCOME) Color(0xFF1565C0) else Color(0xFFC62828)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = tx.category.label, fontWeight = FontWeight.Bold)
                Text(text = "$sign${formatMoney(tx.amount)}", color = color, fontWeight = FontWeight.Bold)
            }
            Text(text = "${dateFormat.format(Date(tx.createdAt))} · ${tx.source}")
            if (tx.sender != null) {
                Text(text = "발신: ${tx.sender}")
            }
            Text(text = tx.memo)
        }
    }
}

private fun formatMoney(amount: Long): String {
    return "${NumberFormat.getNumberInstance(Locale.KOREA).format(amount)}원"
}
