package com.example.empowermentlibrary

import BookAdapter
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import android.text.TextWatcher
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    val auth = FirebaseAuth.getInstance()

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


        val user = auth.currentUser


// Logout logic
        findViewById<ImageButton>(R.id.logoutBtn).setOnClickListener {
            showLogoutConfirmation()
        }

        val profileButton = findViewById<ImageButton>(R.id.profileBtn)
        profileButton.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }


        val searchEditText = findViewById<EditText>(R.id.searchEditText)
        val searchButton = findViewById<ImageButton>(R.id.searchButton)

        val adapter = BookAdapter(books)
        recyclerView.adapter = adapter


//        searchButton.setOnClickListener {
//            val query = searchEditText.text.toString().trim()
//            if (query.isNotEmpty()) {
//                val filtered = books.filter {
//                    it.title.contains(query, ignoreCase = true)
//                }
//                adapter.updateList(filtered)
//            } else {
//                adapter.resetList()
//            }
//        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    val filtered = books.filter {
                        it.title.contains(query, ignoreCase = true)
                    }
                    adapter.updateList(filtered)
                } else {
                    adapter.resetList()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                // Optional: you could add debounce here if needed
            }
        })

        HighLightButton();


        findViewById<ImageButton>(R.id.logoutBtn).setOnClickListener {
            showLogoutConfirmation()
        }

        findViewById<ImageButton>(R.id.calendarBtn).setOnClickListener {
            navigateToCalender()
        }

        findViewById<ImageButton>(R.id.libraryBtn).setOnClickListener {
            navigateToLibrary()
        }

        findViewById<ImageButton>(R.id.profileBtn).setOnClickListener {
            navigateToProfile()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


    private fun HighLightButton(){
        val libraryButton = findViewById<ImageButton>(R.id.libraryBtn)
        libraryButton.setBackgroundColor(ContextCompat.getColor(this, R.color.highlight_color))
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                auth.signOut()
                navigateToSignIn()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToProfile(){
        val intent = Intent(this, ProfileActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }


    private fun navigateToSignIn() {
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun navigateToCalender(){
        val intent = Intent(this, CalenderActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun navigateToLibrary(){
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}