package com.example.alarm23520252

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object AlarmStorage {
    private const val PREFS = "alarms_prefs"
    private const val KEY = "alarms_json"

    fun load(context: Context): List<Alarm> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return runCatching { Json.decodeFromString<List<Alarm>>(raw) }.getOrElse { emptyList() }
    }

    fun save(context: Context, alarms: List<Alarm>) {
        val json = Json.encodeToString(alarms)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, json)
            .apply()
    }

    fun upsert(context: Context, alarm: Alarm) {
        val current = load(context).toMutableList()
        val idx = current.indexOfFirst { it.id == alarm.id }
        if (idx >= 0) current[idx] = alarm else current.add(alarm)
        save(context, current)
    }

    fun remove(context: Context, id: Long) {
        val current = load(context).filterNot { it.id == id }
        save(context, current)
    }
}
