package com.example.empowermentlibrary

import BookAdapter
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val books = listOf(
            Book("NEWTON'S LAWS OF MOTION", "PROF. RASHAD BADRAN", "2009", "BOOKS/All-Newton Laws-Physics 101.pdf", R.drawable.all_newton),
            Book("GRADE 12 PHYSICAL SCIENCES", "SIYAVUYA", "2012", "BOOKS/Gr12_PhysicalSciences_Learner_Eng.pdf", R.drawable.grade12_physical_science),
            Book("GRADE 12 HISTORY", "Sue Grové, C.G. Weldon, J. Manenzhe, B.A. Proctor, P.C.J. Vale, VIA AFRIKA", "2020", "BOOKS/Gr12-History-Study-Guide_LR.pdf", R.drawable.grade12_history),
            Book("The History Of South Africa", "Leonard Thompson", "2001", "BOOKS/leonard_monteath_thompson_a_history_of_south_afrbook4me.org_.pdf", R.drawable.leonard_m),
            Book("UNDERSTANDING SOUTH AFRICA'S DEMOCRATIC TRAJECTORY", "Mapungubwe Institute for Strategic Reflection", "2020", "BOOKS/OSFSA-complete-book.pdf", R.drawable.osfsa),
            Book("From Apartheid to Democracy", "APARTHEID MUSEUM", "1994", "BOOKS/From_Apartheid_To_Democracy.pdf", R.drawable.from_apartheid),
            Book("HOW TO START A BUSINESS", "UNIVERSITY OF GEORGIA", "2016", "BOOKS/How-to-Start-a-Business-Booklet.pdf", R.drawable.how_start_a_business),
            Book("BE YOUR OWN BOSS", "SMITH", "2023", "BOOKS/compressed_start_up_2.pdf", R.drawable.compressed_start_up),
            Book("SKY RIDER - FOR KIDS", "SMITH", "2024", "BOOKS/8-SkyRide-by-Starfall.pdf", R.drawable.sky_rider),
            Book("THERE'S A SPIDER IN MY HAIR", "A.BOGIE", "2025", "BOOKS/CIS-Book-LowResAW-JUN19-2.pdf", R.drawable.cis_book_spider),
            Book("SPIDER", "SPIDER", "2025", "BOOKS/CIS-Book-LowResAW-JUN19-2.pdf", R.drawable.cis_book_spider),
            Book("SKY RIDER", "SKY", "2025", "BOOKS/8-SkyRide-by-Starfall.pdf", R.drawable.sky_rider)
        )

        val recyclerView = findViewById<RecyclerView>(R.id.bookRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = BookAdapter(books)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

// Show user's email in top nav
        val userEmailTextView = findViewById<TextView>(R.id.userEmailTextView)
        userEmailTextView.text = user?.email ?: "Not signed in"

// Logout logic
        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            auth.signOut()
            // Go back to LoginActivity (replace with your actual login screen)
            val intent = Intent(this, SignInActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}