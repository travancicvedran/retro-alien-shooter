package com.example.mob_kv.data

import com.google.firebase.firestore.DocumentId

data class UserProfile(
    // DocumentId tells Firestore to autopopulate the document ID field.
    @DocumentId
    var uid : String = "",
    var username : String = "",
    var email : String = "",
    var isAdmin : Boolean = false
)