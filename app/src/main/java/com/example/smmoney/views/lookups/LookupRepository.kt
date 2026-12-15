package com.example.smmoney.views.lookups

import com.example.smmoney.misc.Enums
import com.example.smmoney.records.CategoryBudgetClass
import com.example.smmoney.records.CategoryClass
import com.example.smmoney.records.ClassNameClass
import com.example.smmoney.records.IDClass
import com.example.smmoney.records.PayeeClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class LookupType(val id: Int) {
    CATEGORY(5),
    PAYEE(4),
    CLASS(6),
    ID(7)
}

data class LookupEntry(
    val name: String,
    val categoryType: Int = Enums.kCategoryExpense,
    val hasBudget: Boolean = false,
)

object LookupRepository {

    suspend fun getItems(type: LookupType): List<LookupEntry> = withContext(Dispatchers.IO) {
        when (type) {
            LookupType.CATEGORY -> {
                val names = CategoryClass.allCategoryNamesInDatabase()
                names.sortWith(String.CASE_INSENSITIVE_ORDER)
                names.map { name ->
                    val catId = CategoryClass.idForCategory(name)
                    val cat = if (catId > 0) CategoryClass(catId) else null
                    val catType = cat?.type ?: Enums.kCategoryExpense
                    val hasBudget = cat?.hasBudget() == true
                    LookupEntry(name = name, categoryType = catType, hasBudget = hasBudget)
                }
            }
            LookupType.PAYEE -> {
                val names = PayeeClass.allPayeesInDatabase()
                names.sortWith(String.CASE_INSENSITIVE_ORDER)
                names.map { LookupEntry(name = it) }
            }
            LookupType.CLASS -> {
                val names = ClassNameClass.allClassNamesInDatabase()
                names.sortWith(String.CASE_INSENSITIVE_ORDER)
                names.map { LookupEntry(name = it) }
            }
            LookupType.ID -> {
                val names = IDClass.allIDsInDatabase()
                names.sortWith(String.CASE_INSENSITIVE_ORDER)
                names.map { LookupEntry(name = it) }
            }
        }
    }

    suspend fun addItem(type: LookupType, name: String, categoryType: Int = Enums.kCategoryExpense) = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return@withContext

        when (type) {
            LookupType.CATEGORY -> CategoryClass.insertIntoDatabase(trimmed, categoryType)
            LookupType.PAYEE -> PayeeClass.insertIntoDatabase(trimmed)
            LookupType.CLASS -> ClassNameClass.insertIntoDatabase(trimmed)
            LookupType.ID -> IDClass.insertIntoDatabase(trimmed)
        }
    }

    suspend fun renameItem(
        type: LookupType,
        originalName: String,
        newName: String,
        updateEverywhere: Boolean,
        categoryType: Int? = null
    ) = withContext(Dispatchers.IO) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return@withContext

        when (type) {
            LookupType.CATEGORY -> {
                CategoryClass.renameFromToInDatabase(originalName, trimmed, updateEverywhere)
                if (categoryType != null) {
                    val catId = CategoryClass.idForCategory(trimmed)
                    if (catId > 0) {
                        val cat = CategoryClass(catId)
                        if (cat.type != categoryType) {
                            cat.type = categoryType
                            cat.saveToDatabase()
                        }
                    }
                }
            }
            LookupType.PAYEE -> PayeeClass.renameFromToInDatabase(originalName, trimmed, updateEverywhere)
            LookupType.CLASS -> ClassNameClass.renameFromToInDatabase(originalName, trimmed, updateEverywhere)
            LookupType.ID -> IDClass.renameFromToInDatabase(originalName, trimmed, updateEverywhere)
        }
    }

    suspend fun deleteItem(type: LookupType, name: String) = withContext(Dispatchers.IO) {
        when (type) {
            LookupType.CATEGORY -> {
                val catId = CategoryClass.idForCategory(name)
                if (catId > 0) {
                    val category = CategoryClass(catId)
                    category.deleteFromDatabase()
                    CategoryBudgetClass.deleteCategoryBudgetItemsForCateory(name)
                }
            }
            LookupType.PAYEE -> {
                val id = PayeeClass.idForPayee(name)
                if (id > 0) PayeeClass(id).deleteFromDatabase()
            }
            LookupType.CLASS -> {
                val id = ClassNameClass.idForClass(name)
                if (id > 0) ClassNameClass(id).deleteFromDatabase()
            }
            LookupType.ID -> {
                val id = IDClass.idForID(name)
                if (id > 0) IDClass(id).deleteFromDatabase()
            }
        }
    }
}
