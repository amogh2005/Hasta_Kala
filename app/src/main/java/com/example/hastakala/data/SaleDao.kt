package com.example.hastakala.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {

    @Insert
    suspend fun insertSale(sale: SaleEntity)

    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales ORDER BY date DESC LIMIT 5")
    fun getRecentSales(): Flow<List<SaleEntity>>

    @Query("SELECT SUM(price) FROM sales")
    fun getTotalIncome(): Flow<Double?>

    @Query("SELECT SUM(price) FROM sales WHERE date >= :since")
    fun getTotalIncomeSince(since: Long): Flow<Double?>

    @Query("SELECT item as name, COUNT(*) as count FROM sales GROUP BY item")
    fun getSalesCountByItem(): Flow<List<StatItem>>

    @Query("SELECT color as name, COUNT(*) as count FROM sales GROUP BY color")
    fun getSalesCountByColor(): Flow<List<StatItem>>

    @Query("SELECT color as name, COUNT(*) as count FROM sales WHERE item = :itemName GROUP BY color")
    fun getColorBreakdownForItem(itemName: String): Flow<List<StatItem>>
}

data class StatItem(
    val name: String,
    val count: Int
)
