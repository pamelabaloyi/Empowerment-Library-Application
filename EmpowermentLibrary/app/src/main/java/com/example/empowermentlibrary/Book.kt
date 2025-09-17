package com.example.empowermentlibrary

data class Book(
    val title: String,
    val author: String,
    val year: String,
    val pdfUrl: String,
    val imageResId: Int // e.g., R.drawable.cover_image
)
