package com.example.money.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.money.data.Database
import com.example.money.data.models.Category
import com.example.money.data.models.Expense
import com.example.money.data.models.KeywordMapping
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId

class KeywordMappingViewModel : ViewModel() {
    private val realm = Database.db
    private val _mappings = MutableStateFlow<List<KeywordMapping>>(emptyList())
    val mappings: StateFlow<List<KeywordMapping>> = _mappings
    fun getAllCategories(): List<Category> {
        return realm.query<Category>().find()
    }


    init {
        fetchMappings()
    }

    private fun fetchMappings() {
        viewModelScope.launch {
            val results = realm.query<KeywordMapping>().find()
            _mappings.value = results
        }
    }

    private fun backfillExpenses(keyword: String, categoryName: String) {
        viewModelScope.launch {
            val category = realm.query<Category>("name == $0", categoryName).first().find()
            if (category == null) return@launch

            realm.write {
                val expensesToUpdate = query<com.example.money.data.models.Expense>()
                    .find()
                    .filter {
                        it.note.contains(
                            keyword,
                            ignoreCase = true
                        ) && it.category?.name == "Uncategorized"
                    }

                expensesToUpdate.forEach { it.category = findLatest(category) }
            }
        }
    }
    fun addMapping(mapping: KeywordMapping) {
        realm.writeBlocking {
            copyToRealm(mapping)
        }
        backfillExpenses(mapping.keyword, mapping.categoryName)
        fetchMappings()
    }

    fun updateKeyword(id: ObjectId, newKeyword: String) {
        realm.writeBlocking {
            val mapping = query<KeywordMapping>("_id == $0", id).first().find()
            mapping?.keyword = newKeyword
            mapping?.let {
                backfillExpenses(it.keyword, it.categoryName)
            }
        }
        fetchMappings()
    }

    fun updateCategory(id: ObjectId, newCategory: String) {
        realm.writeBlocking {
            val mapping = query<KeywordMapping>("_id == $0", id).first().find()
            mapping?.categoryName = newCategory
            mapping?.let {
                backfillExpenses(it.keyword, newCategory)
            }
        }
        fetchMappings()
    }


    fun deleteMapping(mapping: KeywordMapping) {
        realm.writeBlocking {
            val itemToDelete = query<KeywordMapping>("_id == $0", mapping._id).first().find()
            itemToDelete?.let { delete(it) }
        }
        fetchMappings() // Refresh list after deletion
    }

    fun reapplyAllKeywordMappings() {
        viewModelScope.launch {
            val allMappings = realm.query<KeywordMapping>().find()
            val allCategories = realm.query<Category>().find()
            val categoryMap = allCategories.associateBy { it.name }

            realm.write {
                val expenses = query<Expense>().find()
                    .filter { it.category?.name == "Uncategorized" }

                for (expense in expenses) {
                    for (mapping in allMappings) {
                        if (expense.note.contains(mapping.keyword, ignoreCase = true)) {
                            val matchedCategory = categoryMap[mapping.categoryName]
                            if (matchedCategory != null) {
                                expense.category = findLatest(matchedCategory)
                                break
                            }
                        }
                    }
                }
            }
        }
    }

}
