package com.example.talknest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.AdapterDataObserver
import com.example.talknest.utils.AndroidUtil.getUserModelFromIntent
import com.example.talknest.utils.AndroidUtil.setProfilePic
import com.example.talknest.utils.FirebaseUtil.currentUserDetails
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.example.talknest.utils.FirebaseUtil.getChatRoomId
import com.example.talknest.utils.FirebaseUtil.getChatRoomRefrence
import com.example.talknest.utils.FirebaseUtil.getChatroomMessageRefrence
import com.example.talknest.utils.FirebaseUtil.getOtherProfilePicStorageRef
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp
import java.util.*

class ChatActivity : AppCompatActivity() {

    private var otherUser: User? = null
    private lateinit var messageInput: EditText
    private lateinit var otherUsername: TextView
    private lateinit var typingStatus: TextView
    private lateinit var sendMessageBtn: ImageButton
    private lateinit var backBtn: ImageButton
    private lateinit var rv: RecyclerView
    private lateinit var imageView: ImageView
    private var firestore: FirebaseFirestore? = null
    private var chatroomId: String? = null
    private var chatRoomModel: ChatRoomModel? = null
    private var adapter: ChatRecyclerAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        backBtn = findViewById(R.id.back_btn)
        messageInput = findViewById(R.id.chat_message_input)
        sendMessageBtn = findViewById(R.id.message_send_btn)
        rv = findViewById(R.id.chat_recycler_view)
        otherUsername = findViewById(R.id.other_username)
        imageView = findViewById(R.id.profile_picture_image_view)
        typingStatus = findViewById(R.id.other_typing_status)
        firestore = FirebaseFirestore.getInstance()

        // Get UserModel
        otherUser = getUserModelFromIntent(intent)
        chatroomId = getChatRoomId(currentUserId()!!, otherUser!!.id)

        // Load profile picture
        getOtherProfilePicStorageRef(otherUser!!.id).downloadUrl
            .addOnCompleteListener { t: Task<Uri> ->
                if (t.isSuccessful) {
                    val uri = t.result
                    setProfilePic(this@ChatActivity, uri, imageView)
                }
            }

        // Typing listener
        messageInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                val currentUserId = FirebaseAuth.getInstance().currentUser!!.uid
                val isTyping = s.isNotEmpty()
                FirebaseFirestore.getInstance().collection("Users")
                    .document(currentUserId)
                    .update("isTyping", isTyping)
            }

            override fun afterTextChanged(s: Editable) {}
        })

        // Listen for other user typing status
        FirebaseFirestore.getInstance().collection("Users")
            .document(otherUser!!.id)
            .addSnapshotListener { value: DocumentSnapshot?, error: FirebaseFirestoreException? ->
                if (error != null || value == null) return@addSnapshotListener
                val isTyping = value.getBoolean("isTyping") ?: false
                if (isTyping) {
                    typingStatus.visibility = View.VISIBLE
                    typingStatus.text = "Typing..."
                } else {
                    typingStatus.visibility = View.GONE
                }
            }

        // Back button
        backBtn.setOnClickListener {
            startActivity(Intent(this@ChatActivity, MainActivity::class.java))
            finish()
        }

        // Send button
        sendMessageBtn.setOnClickListener {
            val message = messageInput.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessageToUser(message)
            }
        }

        otherUsername.text = otherUser!!.name
        orCreateChatRoomModel()
        setupChatRecyclerView()
    }

    private fun setupChatRecyclerView() {
        val query = getChatroomMessageRefrence(chatroomId!!)
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val options = FirestoreRecyclerOptions.Builder<ChatMessageModel>()
            .setQuery(query, ChatMessageModel::class.java)
            .build()

        adapter = ChatRecyclerAdapter(options, applicationContext)
        val manager = LinearLayoutManager(this)
        manager.reverseLayout = true
        rv.layoutManager = manager
        rv.adapter = adapter
        adapter!!.startListening()

        adapter!!.registerAdapterDataObserver(object : AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                super.onItemRangeInserted(positionStart, itemCount)
                rv.smoothScrollToPosition(0)
            }
        })
    }

    private fun orCreateChatRoomModel() {
        getChatRoomRefrence(chatroomId!!).get()
            .addOnCompleteListener { task: Task<DocumentSnapshot> ->
                if (task.isSuccessful) {
                    chatRoomModel = task.result.toObject(ChatRoomModel::class.java)
                    if (chatRoomModel == null) {
                        // First time chat
                        chatRoomModel = ChatRoomModel(
                            chatroomId,
                            listOf(currentUserId(), otherUser!!.id),
                            Timestamp.now(),
                            ""
                        )
                        getChatRoomRefrence(chatroomId!!).set(chatRoomModel!!)
                    }
                }
            }
    }

    private fun sendMessageToUser(message: String) {
        if (chatRoomModel == null) {
            chatRoomModel = ChatRoomModel(
                chatroomId,
                listOf(currentUserId(), otherUser!!.id),
                Timestamp.now(),
                ""
            )
        }

        chatRoomModel!!.lastMessageTimestamp = Timestamp.now()
        chatRoomModel!!.lastMessageSenedrId = currentUserId()
        chatRoomModel!!.lastmsg = message

        getChatRoomRefrence(chatroomId!!).set(chatRoomModel!!)

        // Fetch current user’s details (to attach name)
        currentUserDetails().get().addOnSuccessListener { snapshot: DocumentSnapshot ->
            if (snapshot.exists()) {
                val currentUser = snapshot.toObject(User::class.java)
                val chatMessageModel = ChatMessageModel(
                    currentUserId(),
                    currentUser?.name ?: "",
                    message,
                    Timestamp.now()
                )
                getChatroomMessageRefrence(chatroomId!!)
                    .add(chatMessageModel)
                    .addOnCompleteListener { task: Task<DocumentReference> ->
                        if (task.isSuccessful) {
                            messageInput.setText("")
                        }
                    }
            }
        }
    }
}
