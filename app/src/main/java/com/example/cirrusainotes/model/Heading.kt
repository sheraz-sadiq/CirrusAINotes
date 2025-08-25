package com.example.cirrusainotes.model

data class Heading(
    val title: String,
    val items: List<SubItem>
)


data class SubItem(
    val key: String,
    val value: String = "",
    val children: List<SubItem> = emptyList(),
    val level: Int = 0
)

