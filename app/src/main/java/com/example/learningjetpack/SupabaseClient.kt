package com.example.learningjetpack

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.serialization.json.Json
import io.github.jan.supabase.serializer.KotlinXSerializer
object SupabaseClient{
    const val SUPABASE_URL =
        "https://attstnwzgfwsxcuvdjch.supabase.co"

    const val SUPABASE_KEY =
        "sb_publishable_cIU6faaYNfTt9SXQhOwYsw_-GmsJ1Pf"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        defaultSerializer = KotlinXSerializer(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults=true
                isLenient = true
                coerceInputValues = true
            }
        )
        install(Postgrest)
        install(Auth)
    }
}