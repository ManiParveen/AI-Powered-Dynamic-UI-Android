package com.example.dynamictravel.core.util

import android.util.Log

object Logger {

    private const val DEFAULT_TAG = "DynamicTravel"

    fun d(
        message: String,
        tag: String = DEFAULT_TAG
    ) {
        Log.d(tag, message)
    }

    fun e(
        message: String,
        throwable: Throwable? = null,
        tag: String = DEFAULT_TAG
    ) {
        Log.e(tag, message, throwable)
    }
}