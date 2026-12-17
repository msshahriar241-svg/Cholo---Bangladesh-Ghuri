package com.example.cholo___bangladesh_ghuri.data.local

import android.content.Context
import androidx.room.Room

/*
 * Thread-safe singleton provider for [CholoDatabase].
 */
object CholoDatabaseProvider {
    @Volatile
    private var instance: CholoDatabase? = null

    fun getDatabase(context: Context): CholoDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                CholoDatabase::class.java,
                "cholo_app.db",
            ).build().also { instance = it }
        }
    }
}