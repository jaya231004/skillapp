package com.example.skillapp

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var chatLayout: LinearLayout
    private lateinit var skillInput: AutoCompleteTextView
    private lateinit var messageInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔥 Firebase Init
        database = FirebaseDatabase.getInstance().reference

        // ✅ Firebase Connection Test
        database.child("test")
            .setValue("Backend Connected Successfully")
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Firebase Connected ✅",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Firebase Error: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        // 📦 Views
        skillInput =
            findViewById(R.id.skillInput)

        val generateBtn =
            findViewById<Button>(R.id.generateBtn)

        val connectBtn =
            findViewById<Button>(R.id.connectBtn)

        val profileBtn =
            findViewById<Button>(R.id.profileBtn)

        chatLayout =
            findViewById(R.id.chatLayout)

        messageInput =
            findViewById(R.id.messageInput)

        val sendBtn =
            findViewById<Button>(R.id.sendBtn)

        // 📚 Skill Suggestions
        val skills = arrayOf(
            "Coding",
            "Tailoring",
            "Digital Marketing",
            "Carpentry",
            "Graphic Design",
            "Photography",
            "Cooking",
            "Mobile Repair",
            "Video Editing",
            "Web Development"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            skills
        )

        skillInput.setAdapter(adapter)

        // 🚀 Generate Skill Info
        generateBtn.setOnClickListener {

            val skill =
                skillInput.text.toString()
                    .trim()

            if (skill.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please enter a skill",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            saveSkill(skill)

            showUserMessage(skill)

            val explanation =
                getSkillExplanation(skill)

            showBotMessage(explanation)

            loadMatchingUsers(skill)
        }

        // 🤝 Connect Button
        connectBtn.setOnClickListener {

            val skill =
                skillInput.text.toString().trim()

            if (skill.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter a skill first",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Connecting with people for $skill 🤝",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // 👤 Open Profile Page
        profileBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ProfileActivity::class.java
                )
            )
        }

        // 💬 Send Chat Message
        sendBtn.setOnClickListener {

            sendMessage()
        }

        // 📡 Load Realtime Messages
        loadMessages()
    }

    // =========================================
    // 💾 Save Skill
    // =========================================

    private fun saveSkill(skill: String) {

        database.child("skills")
            .push()
            .setValue(skill)
    }

    // =========================================
    // 📖 Skill Explanation
    // =========================================

    private fun getSkillExplanation(
        skill: String
    ): String {

        return when {

            skill.lowercase().contains("coding") -> {

                """
                🔹 Coding Roadmap
                
                1. Learn programming basics
                2. Practice daily
                3. Build projects
                4. Learn frameworks
                5. Start freelancing
                """.trimIndent()
            }

            skill.lowercase()
                .contains("tailoring") -> {

                """
                🔹 Tailoring Roadmap
                
                1. Learn stitching
                2. Practice designs
                3. Take measurements
                4. Design clothes
                5. Start tailoring business
                """.trimIndent()
            }

            skill.lowercase()
                .contains("digital marketing") -> {

                """
                🔹 Digital Marketing Roadmap
                
                1. Learn SEO
                2. Create content
                3. Run social media ads
                4. Learn analytics
                5. Work with brands
                """.trimIndent()
            }

            else -> {

                """
                🔹 Skill: $skill
                
                1. Learn basics
                2. Practice regularly
                3. Gain experience
                4. Build projects
                5. Offer services
                """.trimIndent()
            }
        }
    }

    // =========================================
    // 💬 Show User Message
    // =========================================

    private fun showUserMessage(
        message: String
    ) {

        val textView = TextView(this)

        textView.text = "You: $message"

        textView.setPadding(
            20,
            15,
            20,
            15
        )

        textView.setBackgroundColor(
            0xFFE1FFC7.toInt()
        )

        val params =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        params.gravity = Gravity.END

        params.setMargins(
            0,
            10,
            0,
            10
        )

        chatLayout.addView(
            textView,
            params
        )
    }

    // =========================================
    // 🤖 Show Bot Message
    // =========================================

    private fun showBotMessage(
        message: String
    ) {

        val textView = TextView(this)

        textView.text = message

        textView.setPadding(
            20,
            15,
            20,
            15
        )

        textView.setBackgroundColor(
            0xFFFFFFFF.toInt()
        )

        val params =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        params.gravity = Gravity.START

        params.setMargins(
            0,
            10,
            0,
            10
        )

        chatLayout.addView(
            textView,
            params
        )
    }

    // =========================================
    // 🤝 Load Matching Users
    // =========================================

    private fun loadMatchingUsers(
        skill: String
    ) {

        database.child("users")
            .addListenerForSingleValueEvent(
                object : ValueEventListener {

                    override fun onDataChange(
                        snapshot: DataSnapshot
                    ) {

                        val matchedUsers =
                            StringBuilder()

                        for (userSnap in snapshot.children) {

                            val otherSkill =
                                userSnap.child("skill")
                                    .value.toString()

                            if (
                                otherSkill.isNotEmpty() &&
                                otherSkill.lowercase() !=
                                skill.lowercase()
                            ) {

                                matchedUsers.append(
                                    "• $otherSkill User\n"
                                )
                            }
                        }

                        if (matchedUsers.isEmpty()) {

                            matchedUsers.append(
                                "No matching users found."
                            )
                        }

                        showBotMessage(
                            "🤝 People you can connect with:\n\n$matchedUsers"
                        )
                    }

                    override fun onCancelled(
                        error: DatabaseError
                    ) {

                        Toast.makeText(
                            this@MainActivity,
                            error.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
    }

    // =========================================
    // 📤 Send Message
    // =========================================

    private fun sendMessage() {

        val message =
            messageInput.text.toString()
                .trim()

        if (message.isEmpty()) {

            Toast.makeText(
                this,
                "Enter a message",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val userEmail =
            FirebaseAuth.getInstance()
                .currentUser?.email
                ?: "Anonymous User"

        val messageMap = mapOf(
            "sender" to userEmail,
            "message" to message
        )

        database.child("messages")
            .push()
            .setValue(messageMap)
            .addOnSuccessListener {

                messageInput.setText("")
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Failed: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // =========================================
    // 📱 Load Messages Realtime
    // =========================================

    private fun loadMessages() {

        database.child("messages")
            .addValueEventListener(
                object : ValueEventListener {

                    override fun onDataChange(
                        snapshot: DataSnapshot
                    ) {

                        chatLayout.removeAllViews()

                        for (msgSnap in snapshot.children) {

                            val sender =
                                msgSnap.child("sender")
                                    .value.toString()

                            val message =
                                msgSnap.child("message")
                                    .value.toString()

                            val textView =
                                TextView(this@MainActivity)

                            textView.text =
                                "$sender\n$message"

                            textView.setPadding(
                                20,
                                15,
                                20,
                                15
                            )

                            val params =
                                LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT
                                )

                            params.setMargins(
                                0,
                                10,
                                0,
                                10
                            )

                            if (
                                sender ==
                                FirebaseAuth.getInstance()
                                    .currentUser?.email
                            ) {

                                params.gravity =
                                    Gravity.END

                                textView.setBackgroundColor(
                                    0xFFE1FFC7.toInt()
                                )

                            } else {

                                params.gravity =
                                    Gravity.START

                                textView.setBackgroundColor(
                                    0xFFFFFFFF.toInt()
                                )
                            }

                            chatLayout.addView(
                                textView,
                                params
                            )
                        }
                    }

                    override fun onCancelled(
                        error: DatabaseError
                    ) {

                        Toast.makeText(
                            this@MainActivity,
                            error.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
    }
}