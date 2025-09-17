package com.example.empowermentlibrary

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var profileImage: ImageView
    private lateinit var userNameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var changeEmailButton: Button
    private lateinit var changePasswordButton: Button
    private lateinit var deleteAccountButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        initializeViews()
        setupFirebase()
        setupClickListeners()
        highlightButton()
        setupWindowInsets()
    }

    private fun initializeViews() {
        profileImage = findViewById(R.id.profileImage)
        userNameTextView = findViewById(R.id.userNameTextView)
        emailTextView = findViewById(R.id.emailTextView)
        changeEmailButton = findViewById(R.id.changeEmailButton)
        changePasswordButton = findViewById(R.id.changePasswordButton)
        deleteAccountButton = findViewById(R.id.deleteAccountButton)
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        displayUserInfo()
    }

    private fun displayUserInfo() {
        val user = auth.currentUser
        user?.let {
            // Display user name (use email username if displayName is null)
            val displayName = it.displayName ?: it.email?.substringBefore("@") ?: "User"
            userNameTextView.text = displayName
            emailTextView.text = it.email

            // Set a default profile image (you can replace with actual user photo later)
            profileImage.setImageResource(R.drawable.ic_account_circle) // Make sure this drawable exists
        }
    }

    private fun setupClickListeners() {
        changeEmailButton.setOnClickListener {
            showChangeEmailDialog()
        }

        changePasswordButton.setOnClickListener {
            showChangePasswordDialog()
        }

        deleteAccountButton.setOnClickListener {
            showDeleteAccountConfirmation()
        }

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
            // Already on profile page, maybe show a toast or do nothing
            Toast.makeText(this, "You're already on the profile page", Toast.LENGTH_SHORT).show()
        }

        // Profile image click to change profile picture (optional)
        profileImage.setOnClickListener {
            Toast.makeText(this, "Profile picture change coming soon!", Toast.LENGTH_SHORT).show()
            // TODO: Implement profile picture change functionality
        }
    }

    private fun showChangeEmailDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_email, null)
        val currentPasswordEdit = dialogView.findViewById<EditText>(R.id.currentPasswordEdit)
        val newEmailEdit = dialogView.findViewById<EditText>(R.id.newEmailEdit)

        AlertDialog.Builder(this)
            .setTitle("Change Email Address")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val currentPassword = currentPasswordEdit.text.toString().trim()
                val newEmail = newEmailEdit.text.toString().trim()

                if (validateEmailChange(currentPassword, newEmail)) {
                    updateUserEmail(currentPassword, newEmail)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val currentPasswordEdit = dialogView.findViewById<EditText>(R.id.currentPasswordEdit)
        val newPasswordEdit = dialogView.findViewById<EditText>(R.id.newPasswordEdit)
        val confirmPasswordEdit = dialogView.findViewById<EditText>(R.id.confirmPasswordEdit)

        AlertDialog.Builder(this)
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val currentPassword = currentPasswordEdit.text.toString().trim()
                val newPassword = newPasswordEdit.text.toString().trim()
                val confirmPassword = confirmPasswordEdit.text.toString().trim()

                if (validatePasswordChange(currentPassword, newPassword, confirmPassword)) {
                    updateUserPassword(currentPassword, newPassword)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun validateEmailChange(currentPassword: String, newEmail: String): Boolean {
        if (currentPassword.isEmpty()) {
            Toast.makeText(this, "Please enter your current password", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newEmail.isEmpty()) {
            Toast.makeText(this, "Please enter a new email address", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newEmail == auth.currentUser?.email) {
            Toast.makeText(this, "New email must be different from current email", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun validatePasswordChange(currentPassword: String, newPassword: String, confirmPassword: String): Boolean {
        if (currentPassword.isEmpty()) {
            Toast.makeText(this, "Please enter your current password", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun updateUserEmail(currentPassword: String, newEmail: String) {
        val user = auth.currentUser
        if (user?.email == null) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Re-authenticate user before changing email
        val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                // Update email after successful re-authentication
                user.verifyBeforeUpdateEmail(newEmail)
                    .addOnSuccessListener {
                        Toast.makeText(this,
                            "Verification email sent to $newEmail. Please verify to complete the change.",
                            Toast.LENGTH_LONG).show()
                    }
                    .addOnFailureListener { exception ->
                        Toast.makeText(this,
                            "Failed to send verification email: ${exception.message}",
                            Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this,
                    "Authentication failed: ${exception.message}",
                    Toast.LENGTH_LONG).show()
            }
    }

    private fun updateUserPassword(currentPassword: String, newPassword: String) {
        val user = auth.currentUser
        if (user?.email == null) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Re-authenticate user before changing password
        val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                // Update password after successful re-authentication
                user.updatePassword(newPassword)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { exception ->
                        Toast.makeText(this,
                            "Failed to update password: ${exception.message}",
                            Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this,
                    "Authentication failed: ${exception.message}",
                    Toast.LENGTH_LONG).show()
            }
    }

    private fun showDeleteAccountConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to permanently delete your account? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                showDeleteAccountPasswordDialog()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteAccountPasswordDialog() {
        val editText = EditText(this).apply {
            hint = "Enter your password to confirm"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Account Deletion")
            .setMessage("Enter your password to permanently delete your account:")
            .setView(editText)
            .setPositiveButton("Delete Account") { _, _ ->
                val password = editText.text.toString()
                if (password.isNotEmpty()) {
                    deleteUserAccount(password)
                } else {
                    Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteUserAccount(password: String) {
        val user = auth.currentUser
        if (user?.email == null) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Re-authenticate before deleting account
        val credential = EmailAuthProvider.getCredential(user.email!!, password)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show()
                        navigateToSignIn()
                    }
                    .addOnFailureListener { exception ->
                        Toast.makeText(this,
                            "Failed to delete account: ${exception.message}",
                            Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this,
                    "Authentication failed: ${exception.message}",
                    Toast.LENGTH_LONG).show()
            }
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

    private fun highlightButton() {
        val profileBtn = findViewById<ImageButton>(R.id.profileBtn)
        profileBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.highlight_color))
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}