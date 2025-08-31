package com.example.talknest

class Message(
    var from: String,
    var to: String,
    var msg_text: String,
    private val timestamp: String,
    var status: String
)
