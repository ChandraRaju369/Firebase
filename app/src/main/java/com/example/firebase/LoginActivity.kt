package com.example.firebase

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential



class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val phone = findViewById<EditText>(R.id.loginPhone)
        val otp = findViewById<EditText>(R.id.loginOtp)
        val sendOtp = findViewById<Button>(R.id.sendOtpLogin)
        val loginBtn = findViewById<Button>(R.id.loginBtn)

        // ==========================
        // STEP 1 → SEND OTP
        // ==========================
        sendOtp.setOnClickListener {
            val phoneNumber = "+91" + phone.text.toString().trim()

            if (phoneNumber.length < 13) {
                Toast.makeText(this, "Enter valid 10-digit number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                        val code = credential.smsCode
                        if (code != null) otp.setText(code)
                    }

                    override fun onVerificationFailed(e: FirebaseException) {
                        Toast.makeText(this@LoginActivity, e.message, Toast.LENGTH_SHORT).show()
                    }

                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                        verificationId = id
                        Toast.makeText(this@LoginActivity, "OTP Sent!", Toast.LENGTH_SHORT).show()
                    }
                })
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        }

        // ==========================
        // STEP 2 → VERIFY OTP
        // ==========================
        loginBtn.setOnClickListener {

            val code = otp.text.toString()

            if (verificationId == null) {
                Toast.makeText(this, "Send OTP first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (code.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val credential = PhoneAuthProvider.getCredential(verificationId!!, code)

            auth.signInWithCredential(credential)
                .addOnSuccessListener { result ->

                    val uid = result.user?.uid ?: return@addOnSuccessListener

                    firestore.collection("users")
                        .document(uid)
                        .collection("dataPages")
                        .document("page1")
                        .get()
                        .addOnSuccessListener { doc ->

                            val nickname = doc.getString("nickname") ?: "User"

                            val intent = Intent(this, WelcomeActivity::class.java)
                            intent.putExtra("nickname", nickname)
                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
