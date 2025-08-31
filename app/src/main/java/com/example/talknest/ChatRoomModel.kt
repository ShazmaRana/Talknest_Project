package com.example.talknest

import com.google.firebase.Timestamp

class ChatRoomModel {
    var chatroomId: String? = null


    @JvmField
    var lastmsg: String? = null
    @JvmField
    var userIds: List<String>? = null

    @JvmField
    var lastMessageTimestamp: Timestamp? = null

    @JvmField
    var lastMessageSenedrId: String? = null


    constructor()

    constructor(
        chatroomId: String?,
        userIds: List<String>?,
        lastMessageTimestamp: Timestamp?,
        lastMessageSenedrId: String?
    ) {
        this.chatroomId = chatroomId
        this.userIds = userIds
        this.lastMessageTimestamp = lastMessageTimestamp
        this.lastMessageSenedrId = lastMessageSenedrId
    }
}
