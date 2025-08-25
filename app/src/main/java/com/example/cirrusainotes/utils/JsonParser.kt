package com.example.cirrusainotes.utils

import com.example.cirrusainotes.model.Heading
import com.example.cirrusainotes.model.SubItem
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import java.io.EOFException

object JsonParser {

    /**
     * Checks if the given JSON string is valid.
     */
    fun isValidJson(jsonString: String): Boolean {
        return try {
            // For Gson 2.8.6+, use JsonParser.parseString
            JsonParser.parseString(jsonString)
            true
        } catch (e: JsonSyntaxException) {
            false
        } catch (e: EOFException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Parses JSON string to a list of Heading objects.
     * Throws an exception if JSON is invalid.
     */
    fun parseJsonToHeadings(jsonString: String): List<Heading> {
        if (!isValidJson(jsonString)) {
            throw IllegalArgumentException("Invalid JSON string")
        }

        val gson = Gson()
        val mapType = object : TypeToken<Map<String, Any>>() {}.type
        val parsedMap: Map<String, Any> = gson.fromJson(jsonString, mapType)

        val headings = mutableListOf<Heading>()

        for ((mainKey, value) in parsedMap) {
            val items = buildSubItems(value)
            headings.add(Heading(formatHeading(mainKey), items))
        }

        return headings
    }

    private fun buildSubItems(value: Any?): List<SubItem> {
        val items = mutableListOf<SubItem>()

        when (value) {
            is Map<*, *> -> {
                for ((k, v) in value) {
                    val key = formatHeading(k as String)
                    when (v) {
                        is Map<*, *> -> {
                            val childItems = buildSubItems(v)
                            items.add(SubItem(key = key, children = childItems))
                        }
                        is List<*> -> {
                            val childItems = mutableListOf<SubItem>()
                            for (element in v) {
                                if (element is Map<*, *>) {
                                    val groupChildren = buildSubItems(element)
                                    childItems.add(SubItem(key = "", children = groupChildren))
                                } else {
                                    childItems.addAll(buildSubItems(element ?: ""))
                                }
                            }
                            items.add(SubItem(key = key, children = childItems))
                        }
                        else -> {
                            items.add(SubItem(key = key, value = v.toString()))
                        }
                    }
                }
            }
            is List<*> -> {
                for (element in value) {
                    when (element) {
                        is Map<*, *> -> {
                            val groupChildren = buildSubItems(element)
                            items.add(SubItem(key = "", children = groupChildren))
                        }
                        else -> {
                            items.addAll(buildSubItems(element ?: ""))
                        }
                    }
                }
            }
            else -> {
                items.add(SubItem(key = "", value = value?.toString() ?: ""))
            }
        }

        return items
    }

    private fun formatHeading(raw: String): String {
        return raw.replace('_', ' ').split(" ").joinToString(" ") {
            it.replaceFirstChar { ch -> ch.uppercaseChar() }
        }
    }
}
