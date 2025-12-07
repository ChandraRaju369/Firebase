package com.example.firebase

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

@Composable
fun SignUpScreen() {

    val context = LocalContext.current
    val activity = context as Activity

    val auth = remember { FirebaseAuth.getInstance() }
    val database = remember { UserDatabase() }

    var age by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    var verificationId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Age") },
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("Nickname") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = gender,
            onValueChange = { gender = it },
            label = { Text("Gender") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = { otp = it },
            label = { Text("OTP") },
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // ====================
        // SEND OTP
        // ====================
        Button(
            onClick = {
                val phoneNumber = "+91${phone.trim()}"
                if (phone.length != 10) {
                    Toast.makeText(context, "Enter valid number", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val options = PhoneAuthOptions.newBuilder(auth)
                    .setPhoneNumber(phoneNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            credential.smsCode?.let { otp = it }
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }

                        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                            verificationId = id
                            Toast.makeText(context, "OTP Sent!", Toast.LENGTH_SHORT).show()
                        }
                    })
                    .build()

                PhoneAuthProvider.verifyPhoneNumber(options)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send OTP")
        }

        Spacer(Modifier.height(16.dp))

        // ====================
        // SIGN UP
        // ====================
        Button(
            onClick = {
                if (verificationId == null) {
                    Toast.makeText(context, "Send OTP first", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (otp.isEmpty()) {
                    Toast.makeText(context, "Enter OTP", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)

                auth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->

                        val uid = result.user!!.uid

                        val data = JSONObject().apply {
                            put("age", age)
                            put("nickname", nickname)
                            put("gender", gender)
                            put("phone", phone)
                        }

                        database.saveUser(uid, data) {
                            val intent = Intent(context, WelcomeActivity::class.java)
                            intent.putExtra("nickname", nickname)
                            context.startActivity(intent)
                            activity.finish()
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Invalid OTP", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Up")
        }

        Spacer(Modifier.height(16.dp))

        // ====================
        // GO TO LOGIN
        // ====================
        Button(
            onClick = {
                context.startActivity(Intent(context, LoginActivity::class.java))
                activity.finish()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Login")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSignup() {
    SignUpScreen()
}
