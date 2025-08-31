package com.example.talknest

import com.google.firebase.Timestamp

class User {
    var id: String? = null
    var name: String? = null
    var email: String? = null

    var role: String? = null

    var createdTimestamp: Timestamp? = null

    var fcmToken: String? = null

    constructor()
    constructor(Id: String?, Name: String?, Email: String?, Role: String?) {
        this.id = Id
        this.name = Name
        this.email = Email
        this.role = Role
    }
}
