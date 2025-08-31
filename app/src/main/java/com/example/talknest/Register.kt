package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Register : AppCompatActivity() {

    private lateinit var registerText: TextView
    private lateinit var moverText: TextView
    private lateinit var lowHeading: TextView
    private lateinit var emailText: EditText
    private lateinit var passwordText: EditText
    private lateinit var nameText: EditText
    private lateinit var userRoleSpinner: Spinner
    private lateinit var registerBtn: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var mAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val userList = ArrayList<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        // Initialize views
        registerText = findViewById(R.id.textView)
        emailText = findViewById(R.id.email)
        passwordText = findViewById(R.id.editTextTextPassword)
        userRoleSpinner = findViewById(R.id.spinner)
        nameText = findViewById(R.id.name)
        progressBar = findViewById(R.id.progressBar)
        registerBtn = findViewById(R.id.registerbutton)
        moverText = findViewById(R.id.mover)
        lowHeading = findViewById(R.id.textView3)

        mAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Setup spinner
        val roles = arrayOf("Mentor", "Intern")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        userRoleSpinner.adapter = adapter

        // Switch to Login screen
        moverText.setOnClickListener {
            startActivity(Intent(this, LoginScreen::class.java))
            finish()
        }

        // Register button logic
        registerBtn.setOnClickListener { registerUser() }
    }

    private fun registerUser() {
        val name = nameText.text.toString().trim()
        val email = emailText.text.toString().trim()
        val password = passwordText.text.toString().trim()
        val userRole = userRoleSpinner.selectedItem?.toString() ?: ""

        when {
            TextUtils.isEmpty(name) -> {
                nameText.error = "Name is required!"
                Toast.makeText(this, "Please enter Name", Toast.LENGTH_LONG).show()
                return
            }
            TextUtils.isEmpty(email) -> {
                emailText.error = "Email cannot be empty"
                Toast.makeText(this, "Please enter Email", Toast.LENGTH_LONG).show()
                return
            }
            TextUtils.isEmpty(password) -> {
                passwordText.error = "Password is required!"
                Toast.makeText(this, "Please enter Password", Toast.LENGTH_LONG).show()
                return
            }
            TextUtils.isEmpty(userRole) -> {
                Toast.makeText(this, "Please select a User Role", Toast.LENGTH_LONG).show()
                return
            }
        }

        progressBar.visibility = View.VISIBLE

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                val user = mAuth.currentUser
                if (user != null) {
                    val userDetails = hashMapOf(
                        "Name" to name,
                        "Id" to currentUserId(),
                        "Email" to email,
                        "Password" to password,
                        "Role" to userRole
                    )

                    firestore.collection("Users")
                        .document(user.uid)
                        .set(userDetails)
                        .addOnSuccessListener {
                            userList.add(User(currentUserId(), name, email, userRole))
                            Toast.makeText(this, "Account Created! Please login", Toast.LENGTH_LONG).show()
                            startActivity(Intent(this, LoginScreen::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Firestore error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
