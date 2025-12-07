package com.example.firebase

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

@Composable
fun LoginScreen() {
    val context = LocalContext.current
    val activity = context as? Activity

    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }

    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Phone Input
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // OTP Input
        OutlinedTextField(
            value = otp,
            onValueChange = { otp = it },
            label = { Text("OTP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Send OTP Button
        Button(
            onClick = {
                val phoneNumber = "+91" + phone.trim()

                if (phoneNumber.length < 13) { // +91 is 3 chars, need 10 digits -> 13
                    Toast.makeText(context, "Enter valid 10-digit number", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (activity == null) return@Button

                val options = PhoneAuthOptions.newBuilder(auth)
                    .setPhoneNumber(phoneNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            val code = credential.smsCode
                            if (code != null) {
                                otp = code
                            }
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

        Spacer(modifier = Modifier.height(8.dp))

        // Login Button
        Button(
            onClick = {
                val code = otp.trim()

                if (verificationId == null) {
                    Toast.makeText(context, "Send OTP first", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (code.isEmpty()) {
                    Toast.makeText(context, "Enter OTP", Toast.LENGTH_SHORT).show()
                    return@Button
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

                                val intent = Intent(context, WelcomeActivity::class.java)
                                intent.putExtra("nickname", nickname)
                                context.startActivity(intent)
                                activity?.finish()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Failed to load user data", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Invalid OTP", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }
    }
}
