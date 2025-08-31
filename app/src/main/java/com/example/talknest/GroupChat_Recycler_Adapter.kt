package com.example.talknest

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions


class GroupChat_Recycler_Adapter(
    options: FirestoreRecyclerOptions<ChatMessageModel?>,
    var context: Context
) :
    FirestoreRecyclerAdapter<ChatMessageModel, GroupChat_Recycler_Adapter.ChatModelViewHolder>(
        options
    ) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatModelViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.group_chat_message_recycler_row, parent, false)
        return ChatModelViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ChatModelViewHolder,
        position: Int,
        model: ChatMessageModel
    ) {
        val senderName: String?
        if (model.senderId == currentUserId()) {
            senderName = "You"
            holder.LeftChatLayout.visibility = View.GONE
            holder.RightChatLayout.visibility = View.VISIBLE

            holder.rightChatTextview.text = buildStyledMessage(senderName, model.message)
        } else {
            senderName = model.senderName // make sure ChatMessageModel has senderName
            holder.LeftChatLayout.visibility = View.VISIBLE
            holder.RightChatLayout.visibility = View.GONE

            holder.leftChatTextview.text = buildStyledMessage(senderName, model.message)
        }
    }

    private fun buildStyledMessage(sender: String?, message: String?): SpannableStringBuilder {
        val builder = SpannableStringBuilder()

        // Sender styled
        val senderSpan = SpannableString(sender + "\n")
        senderSpan.setSpan(
            ForegroundColorSpan(Color.parseColor("#800080")),
            0,
            senderSpan.length,
            0
        )
        senderSpan.setSpan(StyleSpan(Typeface.BOLD), 0, senderSpan.length, 0)

        // Message styled
        val messageSpan = SpannableString(message)
        messageSpan.setSpan(ForegroundColorSpan(Color.BLACK), 0, messageSpan.length, 0)

        builder.append(senderSpan)
        builder.append(messageSpan)

        return builder
    }

    inner class ChatModelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var LeftChatLayout: LinearLayout =
            itemView.findViewById(R.id.left_chat_layout)
        var RightChatLayout: LinearLayout =
            itemView.findViewById(R.id.right_chat_layout)
        var leftChatTextview: TextView =
            itemView.findViewById(R.id.left_chat_textview)
        var rightChatTextview: TextView =
            itemView.findViewById(R.id.right_chat_textview)
    }
}
