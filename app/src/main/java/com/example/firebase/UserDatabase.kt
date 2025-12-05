package com.example.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject

class UserDatabase {

    private val db = FirebaseFirestore.getInstance()

    fun saveUser(uid: String, data: JSONObject, onDone: () -> Unit) {

        val userMap = hashMapOf(
            "age" to data.optString("age"),
            "nickname" to data.optString("nickname"),
            "gender" to data.optString("gender"),
            "phone" to data.optString("phone")
        )

        val pages = listOf("page1", "page2", "page3", "page4", "page5")
        var completed = 0

        pages.forEach { page ->
            db.collection("users")
                .document(uid)
                .collection("dataPages")
                .document(page)
                .set(userMap)
                .addOnSuccessListener {
                    completed++
                    if (completed == pages.size) onDone()
                }
                .addOnFailureListener { error ->
                    Log.e("Firestore", "Failed at $page", error)
                }
        }
    }
}
