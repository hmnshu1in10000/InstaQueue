package com.example

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class QueueManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("InstaQueuePrefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, ReelItem::class.java)
    private val adapter = moshi.adapter<List<ReelItem>>(listType)

    fun saveQueue(queue: List<ReelItem>) {
        prefs.edit().putString("QUEUE", adapter.toJson(queue)).apply()
    }

    fun getQueue(): List<ReelItem> {
        val json = prefs.getString("QUEUE", null) ?: return emptyList()
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCurrentIndex(index: Int) {
        prefs.edit().putInt("CURRENT_INDEX", index).apply()
    }

    fun getCurrentIndex(): Int {
        return prefs.getInt("CURRENT_INDEX", 0)
    }
    
    fun markAsWatched(index: Int) {
        val queue = getQueue().toMutableList()
        if (index in queue.indices) {
            queue[index] = queue[index].copy(isWatched = true)
            saveQueue(queue)
        }
    }
}
