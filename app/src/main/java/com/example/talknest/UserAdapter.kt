package com.example.talknest

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.UserAdapter.UserViewHolder
import com.example.talknest.utils.AndroidUtil.passUserModelAsIntent
import com.example.talknest.utils.AndroidUtil.setProfilePic
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.example.talknest.utils.FirebaseUtil.getOtherProfilePicStorageRef
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.android.gms.tasks.Task

class UserAdapter(options: FirestoreRecyclerOptions<User?>, var context: Context) :
    FirestoreRecyclerAdapter<User, UserViewHolder>(options) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val UserView =
            LayoutInflater.from(context).inflate(R.layout.user_search_item, parent, false)
        return UserViewHolder(UserView)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int, usermodel: User) {
        holder.userName.text = usermodel.name

        if (usermodel.id == currentUserId()) {
            holder.userName.text = usermodel.name + " (Me)"
        }


        getOtherProfilePicStorageRef(usermodel.id!!).downloadUrl
            .addOnCompleteListener { t: Task<Uri?> ->
                if (t.isSuccessful) {
                    val uri = t.result
                    setProfilePic(context, uri, holder.userImage)
                }
            }

        holder.itemView.setOnClickListener { v: View? ->
            println(
                "DEBUG USER -> Name: " + usermodel.name +
                        ", Email: " + usermodel.email +
                        ", Id: " + usermodel.id
            )
            val intent = Intent(context, ChatActivity::class.java)
            passUserModelAsIntent(intent, usermodel)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var userName: TextView =
            itemView.findViewById(R.id.username_text)
        var lastText: TextView =
            itemView.findViewById(R.id.lst_msg)
        var lstmsgtime: TextView? = null
        var startChat: Button? = null
        var userImage: ImageView =
            itemView.findViewById(R.id.profile_picture_image_view)


        init {
            // startChat = itemView.findViewById(R.id.chatbutton);
        }
    }
}
