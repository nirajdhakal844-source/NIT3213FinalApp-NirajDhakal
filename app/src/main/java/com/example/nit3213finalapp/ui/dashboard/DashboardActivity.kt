package com.example.nit3213finalapp.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nit3213finalapp.R
import com.example.nit3213finalapp.ui.details.DetailsActivity
import com.example.nit3213finalapp.viewmodel.DashboardState
import com.example.nit3213finalapp.viewmodel.DashboardViewModel
import com.google.gson.Gson
import org.koin.androidx.viewmodel.ext.android.viewModel

class DashboardActivity : AppCompatActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModel()

    private lateinit var recyclerView: RecyclerView
    private lateinit var entityAdapter: EntityAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEntityTotal: TextView
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        recyclerView =
            findViewById(R.id.recyclerViewEntities)

        progressBar =
            findViewById(R.id.progressBar)

        tvEntityTotal =
            findViewById(R.id.tvEntityTotal)

        tvError =
            findViewById(R.id.tvError)

        setupRecyclerView()
        observeDashboardState()

        val keypass =
            intent.getStringExtra("KEYPASS")

        if (keypass.isNullOrBlank()) {
            showError(
                "Keypass was not received. Please login again."
            )
        } else {
            dashboardViewModel.loadDashboard(keypass)
        }
    }

    private fun setupRecyclerView() {
        entityAdapter = EntityAdapter { selectedEntity ->

            val entityJson =
                Gson().toJson(selectedEntity)

            val intent = Intent(
                this,
                DetailsActivity::class.java
            )

            intent.putExtra(
                "ENTITY_JSON",
                entityJson
            )

            startActivity(intent)
        }

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter =
            entityAdapter

        recyclerView.setHasFixedSize(true)
    }

    private fun observeDashboardState() {
        dashboardViewModel.dashboardState.observe(this) { state ->

            when (state) {
                is DashboardState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    tvError.visibility = View.GONE
                    tvEntityTotal.text = "Loading entities..."
                }

                is DashboardState.Success -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE

                    val dashboard =
                        state.dashboardResponse

                    tvEntityTotal.text =
                        "Total entities: ${dashboard.entityTotal}"

                    entityAdapter.updateEntities(
                        dashboard.entities
                    )

                    if (dashboard.entities.isEmpty()) {
                        showError(
                            "No entities were returned by the API."
                        )
                    }
                }

                is DashboardState.Error -> {
                    showError(state.message)
                }
            }
        }
    }

    private fun showError(message: String) {
        progressBar.visibility = View.GONE
        tvError.visibility = View.VISIBLE
        tvError.text = message

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}