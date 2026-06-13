package com.example.a208142_linbohan_project1

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// ============================================================
// 公共 REST API：免费词典 API (dictionaryapi.dev)
// 示例请求：GET https://api.dictionaryapi.dev/api/v2/entries/en/hello
// 返回的是一个 JSON 数组，下面只映射我们要展示的字段
// ============================================================

data class DictEntry(
    val word: String? = null,
    val phonetic: String? = null,
    val meanings: List<Meaning>? = null
)

data class Meaning(
    val partOfSpeech: String? = null,        // 词性：noun / verb ...
    val definitions: List<Definition>? = null
)

data class Definition(
    val definition: String? = null,          // 释义
    val example: String? = null              // 例句
)

// ---- Retrofit 接口：一个 GET 请求，suspend 便于在协程里调用 ----
interface DictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun define(@Path("word") word: String): List<DictEntry>
}

// ---- Retrofit 实例（baseUrl + Gson 解析）----
object RetrofitClient {
    val api: DictionaryApi = Retrofit.Builder()
        .baseUrl("https://api.dictionaryapi.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DictionaryApi::class.java)
}
