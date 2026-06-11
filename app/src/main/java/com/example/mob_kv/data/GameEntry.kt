package com.example.mob_kv.data

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class GameEntry(
    // DocumentId tells Firestore to autopopulate the document ID field.
    @DocumentId
    var id: String = "",
    var nickname: String = "",
    var score: Int = 0,
    var playedAt: Date = Date()
)