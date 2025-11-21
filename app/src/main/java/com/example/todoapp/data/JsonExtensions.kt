package com.example.todoapp.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken

fun <T> T.toJson(): String {
    return Gson().toJson(this)
}

inline fun <reified T> String.fromJson(key: String): T? {
    val jsonObject = JsonParser.parseString(this).asJsonObject
    val jsonElement = jsonObject.get(key)
    return Gson().fromJson(jsonElement, object: TypeToken<T>() {}.type)
}
