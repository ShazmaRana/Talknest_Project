package com.example.talknest

import com.google.firebase.Timestamp


class GroupChatRoom_Model {
    var chatroomId: String? = null


    var lastmsg: String? = null
    var userIds: List<String>? = null

    var lastMessageTimestamp: Timestamp? = null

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

