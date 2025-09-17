package com.example.empowermentlibrary

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.FileOutputStream

class BookDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_details)
        val cover = intent.getIntExtra("cover", R.drawable.grunge_paint_background)
        val title = intent.getStringExtra("title") ?: ""
        val author = intent.getStringExtra("author") ?: ""
        val year = intent.getStringExtra("year") ?: ""
        val pdfAssetPath = intent.getStringExtra("pdf") ?: ""

        findViewById<ImageView>(R.id.bookCoverImageView).setImageResource(cover)
        findViewById<TextView>(R.id.bookDetailTitle).text = title
        findViewById<TextView>(R.id.bookDetailAuthor).text = "by $author"
        findViewById<TextView>(R.id.bookGenreTextView).text = "Published: $year"
        findViewById<TextView>(R.id.bookDetailAvailability).text = "Available"
        findViewById<TextView>(R.id.bookDetailDescription).text =
            "This is a placeholder description for the book \"$title\"."

        findViewById<Button>(R.id.reserveButton).apply {
            text = "View PDF"
            setOnClickListener {
//                val intent = Intent(Intent.ACTION_VIEW)
//                intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf")
//                intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
//                startActivity(intent)


            }
        }

        findViewById<Button>(R.id.reserveButton).apply {
            text = "View PDF"
            setOnClickListener {
                try {
                    val fileName = pdfAssetPath.substringAfterLast("/")
                    val outFile = File(cacheDir, fileName)

                    if (!outFile.exists()) {
                        assets.open(pdfAssetPath).use { input ->
                            FileOutputStream(outFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                    }

                    val uri = FileProvider.getUriForFile(
                        this@BookDetailsActivity,
                        "${packageName}.fileprovider",
                        outFile
                    )

                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }

                    startActivity(viewIntent)
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Optional: Show a toast or error message
                }
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}