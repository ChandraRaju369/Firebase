package com.example.firebase

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val age = findViewById<EditText>(R.id.age)
        val nickname = findViewById<EditText>(R.id.nickname)
        val gender = findViewById<EditText>(R.id.gender)
        val phone = findViewById<EditText>(R.id.phone)
        val otp = findViewById<EditText>(R.id.otp)
        val sendOtpBtn = findViewById<Button>(R.id.sendOtpBtn)
        val signupBtn = findViewById<Button>(R.id.signupBtn)
        val goToLogin = findViewById<Button>(R.id.goToLoginBtn)

        val database = UserDatabase()

        // ================
        // SEND OTP
        // ================
        sendOtpBtn.setOnClickListener {
            val phoneNumber = "+91" + phone.text.toString().trim()

            if (phoneNumber.length < 13) {
                Toast.makeText(this, "Enter valid 10-digit phone number", Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(this@SignUpActivity, e.message, Toast.LENGTH_SHORT).show()
                    }

                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                        verificationId = id
                        Toast.makeText(this@SignUpActivity, "OTP sent!", Toast.LENGTH_SHORT).show()
                    }
                })
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        }

        // ====================
        // VERIFY OTP & SIGN UP
        // ====================
        signupBtn.setOnClickListener {

            if (verificationId == null) {
                Toast.makeText(this, "Send OTP first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val otpCode = otp.text.toString()
            if (otpCode.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val credential = PhoneAuthProvider.getCredential(verificationId!!, otpCode)

            auth.signInWithCredential(credential).addOnSuccessListener { result ->

                val uid = result.user!!.uid

                val data = JSONObject().apply {
                    put("age", age.text.toString())
                    put("nickname", nickname.text.toString())
                    put("gender", gender.text.toString())
                    put("phone", phone.text.toString())
                }

                database.saveUser(uid, data) {
                    val intent = Intent(this, WelcomeActivity::class.java)
                    intent.putExtra("nickname", nickname.text.toString())
                    startActivity(intent)
                    finish()
                }
            }
        }

        // =============
        // GO TO LOGIN
        // =============
        goToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
