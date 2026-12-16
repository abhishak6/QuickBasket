package com.example.quickbasket.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "basket")
data class BasketItem(@PrimaryKey val productId: String, val quantity: Int)

@Entity(tableName = "orders")
data class SavedOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placedAt: Long,
    val itemSummary: String,
    val total: Int,
    val status: String = "Preparing your order"
)

@Dao
interface BasketDao {
    @Query("SELECT * FROM basket ORDER BY productId") fun observeBasket(): Flow<List<BasketItem>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(item: BasketItem)
    @Query("DELETE FROM basket WHERE productId = :id") suspend fun remove(id: String)
    @Query("DELETE FROM basket") suspend fun clear()
    @Query("SELECT * FROM orders ORDER BY placedAt DESC") fun observeOrders(): Flow<List<SavedOrder>>
    @Insert suspend fun saveOrder(order: SavedOrder)
}

@Database(entities = [BasketItem::class, SavedOrder::class], version = 1, exportSchema = false)
abstract class BasketDatabase : RoomDatabase() {
    abstract fun basketDao(): BasketDao

    companion object {
        @Volatile private var instance: BasketDatabase? = null
        fun get(context: Context): BasketDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, BasketDatabase::class.java, "quickbasket.db")
                .fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
