package com.example.talknest

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.RecenetChatRecyclerAdapter.ChatRoomModelViewHolder
import com.example.talknest.utils.AndroidUtil.passUserModelAsIntent
import com.example.talknest.utils.AndroidUtil.setProfilePic
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.example.talknest.utils.FirebaseUtil.getOtherProfilePicStorageRef
import com.example.talknest.utils.FirebaseUtil.getOtherUserFromChatroom
import com.example.talknest.utils.FirebaseUtil.timestampToString
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot

class RecenetChatRecyclerAdapter(
    options: FirestoreRecyclerOptions<ChatRoomModel?>,
    var context: Context
) :
    FirestoreRecyclerAdapter<ChatRoomModel, ChatRoomModelViewHolder>(options) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatRoomModelViewHolder {
        val ChatRoomModelView =
            LayoutInflater.from(context).inflate(R.layout.recent_char_recycler_row, parent, false)
        return ChatRoomModelViewHolder(ChatRoomModelView)
    }

    override fun onBindViewHolder(
        holder: ChatRoomModelViewHolder,
        position: Int,
        model: ChatRoomModel
    ) {
        getOtherUserFromChatroom(model.userIds!!)
            .get().addOnCompleteListener { task: Task<DocumentSnapshot> ->
                if (task.isSuccessful) {
                    var LastMessageSentByMe = false

                    if (model.lastMessageSenedrId == currentUserId()) {
                        LastMessageSentByMe = true
                    }

                    val otheruserModel = task.result.toObject(
                        User::class.java
                    )

                    getOtherProfilePicStorageRef(otheruserModel!!.id).downloadUrl
                        .addOnCompleteListener { t: Task<Uri?> ->
                            if (t.isSuccessful) {
                                val uri = t.result
                                setProfilePic(context, uri, holder.profilepic)
                            }
                        }


                    holder.username.text = otheruserModel.name

                    if (LastMessageSentByMe) {
                        holder.lastmsg.text = "You :" + model.lastmsg
                        holder.lastmggtime.text =
                            timestampToString(model.lastMessageTimestamp!!)
                    } else {
                        holder.lastmsg.text = model.lastmsg
                        holder.lastmggtime.text =
                            timestampToString(model.lastMessageTimestamp!!)
                    }
                    holder.itemView.setOnClickListener { v: View? ->
                        val intent = Intent(
                            context,
                            ChatActivity::class.java
                        )
                        passUserModelAsIntent(intent, otheruserModel)
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            }
    }

    inner class ChatRoomModelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var username: TextView =
            itemView.findViewById(R.id.useranme_text)
        var lastmsg: TextView =
            itemView.findViewById(R.id.lastmsg_text)
        var lastmggtime: TextView =
            itemView.findViewById(R.id.lastmsg_time)

        var profilepic: ImageView =
            itemView.findViewById(R.id.profile_picture_image_view)


        init {
            // startChat = itemView.findViewById(R.id.chatbutton);
        }
    }
}
