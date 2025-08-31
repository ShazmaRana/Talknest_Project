package com.example.talknest

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.GroupRecyclerAdapter.GroupViewHolder
import com.example.talknest.utils.FirebaseUtil.timestampToString
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions

class GroupRecyclerAdapter(options: FirestoreRecyclerOptions<GroupModel?>, var context: Context) :
    FirestoreRecyclerAdapter<GroupModel, GroupViewHolder>(options) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val groupView =
            LayoutInflater.from(context).inflate(R.layout.recent_group_items, parent, false)
        return GroupViewHolder(groupView)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int, model: GroupModel) {
        holder.groupName.text = model.groupName
        holder.lastMessage.text =
            if (model.lastMessage != null) model.lastMessage else "No messages yet"

        if (model.lastMessageTimestamp != null) {
            holder.lastMessageTime.text = timestampToString(model.lastMessageTimestamp!!)
        } else {
            holder.lastMessageTime.text = ""
        }

        holder.itemView.setOnClickListener { v: View? ->
            val intent = Intent(
                context,
                GroupChatActivity::class.java
            )
            intent.putExtra("groupId", model.id)
            intent.putExtra("groupName", model.groupName)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    inner class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var groupName: TextView =
            itemView.findViewById(R.id.group_name)
        var lastMessage: TextView =
            itemView.findViewById(R.id.lastmsg_text)
        var lastMessageTime: TextView =
            itemView.findViewById(R.id.timestamp)
        var groupProfile: ImageView =
            itemView.findViewById(R.id.group_picture_view)
    }
}
