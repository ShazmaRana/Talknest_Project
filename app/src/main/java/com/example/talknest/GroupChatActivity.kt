package com.example.talknest

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.allGroupCollectionRefrence
import com.example.talknest.utils.FirebaseUtil.currentUserDetails
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.example.talknest.utils.FirebaseUtil.getGroupMessagesRef
import com.example.talknest.utils.FirebaseUtil.getGroupRef
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp

class GroupChatActivity : AppCompatActivity() {

    private var groupId: String? = null
    private var groupName: String? = null
    private lateinit var rv: RecyclerView
    private lateinit var messageInput: EditText
    private lateinit var sendMessageBtn: ImageButton
    private var adapter: GroupChat_Recycler_Adapter? = null
    private lateinit var groupNameTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_chat)

        groupId = intent.getStringExtra("groupId")
        groupName = intent.getStringExtra("groupName")

        rv = findViewById(R.id.chat_recycler_view)
        messageInput = findViewById(R.id.chat_message_input)
        sendMessageBtn = findViewById(R.id.message_send_btn)
        groupNameTv = findViewById(R.id.group_name)
        setupChatRecyclerView()

        if (groupName != null) {
            groupNameTv.text = groupName
        } else {
            getGroupRef(groupId!!).get().addOnSuccessListener { snapshot: DocumentSnapshot ->
                if (snapshot.exists()) {
                    val group = snapshot.toObject(GroupModel::class.java)
                    if (group != null) {
                        groupNameTv.text = group.groupName
                    }
                }
            }
        }

        sendMessageBtn.setOnClickListener {
            val message = messageInput.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessageToGroup(message)
            }
        }
    }

    private fun setupChatRecyclerView() {
        val query = getGroupMessagesRef(groupId!!)
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val options = FirestoreRecyclerOptions.Builder<ChatMessageModel>()
            .setQuery(query, ChatMessageModel::class.java)
            .build()

        adapter = GroupChat_Recycler_Adapter(options, this)
        val manager = LinearLayoutManager(this)
        manager.reverseLayout = true
        rv.layoutManager = manager
        rv.adapter = adapter
        adapter?.startListening()
    }

    private fun sendMessageToGroup(message: String) {
        currentUserDetails().get().addOnSuccessListener { snapshot: DocumentSnapshot ->
            if (snapshot.exists()) {
                val currentUser = snapshot.toObject(User::class.java)
                val chatMessageModel = ChatMessageModel(
                    currentUserId(),
                    currentUser!!.name,
                    message,
                    Timestamp.now()
                )

                getGroupMessagesRef(groupId!!).add(chatMessageModel)

                allGroupCollectionRefrence().document(groupId!!).update(
                    mapOf(
                        "lastMessage" to message,
                        "lastMessageSenderId" to currentUserId(),
                        "lastMessageTimestamp" to Timestamp.now()
                    )
                )

                messageInput.setText("")
            }
        }
    }
}
