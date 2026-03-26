package com.money.app.sms

import android.content.Context
import android.util.Log
import com.money.app.model.Category
import org.json.JSONArray
import org.json.JSONObject

object SmsRuleLoader {
    private const val TAG = "SmsRuleLoader"
    private const val FILE_NAME = "sms_rules.json"

    fun load(context: Context): List<SmsRuleProfile> {
        return runCatching {
            val raw = context.assets.open(FILE_NAME).bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val profiles = root.optJSONArray("profiles") ?: JSONArray()
            buildList {
                for (i in 0 until profiles.length()) {
                    val profileObj = profiles.optJSONObject(i) ?: continue
                    add(parseProfile(profileObj))
                }
            }
        }.onFailure {
            Log.e(TAG, "Failed to load SMS rules: ${it.message}")
        }.getOrDefault(emptyList())
    }

    private fun parseProfile(obj: JSONObject): SmsRuleProfile {
        val categoryKeywords = mutableMapOf<Category, List<String>>()
        val categoryObj = obj.optJSONObject("categoryKeywords") ?: JSONObject()
        val keys = categoryObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val category = runCatching { Category.valueOf(key) }.getOrNull() ?: continue
            categoryKeywords[category] = jsonArrayToList(categoryObj.optJSONArray(key))
        }

        return SmsRuleProfile(
            name = obj.optString("name", "unknown"),
            senderKeywords = jsonArrayToList(obj.optJSONArray("senderKeywords")),
            incomeKeywords = jsonArrayToList(obj.optJSONArray("incomeKeywords")),
            expenseKeywords = jsonArrayToList(obj.optJSONArray("expenseKeywords")),
            categoryKeywords = categoryKeywords
        )
    }

    private fun jsonArrayToList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val value = array.optString(i).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
