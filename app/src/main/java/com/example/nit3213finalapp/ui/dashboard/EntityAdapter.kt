package com.example.nit3213finalapp.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nit3213finalapp.R

class EntityAdapter(
    private val onItemClick: (Map<String, Any?>) -> Unit
) : RecyclerView.Adapter<EntityAdapter.EntityViewHolder>() {

    private val entities = mutableListOf<Map<String, Any?>>()

    class EntityViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvEntitySummary: TextView =
            itemView.findViewById(R.id.tvEntitySummary)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EntityViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_entity, parent, false)

        return EntityViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: EntityViewHolder,
        position: Int
    ) {
        val entity = entities[position]

        val summary = entity.entries
            .filterNot {
                it.key.equals(
                    "description",
                    ignoreCase = true
                )
            }
            .joinToString("\n") { entry ->
                "${makeReadable(entry.key)}: ${entry.value ?: "N/A"}"
            }

        holder.tvEntitySummary.text =
            summary.ifBlank { "Tap to view details" }

        holder.itemView.setOnClickListener {
            onItemClick(entity)
        }
    }

    override fun getItemCount(): Int {
        return entities.size
    }

    fun updateEntities(newEntities: List<Map<String, Any?>>) {
        entities.clear()
        entities.addAll(newEntities)
        notifyDataSetChanged()
    }

    private fun makeReadable(key: String): String {
        return key
            .replace("_", " ")
            .replace(
                Regex("([a-z])([A-Z])"),
                "\$1 \$2"
            )
            .replaceFirstChar {
                if (it.isLowerCase()) {
                    it.titlecase()
                } else {
                    it.toString()
                }
            }
    }
}