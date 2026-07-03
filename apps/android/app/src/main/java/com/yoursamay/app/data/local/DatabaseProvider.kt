package com.yoursamay.app.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    fun create(context: Context): YourSamayDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            YourSamayDatabase::class.java,
            "your_samay.db"
        ).build()
}
