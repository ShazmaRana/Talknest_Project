package com.example.talknest.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.talknest.User

object AndroidUtil {
    @JvmStatic
    fun showToast(context: Context?, message: String?) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    @JvmStatic
    fun passUserModelAsIntent(intent: Intent, model: User) {
        intent.putExtra("Name", model.name)
        intent.putExtra("Email", model.email)
        intent.putExtra("Id", model.id)
        intent.putExtra("fcmToken", model.fcmToken)

        // intent.putExtra("Image" , )
    }

    @JvmStatic
    fun getUserModelFromIntent(intent: Intent): User {
        val user = User()
        user.name = intent.getStringExtra("Name")
        user.email = intent.getStringExtra("Email")
        user.id = intent.getStringExtra("Id")
        user.fcmToken = intent.getStringExtra("fcmToken")
        //  user.setImage();
        return user
    }

    @JvmStatic
    fun setProfilePic(context: Context, imageUri: Uri?, imageView: ImageView) {
        Glide.with(context).load(imageUri).apply(RequestOptions.circleCropTransform())
            .into(imageView)
    }
}
