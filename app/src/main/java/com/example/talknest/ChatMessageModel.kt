package com.example.talknest

import com.google.firebase.Timestamp

class ChatMessageModel {
    @JvmField
    var senderId: String? = null
    @JvmField
    var senderName: String? = null // ✅ Add this
    @JvmField
    var message: String? = null
    var timestamp: Timestamp? = null

    constructor()

    constructor(senderId: String?, senderName: String?, message: String?, timestamp: Timestamp?) {
        this.senderId = senderId
        this.senderName = senderName
        this.message = message
        this.timestamp = timestamp
    }
}
