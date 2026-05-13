package com.example.skillapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SkillsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_skills)

        val skillInput = findViewById<AutoCompleteTextView>(R.id.skillInput)
        val explainBtn = findViewById<Button>(R.id.explainBtn)
        val profileBtn = findViewById<Button>(R.id.profileBtn)
        val resultText = findViewById<TextView>(R.id.resultText)

        val skills = arrayOf(
            "Coding",
            "Tailoring",
            "Digital Marketing",
            "Graphic Design"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, skills)
        skillInput.setAdapter(adapter)

        explainBtn.setOnClickListener {
            val skill = skillInput.text.toString().trim().lowercase()

            val result = when {
                skill.contains("coding") -> "1. Learn basics\n2. Practice daily\n3. Build apps"
                skill.contains("tailoring") -> "1. Learn stitching\n2. Practice designs\n3. Start business"
                else -> "1. Learn basics\n2. Practice regularly\n3. Gain experience"
            }

            resultText.text = result
        }

        profileBtn.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
