package com.example.dynamictravel.core.util

import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonParser @Inject constructor() {

    private val gson = Gson()

    fun <T> fromJson(
        json: String,
        clazz: Class<T>
    ): T {
        return gson.fromJson(json, clazz)
    }

    fun toJson(
        data: Any
    ): String {
        return gson.toJson(data)
    }
}