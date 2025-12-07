class UserDatabase {

    private val db = FirebaseFirestore.getInstance()

    fun saveUser(uid: String, data: JSONObject, onDone: (Boolean) -> Unit) {

        val userMap = mapOf(
            "age" to data.optString("age"),
            "nickname" to data.optString("nickname"),
            "gender" to data.optString("gender"),
            "phone" to data.optString("phone")
        )

        val pages = listOf("page1", "page2", "page3", "page4", "page5")
        var completed = 0
        var failed = false

        pages.forEach { page ->

            db.collection("users")
                .document(uid)
                .collection("dataPages")
                .document(page)
                .set(userMap)
                .addOnSuccessListener {
                    completed++
                    if (completed == pages.size && !failed) {
                        onDone(true)   // success
                    }
                }
                .addOnFailureListener { error ->
                    failed = true
                    Log.e("Firestore", "Failed at $page", error)
                    onDone(false)   // failure
                }
        }
    }
}
