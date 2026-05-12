package com.example.hastakala

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hastakala.data.SaleDatabase
import com.example.hastakala.data.SaleEntity
import com.example.hastakala.data.StatItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class SaleViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = SaleDatabase.getDatabase(application).saleDao()

    // 🔹 Recent sales (last 5)
    val recentSales = dao.getRecentSales()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // 🔹 Total income - Overall
    val totalIncomeOverall = dao.getTotalIncome()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 🔹 Total income - This Week
    val totalIncomeWeek = dao.getTotalIncomeSince(getStartOfWeek())
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 🔹 Total income - This Month
    val totalIncomeMonth = dao.getTotalIncomeSince(getStartOfMonth())
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 🔹 Sales Distribution by Item
    val salesByItem = dao.getSalesCountByItem()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 🔹 Sales Distribution by Color
    val salesByColor = dao.getSalesCountByColor()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _refreshTrigger = MutableStateFlow(0)

    // 🔹 Smart Insights based on data
    val insights: StateFlow<String> = combine(salesByItem, salesByColor, totalIncomeOverall, _refreshTrigger) { items, colors, income, trigger ->
        if (items.isEmpty() || colors.isEmpty()) {
            "Start recording sales to see your artisan business insights here!"
        } else {
            val topItem = items.maxByOrNull { it.count }
            val topColor = colors.maxByOrNull { it.count }
            
            val tips = listOf(
                "High demand for ${topColor?.name} items. Consider stocking more!",
                "Your ${topItem?.name}s are a hit! They currently account for ${topItem?.count} sales.",
                "Artisan Tip: Products in ${topColor?.name} seem to catch customers' eyes faster.",
                "Great progress! Your total income is ₹${income.toInt()}. Keep creating!",
                "Inventory Alert: Your ${items.minByOrNull { it.count }?.name} collection could use some fresh designs.",
                "Marketing Tip: Share the story behind your craft to boost interest in ${topItem?.name}s!"
            )
            tips[trigger % tips.size]
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Analyzing your sales data...")

    fun refreshInsights() {
        _refreshTrigger.value += 1
    }

    private val _selectedProductForBreakdown = MutableStateFlow<String?>(null)
    val selectedProductForBreakdown: StateFlow<String?> = _selectedProductForBreakdown

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val colorBreakdownForProduct = _selectedProductForBreakdown.flatMapLatest { itemName ->
        if (itemName == null) {
            MutableStateFlow(emptyList<StatItem>())
        } else {
            dao.getColorBreakdownForItem(itemName)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProductForBreakdown(itemName: String?) {
        _selectedProductForBreakdown.value = itemName
    }

    fun insertSale(item: String, color: String, price: Double) {
        viewModelScope.launch {
            dao.insertSale(
                SaleEntity(
                    item = item,
                    color = color,
                    price = price,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    private fun getStartOfWeek(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getStartOfMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
