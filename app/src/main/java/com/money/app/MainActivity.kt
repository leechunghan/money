package com.money.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.money.app.model.Category
import com.money.app.model.CustomCategory
import com.money.app.model.Transaction
import com.money.app.model.TransactionType
import com.money.app.model.isSelectableFor
import com.money.app.ui.BookkeepingUiState
import com.money.app.ui.BookkeepingViewModel
import com.money.app.ui.BookkeepingViewModelFactory
import com.money.app.ui.PeriodSummaryRow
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
                MoneyScreen(
                    uiState = uiState,
                    onCategoryChange = { id, category ->
                        viewModel.updateCategory(id, category)
                    },
                    onCustomCategoryChange = { id, customId ->
                        viewModel.updateCustomCategory(id, customId)
                    },
                    onAddCustomCategory = { name, type ->
                        viewModel.addCustomCategory(name, type)
                    },
                    onDeleteCustomCategory = { id ->
                        viewModel.deleteCustomCategory(id)
                    },
                )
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
private fun MoneyScreen(
    uiState: BookkeepingUiState,
    onCategoryChange: (String, Category) -> Unit,
    onCustomCategoryChange: (String, String?) -> Unit,
    onAddCustomCategory: (String, TransactionType) -> Unit,
    onDeleteCustomCategory: (String) -> Unit
) {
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
                CustomCategoryManagerCard(
                    categories = uiState.customCategories,
                    onAdd = onAddCustomCategory,
                    onDelete = onDeleteCustomCategory
                )
            }
            item {
                CategorySummary(uiState = uiState)
            }
            item {
                PeriodChartCard(
                    title = "최근 7일 통계",
                    rows = uiState.weeklyRows
                )
            }
            item {
                PeriodChartCard(
                    title = "최근 30일 통계",
                    rows = uiState.monthlyRows
                )
            }
            item {
                Text(
                    text = "거래 내역",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(uiState.transactions, key = { it.id }) { tx ->
                TransactionRow(
                    tx = tx,
                    customCategories = uiState.customCategories,
                    onCategoryChange = onCategoryChange,
                    onCustomCategoryChange = onCustomCategoryChange
                )
            }
        }
    }
}

@Composable
private fun CustomCategoryManagerCard(
    categories: List<CustomCategory>,
    onAdd: (String, TransactionType) -> Unit,
    onDelete: (String) -> Unit
) {
    var inputName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var typeExpanded by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "커스텀 카테고리",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "유형")
                Row(
                    modifier = Modifier
                        .clickable { typeExpanded = true }
                        .background(Color(0xFFF5F5F5))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = if (selectedType == TransactionType.INCOME) "수입" else "지출")
                }
                DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("지출") },
                        onClick = {
                            selectedType = TransactionType.EXPENSE
                            typeExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("수입") },
                        onClick = {
                            selectedType = TransactionType.INCOME
                            typeExpanded = false
                        }
                    )
                }
            }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = inputName,
                onValueChange = { inputName = it },
                label = { Text("카테고리 이름") },
                singleLine = true
            )
            Button(
                onClick = {
                    onAdd(inputName, selectedType)
                    inputName = ""
                },
                enabled = inputName.isNotBlank()
            ) {
                Text("카테고리 추가")
            }
            if (categories.isEmpty()) {
                Text("등록된 커스텀 카테고리가 없습니다.")
            } else {
                categories.forEach { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val typeLabel = if (category.type == TransactionType.INCOME) "수입" else "지출"
                        Text("${category.label} ($typeLabel)")
                        TextButton(onClick = { onDelete(category.id) }) {
                            Text("삭제")
                        }
                    }
                }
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
            if (uiState.customCategoryTotals.isNotEmpty()) {
                Divider()
                Text(text = "커스텀 카테고리 합계", fontWeight = FontWeight.Bold)
                uiState.customCategoryTotals.entries
                    .sortedByDescending { it.value }
                    .forEach { (customId, amount) ->
                        val label = uiState.customCategories.firstOrNull { it.id == customId }?.label ?: "삭제된 카테고리"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = label)
                            Text(text = formatMoney(amount))
                        }
                    }
            }
        }
    }
}

