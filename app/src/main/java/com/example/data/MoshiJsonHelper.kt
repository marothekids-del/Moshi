package com.example.data

import com.example.model.Composition
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object MoshiJsonHelper {
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val compositionAdapter by lazy {
        moshi.adapter(Composition::class.java)
    }

    fun toJson(composition: Composition): String {
        return try {
            compositionAdapter.toJson(composition)
        } catch (e: Exception) {
            ""
        }
    }

    fun fromJson(json: String): Composition? {
        if (json.isBlank()) return null
        return try {
            compositionAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }
}
