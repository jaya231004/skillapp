package com.example.skillapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val profileText = findViewById<TextView>(R.id.profileText)

        val user = FirebaseAuth.getInstance().currentUser

        profileText.text = "Logged in as:\n${user?.email}"
    }
}