@Composable
private fun PeriodChartCard(
    title: String,
    rows: List<PeriodSummaryRow>
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (rows.isEmpty()) {
                Text("기간 내 거래가 없습니다.")
                return@Column
            }

            val maxAmount = rows.maxOf { maxOf(it.income, it.expense) }.coerceAtLeast(1L)
            rows.forEach { row ->
                Text(text = row.label, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AmountBar(
                        label = "수입",
                        amount = row.income,
                        maxAmount = maxAmount,
                        color = Color(0xFF1565C0)
                    )
                    AmountBar(
                        label = "지출",
                        amount = row.expense,
                        maxAmount = maxAmount,
                        color = Color(0xFFC62828)
                    )
                }
            }
        }
    }
}

@Composable
private fun AmountBar(
    label: String,
    amount: Long,
    maxAmount: Long,
    color: Color
) {
    val ratio = (amount.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = label, modifier = Modifier.width(32.dp))
        Row(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .background(Color(0xFFECEFF1))
        ) {
            if (ratio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio)
                        .background(color)
                )
            }
        }
        Text(text = formatMoney(amount))
    }
}

@Composable
private fun TransactionRow(
    tx: Transaction,
    customCategories: List<CustomCategory>,
    onCategoryChange: (String, Category) -> Unit,
    onCustomCategoryChange: (String, String?) -> Unit
) {
    val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.KOREA)
    val sign = if (tx.type == TransactionType.INCOME) "+" else "-"
    val color = if (tx.type == TransactionType.INCOME) Color(0xFF1565C0) else Color(0xFFC62828)
    val selectedCustom = customCategories.firstOrNull { it.id == tx.customCategoryId }
    val title = selectedCustom?.label ?: tx.category.label

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = title, fontWeight = FontWeight.Bold)
                Text(text = "$sign${formatMoney(tx.amount)}", color = color, fontWeight = FontWeight.Bold)
            }
            Text(text = "${dateFormat.format(Date(tx.createdAt))} · ${tx.source}")
            if (tx.sender != null) {
                Text(text = "발신: ${tx.sender}")
            }
            Text(text = tx.memo)
            CategorySelector(
                currentCategory = tx.category,
                currentCustomCategoryId = tx.customCategoryId,
                type = tx.type,
                customCategories = customCategories,
                onSelectCategory = { category -> onCategoryChange(tx.id, category) },
                onSelectCustomCategory = { customId ->
                    onCustomCategoryChange(tx.id, customId)
                }
            )
        }
    }
}

@Composable
private fun CategorySelector(
    currentCategory: Category,
    currentCustomCategoryId: String?,
    type: TransactionType,
    customCategories: List<CustomCategory>,
    onSelectCategory: (Category) -> Unit,
    onSelectCustomCategory: (String?) -> Unit
) {
    var baseExpanded by remember { mutableStateOf(false) }
    var customExpanded by remember { mutableStateOf(false) }
    val selectableBase = Category.entries.filter { it.isSelectableFor(type) }
    val selectableCustom = customCategories.filter { it.type == type }
    val customLabel = selectableCustom.firstOrNull { it.id == currentCustomCategoryId }?.label ?: "없음"

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "카테고리 수정",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF546E7A)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .clickable { baseExpanded = true }
                    .background(Color(0xFFF5F5F5))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = "기본: ${currentCategory.label} ▼")
            }
            DropdownMenu(expanded = baseExpanded, onDismissRequest = { baseExpanded = false }) {
                selectableBase.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.label) },
                        onClick = {
                            baseExpanded = false
                            onSelectCategory(category)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clickable { customExpanded = true }
                    .background(Color(0xFFF5F5F5))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = "커스텀: $customLabel ▼")
            }
            DropdownMenu(expanded = customExpanded, onDismissRequest = { customExpanded = false }) {
                DropdownMenuItem(
                    text = { Text("없음") },
                    onClick = {
                        customExpanded = false
                        onSelectCustomCategory(null)
                    }
                )
                selectableCustom.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.label) },
                        onClick = {
                            customExpanded = false
                            onSelectCustomCategory(category.id)
                        }
                    )
                }
            }
        }
    }
}

private fun formatMoney(amount: Long): String {
    return "${NumberFormat.getNumberInstance(Locale.KOREA).format(amount)}원"
}
