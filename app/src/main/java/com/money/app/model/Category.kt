package com.money.app.model

enum class Category(val label: String, val type: TransactionType?) {
    FOOD("식비", TransactionType.EXPENSE),
    TRANSPORT("교통", TransactionType.EXPENSE),
    SHOPPING("쇼핑", TransactionType.EXPENSE),
    HOUSING("주거", TransactionType.EXPENSE),
    MEDICAL("의료", TransactionType.EXPENSE),
    LEISURE("여가", TransactionType.EXPENSE),
    LIVING("생활", TransactionType.EXPENSE),
    SALARY("급여", TransactionType.INCOME),
    EXTRA_INCOME("기타수입", TransactionType.INCOME),
    ETC_EXPENSE("기타지출", TransactionType.EXPENSE),
    UNKNOWN("미분류", null)
}

fun Category.isSelectableFor(type: TransactionType): Boolean {
    return when (type) {
        TransactionType.INCOME -> this.type == TransactionType.INCOME || this == Category.UNKNOWN
        TransactionType.EXPENSE -> this.type == TransactionType.EXPENSE || this == Category.UNKNOWN
    }
}
