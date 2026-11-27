package com.example.study_nest.data

import android.content.Context
import android.content.SharedPreferences
import com.example.study_nest.model.Course
import com.example.study_nest.model.Reminder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object StorageManager {
    private const val PREF_NAME = "studynest_prefs"
    private const val KEY_COURSES = "key_courses_v2"
    private const val KEY_REMINDERS = "key_reminders_v2"
    private val gson = Gson()

    private fun isPreview(context: Context): Boolean {
        return try {
            context.javaClass.name.contains("Layoutlib") || context.packageName == "android"
        } catch (_: Throwable) {
            false
        }
    }

    fun loadCourses(context: Context): List<Course> {
        if (isPreview(context)) return SampleData.getInitialCourses()
        return try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_COURSES, null)
            if (!json.isNullOrBlank()) {
                val type = object : TypeToken<List<Course>>() {}.type
                val loaded: List<Course>? = gson.fromJson(json, type)
                loaded ?: SampleData.getInitialCourses()
            } else {
                SampleData.getInitialCourses()
            }
        } catch (_: Throwable) {
            SampleData.getInitialCourses()
        }
    }

    fun saveCourses(context: Context, courses: List<Course>) {
        if (isPreview(context)) return
        try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = gson.toJson(courses)
            val editor: SharedPreferences.Editor? = prefs.edit()
            if (editor != null) {
                val chained: SharedPreferences.Editor? = editor.putString(KEY_COURSES, json)
                if (chained != null) {
                    chained.apply()
                }
            }
        } catch (_: Throwable) {
            // LayoutLib Preview safety check
        }
    }

    fun loadReminders(context: Context): List<Reminder> {
        if (isPreview(context)) return SampleData.getInitialReminders()
        return try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_REMINDERS, null)
            if (!json.isNullOrBlank()) {
                val type = object : TypeToken<List<Reminder>>() {}.type
                val loaded: List<Reminder>? = gson.fromJson(json, type)
                loaded ?: SampleData.getInitialReminders()
            } else {
                SampleData.getInitialReminders()
            }
        } catch (_: Throwable) {
            SampleData.getInitialReminders()
        }
    }

    fun saveReminders(context: Context, reminders: List<Reminder>) {
        if (isPreview(context)) return
        try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = gson.toJson(reminders)
            val editor: SharedPreferences.Editor? = prefs.edit()
            if (editor != null) {
                val chained: SharedPreferences.Editor? = editor.putString(KEY_REMINDERS, json)
                if (chained != null) {
                    chained.apply()
                }
            }
        } catch (_: Throwable) {
            // LayoutLib Preview safety check
        }
    }
}
