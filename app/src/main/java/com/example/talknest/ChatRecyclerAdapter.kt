package com.example.talknest

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions

class ChatRecyclerAdapter(
    options: FirestoreRecyclerOptions<ChatMessageModel?>,
    var context: Context
) :
    FirestoreRecyclerAdapter<ChatMessageModel, ChatRecyclerAdapter.ChatModelViewHolder>(options) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatModelViewHolder {
        val ChatMessageModelView =
            LayoutInflater.from(context).inflate(R.layout.chat_message_recycler_row, parent, false)
        return ChatModelViewHolder(ChatMessageModelView)
    }

    override fun onBindViewHolder(
        holder: ChatModelViewHolder,
        position: Int,
        model: ChatMessageModel
    ) {
        if (model.senderId == currentUserId()) {
            holder.LeftChatLayout.visibility = View.GONE
            holder.RightChatLayout.visibility = View.VISIBLE
            holder.rightChatTextview.text = model.message
        } else {
            holder.LeftChatLayout.visibility = View.VISIBLE
            holder.RightChatLayout.visibility = View.GONE
            holder.leftChatTextview.text = model.message
        }
    }

    inner class ChatModelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var LeftChatLayout: LinearLayout =
            (itemView).findViewById(R.id.left_chat_layout)
        var RightChatLayout: LinearLayout =
            (itemView).findViewById(R.id.right_chat_layout)
        var leftChatTextview: TextView = (itemView).findViewById(R.id.left_chat_textview)
        var rightChatTextview: TextView = (itemView).findViewById(R.id.right_chat_textview)
    }
}
