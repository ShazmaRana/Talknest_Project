package com.example.talknest

import com.google.firebase.Timestamp

class GroupModel {
    // Getters & Setters
    @JvmField
    var id: String? = null
    @JvmField
    var groupName: String? = null
    var createdBy: String? = null
    var memberIds: List<String>? = null
    var createdAt: Timestamp? = null

    var groupProfileUrl: String? = null // optional
    @JvmField
    var lastMessage: String? = null // last sent message
    var lastMessageSenderId: String? = null
    @JvmField
    var lastMessageTimestamp: Timestamp? = null

    constructor()

    constructor(
        id: String?,
        groupName: String?,
        createdBy: String?,
        memberIds: List<String>?,
        createdAt: Timestamp?
    ) {
        this.id = id
        this.groupName = groupName
        this.createdBy = createdBy
        this.memberIds = memberIds
        this.createdAt = createdAt

        // defaults
        this.lastMessage = "Group created"
        this.lastMessageTimestamp = createdAt
    }
}
