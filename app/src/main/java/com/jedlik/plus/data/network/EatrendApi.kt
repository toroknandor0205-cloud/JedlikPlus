package com.jedlik.plus.data.network

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class MenuDay(
    val date: String,
    val mealType: String,
    val items: List<String>
)

object EatrendApi {
    private const val INSTITUTE_ID = 416
    private const val BASE = "https://eatrend.hu/api/menu/$INSTITUTE_ID"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .build()

    fun fetchCurrentWeekMenu(): List<MenuDay> {
        val req = Request.Builder().url(BASE).get().header("Accept", "application/json").build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Étrend hiba: HTTP ${resp.code}")
            val root = JSONObject(resp.body?.string().orEmpty())
            val data = root.optJSONObject("data") ?: return emptyList()
            val dates = data.optJSONArray("dates") ?: return emptyList()
            val menu = data.optJSONObject("menu") ?: return emptyList()
            val result = mutableListOf<MenuDay>()

            val mealKeys = menu.keys().asSequence().toList()
            for (di in 0 until dates.length()) {
                val date = dates.getString(di)
                for (meal in mealKeys) {
                    val mealObj = menu.optJSONObject(meal) ?: continue
                    val groupKeys = mealObj.keys().asSequence().toList()
                    val preferred = groupKeys.firstOrNull {
                        it.contains("Középiskolás", ignoreCase = true) ||
                            it.contains("15-18", ignoreCase = true)
                    } ?: groupKeys.firstOrNull() ?: continue
                    val dayFoods = mealObj.optJSONObject(preferred)?.optJSONObject(date) ?: continue
                    val names = mutableListOf<String>()
                    val it = dayFoods.keys()
                    while (it.hasNext()) {
                        val key = it.next()
                        val item = dayFoods.optJSONObject(key) ?: continue
                        val name = item.optString("name").trim()
                        if (name.isNotEmpty()) names += name
                    }
                    if (names.isNotEmpty()) {
                        result += MenuDay(date = date, mealType = meal, items = names)
                    }
                }
            }
            return result
        }
    }
}
