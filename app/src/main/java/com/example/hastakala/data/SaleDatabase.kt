package com.example.hastakala.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SaleEntity::class], version = 1)
abstract class SaleDatabase : RoomDatabase() {

    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: SaleDatabase? = null

        fun getDatabase(context: Context): SaleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SaleDatabase::class.java,
                    "hasta_kala_db"
                )
                    .fallbackToDestructiveMigration() // ✅ add this
                    .build()


                INSTANCE = instance
                instance
            }
        }
    }
}