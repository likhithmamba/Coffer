package com.example.data

object DefaultMerchantRules {
    val starterRules: List<MerchantRuleEntity> = listOf(
        // Dining
        MerchantRuleEntity(keyword = "swiggy", categoryId = LedgerCategory.DINING.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "zomato", categoryId = LedgerCategory.DINING.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "starbucks", categoryId = LedgerCategory.DINING.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "cafe", categoryId = LedgerCategory.DINING.id, type = TransactionType.EXPENSE),
        // Groceries
        MerchantRuleEntity(keyword = "blinkit", categoryId = LedgerCategory.GROCERIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "zepto", categoryId = LedgerCategory.GROCERIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "bigbasket", categoryId = LedgerCategory.GROCERIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "dmart", categoryId = LedgerCategory.GROCERIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "instamart", categoryId = LedgerCategory.GROCERIES.id, type = TransactionType.EXPENSE),
        // Transport
        MerchantRuleEntity(keyword = "uber", categoryId = LedgerCategory.TRANSPORT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "ola", categoryId = LedgerCategory.TRANSPORT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "rapido", categoryId = LedgerCategory.TRANSPORT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "metro", categoryId = LedgerCategory.TRANSPORT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "petrol", categoryId = LedgerCategory.TRANSPORT.id, type = TransactionType.EXPENSE),
        // Shopping
        MerchantRuleEntity(keyword = "amazon", categoryId = LedgerCategory.SHOPPING.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "flipkart", categoryId = LedgerCategory.SHOPPING.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "myntra", categoryId = LedgerCategory.SHOPPING.id, type = TransactionType.EXPENSE),
        // Leisure & Subscriptions
        MerchantRuleEntity(keyword = "netflix", categoryId = LedgerCategory.ENTERTAINMENT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "spotify", categoryId = LedgerCategory.ENTERTAINMENT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "hotstar", categoryId = LedgerCategory.ENTERTAINMENT.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "bookmyshow", categoryId = LedgerCategory.ENTERTAINMENT.id, type = TransactionType.EXPENSE),
        // Utilities
        MerchantRuleEntity(keyword = "jio", categoryId = LedgerCategory.UTILITIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "airtel", categoryId = LedgerCategory.UTILITIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "electricity", categoryId = LedgerCategory.UTILITIES.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "broadband", categoryId = LedgerCategory.UTILITIES.id, type = TransactionType.EXPENSE),
        // Healthcare
        MerchantRuleEntity(keyword = "apollo", categoryId = LedgerCategory.HEALTHCARE.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "1mg", categoryId = LedgerCategory.HEALTHCARE.id, type = TransactionType.EXPENSE),
        MerchantRuleEntity(keyword = "pharmacy", categoryId = LedgerCategory.HEALTHCARE.id, type = TransactionType.EXPENSE),
        // Income
        MerchantRuleEntity(keyword = "salary", categoryId = LedgerCategory.SALARY.id, type = TransactionType.INCOME),
        MerchantRuleEntity(keyword = "refund", categoryId = LedgerCategory.REFUND.id, type = TransactionType.INCOME),
        MerchantRuleEntity(keyword = "cashback", categoryId = LedgerCategory.REFUND.id, type = TransactionType.INCOME)
    )
}
