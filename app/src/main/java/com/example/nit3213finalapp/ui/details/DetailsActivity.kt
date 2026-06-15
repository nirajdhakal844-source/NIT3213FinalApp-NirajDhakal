package com.example.nit3213finalapp.ui.details

import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nit3213finalapp.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DetailsActivity : AppCompatActivity() {

    private lateinit var detailsContainer: LinearLayout
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        detailsContainer = findViewById(R.id.detailsContainer)
        btnBack = findViewById(R.id.btnBack)

        val entityJson = intent.getStringExtra("ENTITY_JSON")

        if (entityJson.isNullOrBlank()) {
            showError("Entity information was not received.")
        } else {
            displayEntityDetails(entityJson)
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun displayEntityDetails(entityJson: String) {
        try {
            val type = object :
                TypeToken<Map<String, Any?>>() {}.type

            val entity: Map<String, Any?> =
                Gson().fromJson(entityJson, type)

            detailsContainer.removeAllViews()

            entity.forEach { entry ->
                addDetailRow(
                    makeReadable(entry.key),
                    formatValue(entry.value)
                )
            }

        } catch (exception: Exception) {
            showError("Unable to display entity details.")
        }
    }

    private fun addDetailRow(
        label: String,
        value: String
    ) {
        val labelTextView = TextView(this).apply {
            text = label
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                getColor(android.R.color.darker_gray)
            )

            setPadding(
                0,
                14,
                0,
                4
            )
        }

        val valueTextView = TextView(this).apply {
            text = value
            textSize = 17f
            setTextColor(
                getColor(android.R.color.black)
            )

            setPadding(
                0,
                0,
                0,
                14
            )
        }

        detailsContainer.addView(labelTextView)
        detailsContainer.addView(valueTextView)
    }

    private fun makeReadable(key: String): String {
        return key
            .replace("_", " ")
            .replace(
                Regex("([a-z])([A-Z])"),
                "$1 $2"
            )
            .replaceFirstChar {
                if (it.isLowerCase()) {
                    it.titlecase()
                } else {
                    it.toString()
                }
            }
    }

    private fun formatValue(value: Any?): String {
        return when (value) {
            null -> "N/A"

            is Double -> {
                if (value % 1.0 == 0.0) {
                    value.toInt().toString()
                } else {
                    value.toString()
                }
            }

            else -> value.toString()
        }
    }

    private fun showError(message: String) {
        detailsContainer.removeAllViews()

        val errorTextView = TextView(this).apply {
            text = message
            textSize = 17f
            setTextColor(
                getColor(android.R.color.holo_red_dark)
            )
        }

        detailsContainer.addView(errorTextView)

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}