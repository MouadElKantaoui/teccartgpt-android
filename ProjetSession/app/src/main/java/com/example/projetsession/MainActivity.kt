package com.example.projetsession

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val editText = findViewById<EditText>(R.id.editTextText)
        val container = findViewById<LinearLayout>(R.id.container)
        val envoyerBtn = findViewById<Button>(R.id.button)

        envoyerBtn.setOnClickListener {
            val text = editText.text.toString()

            val userMessage = TextView(this@MainActivity).apply {
                this.text = text
                this.textSize = 16f
                this.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.black))
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 8, 0, 8)
                this.layoutParams = params
            }
            container.addView(userMessage)

            val message = Message("user", text)
            val request = Request("openai/gpt-4o", 1024, listOf(message))

            val call = ApiService.createMessage(request)
            call.enqueue(object : Callback<Reponse> {
                override fun onResponse(call: Call<Reponse>, response: Response<Reponse>) {
                    if (response.isSuccessful) {
                        val reponse = response.body()

                        if (reponse?.choices.isNullOrEmpty()) {
                            Log.e("API", "Aucune réponse reçue de l'assistant.")
                            return
                        }

                        val messageContent = reponse?.choices?.firstOrNull()?.message?.content ?: "Pas de réponse"

                        val assistantMessage = TextView(this@MainActivity).apply {
                            this.text = messageContent
                            this.setPadding(32, 32, 32, 32)
                            this.textSize = 16f
                            this.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.black))
                            this.setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
                            val layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            layoutParams.setMargins(0, 8, 0, 8)
                            this.layoutParams = layoutParams
                        }

                        container.addView(assistantMessage)
                        editText.text.clear()
                        Log.d("Retrofit", "Réponse reçue avec succès")
                    } else {
                        Log.e("Retrofit", "Erreur HTTP: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<Reponse>, t: Throwable) {
                    Log.e("Retrofit", "Erreur réseau: ${t.message}")
                }
            })
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
