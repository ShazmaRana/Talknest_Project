package com.example.talknest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.talknest.utils.AndroidUtil.setProfilePic
import com.example.talknest.utils.AndroidUtil.showToast
import com.example.talknest.utils.FirebaseUtil.currentProfilePicStorageRef
import com.example.talknest.utils.FirebaseUtil.currentUserDetails
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.UploadTask

class ProfileActivity : AppCompatActivity() {

    private var currentUserModel: User? = null
    private var selectedImageUri: Uri? = null

    private lateinit var profileImage: ImageView
    private lateinit var logout: TextView
    private lateinit var name: EditText
    private lateinit var email: EditText
    private lateinit var updateProfileBtn: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var mAuth: FirebaseAuth

    private lateinit var imagePickLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        profileImage = findViewById(R.id.profile_imageView)
        name = findViewById(R.id.username)
        email = findViewById(R.id.email)
        updateProfileBtn = findViewById(R.id.profle_update_btn)
        progressBar = findViewById(R.id.profile_progress_bar)
        logout = findViewById(R.id.logout_btn)
        mAuth = FirebaseAuth.getInstance()

        imagePickLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result: ActivityResult ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                if (data != null && data.data != null) {
                    selectedImageUri = data.data
                    setProfilePic(this@ProfileActivity, selectedImageUri, profileImage)
                }
            }
        }

        updateProfileBtn.setOnClickListener { updateBtnClick() }
        userData

        logout.setOnClickListener {
            FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    mAuth.signOut()
                    val intent = Intent(this@ProfileActivity, SplashActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }
        }

        profileImage.setOnClickListener {
            ImagePicker.with(this@ProfileActivity)
                .cropSquare()
                .compress(512)
                .maxResultSize(512, 512)
                .createIntent { intent: Intent ->
                    imagePickLauncher.launch(intent)
                    null
                }
        }
    }

    private fun updateBtnClick() {
        val newUsername = name.text.toString()
        val emailText = email.text.toString()
        if (newUsername.isEmpty() || newUsername.length < 3) {
            name.error = "Username should be at least three characters"
            return
        }
        currentUserModel!!.name = newUsername
        currentUserModel!!.email = emailText
        setInProgress(true)

        if (selectedImageUri != null) {
            currentProfilePicStorageRef.putFile(selectedImageUri!!)
                .addOnCompleteListener { updateToFirestore() }
        } else {
            updateToFirestore()
        }
    }

    private fun updateToFirestore() {
        currentUserDetails().set(currentUserModel!!)
            .addOnCompleteListener { task: Task<Void?> ->
                setInProgress(false)
                if (task.isSuccessful) {
                    showToast(this@ProfileActivity, "Updated Successfully")
                } else {
                    showToast(this@ProfileActivity, "Update Failed")
                }
            }
    }

    private val userData: Unit
        get() {
            setInProgress(true)
            currentProfilePicStorageRef.downloadUrl
                .addOnCompleteListener { task: Task<Uri?> ->
                    if (task.isSuccessful) {
                        val uri = task.result
                        setProfilePic(this@ProfileActivity, uri, profileImage)
                    }
                }

            currentUserDetails().get().addOnCompleteListener { task: Task<DocumentSnapshot> ->
                setInProgress(false)
                currentUserModel = task.result.toObject(User::class.java)
                name.setText(currentUserModel!!.name)
                email.setText(currentUserModel!!.email)
            }
        }

    private fun setInProgress(inProgress: Boolean) {
        if (inProgress) {
            progressBar.visibility = View.VISIBLE
            updateProfileBtn.visibility = View.GONE
        } else {
            progressBar.visibility = View.GONE
            updateProfileBtn.visibility = View.VISIBLE
        }
    }
}
