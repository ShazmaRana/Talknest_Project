package com.example.talknest.utils

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.text.SimpleDateFormat

object FirebaseUtil {
    @JvmStatic
    fun currentUserId(): String? {
        return FirebaseAuth.getInstance().uid
    }

    @JvmStatic
    val isLoggedIn: Boolean
        get() {
            if (currentUserId() != null) {
                return true
            }
            return false
        }

    @JvmStatic
    fun currentUserDetails(): DocumentReference {
        return FirebaseFirestore.getInstance().collection("Users").document(currentUserId()!!)
    }

    @JvmStatic
    fun allUserCollectionRefrence(): CollectionReference {
        return FirebaseFirestore.getInstance().collection("Users")
    }

    @JvmStatic
    fun getChatRoomRefrence(chatroomId: String): DocumentReference {
        return FirebaseFirestore.getInstance().collection("ChatRooms").document(chatroomId)
    }

    @JvmStatic
    fun getChatroomMessageRefrence(chatroomId: String): CollectionReference {
        return getChatRoomRefrence(chatroomId).collection("Chats")
    }

    @JvmStatic
    fun getChatRoomId(userId1: String, userId2: String): String {
        return if (userId1.hashCode() < userId2.hashCode()) {
            userId1 + "_" + userId2
        } else {
            userId2 + "_" + userId1
        }
    }


    @JvmStatic
    fun allChatroomCollectionRefrence(): CollectionReference {
        return FirebaseFirestore.getInstance().collection("ChatRooms")
    }

    fun getOtherUserFromChatroom(userIds: List<String>): DocumentReference {
        return if (userIds[0] == currentUserId()) {
            allUserCollectionRefrence().document(userIds[1])
        } else allUserCollectionRefrence().document(userIds[0])
    }


    @JvmStatic
    fun timestampToString(timestamp: Timestamp): String {
        return SimpleDateFormat("HH:MM").format(timestamp.toDate())
    }

    fun logout() {
        FirebaseAuth.getInstance().signOut()
    }

    @JvmStatic
    val currentProfilePicStorageRef: StorageReference
        get() = FirebaseStorage.getInstance().reference.child("profile_pics")
            .child(currentUserId()!!)

    @JvmStatic
    fun getOtherProfilePicStorageRef(otherUserId: String): StorageReference {
        return FirebaseStorage.getInstance().reference.child("profile_pics")
            .child(otherUserId)
    }

    fun setTypingStatus(chatRoomId: String, userId: String, isTyping: Boolean) {
        getChatRoomRefrence(chatRoomId)
            .update("typing.$userId", isTyping)
    }

    fun listenToTypingStatus(chatRoomId: String, otherUserId: String, listener: TypingListener) {
        getChatRoomRefrence(chatRoomId).addSnapshotListener { snapshot: DocumentSnapshot?, e: FirebaseFirestoreException? ->
            if (e != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
            val isTyping = snapshot.getBoolean("typing.$otherUserId")
            if (isTyping != null) {
                listener.onTypingChanged(isTyping)
            }
        }
    }

    // GROUPS ROOT
    @JvmStatic
    fun allGroupCollectionRefrence(): CollectionReference {
        return FirebaseFirestore.getInstance().collection("Groups")
    }

    @JvmStatic
    fun getGroupRef(groupId: String): DocumentReference {
        return allGroupCollectionRefrence().document(groupId)
    }

    @JvmStatic
    fun getGroupMessagesRef(groupId: String): CollectionReference {
        return getGroupRef(groupId).collection("Messages")
    }

    // create a new group doc id
    fun newGroupId(): String {
        return allGroupCollectionRefrence().document().id
    }

    fun updateGroupLastMessage(groupId: String, text: String?, senderId: String?, ts: Timestamp?) {
        getGroupRef(groupId).update(
            "lastMessage", text,
            "lastMessageSenderId", senderId,
            "lastMessageTimestamp", ts
        )
    }

    // Interface for callback
    interface TypingListener {
        fun onTypingChanged(isTyping: Boolean)
    }
}
