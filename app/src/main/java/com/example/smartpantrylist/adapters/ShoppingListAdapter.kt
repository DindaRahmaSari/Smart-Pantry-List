package com.example.smartpantrylist.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpantrylist.R
import com.example.smartpantrylist.models.ShoppingItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class ShoppingListAdapter(
    private val itemList: List<ShoppingItem>,
    private val onItemClick: (ShoppingItem) -> Unit,
    private val onItemLongClick: (ShoppingItem) -> Unit,
    private val onEditClick: (ShoppingItem) -> Unit // 🔹 callback edit
) : RecyclerView.Adapter<ShoppingListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.itemName)
        val quantity: TextView = view.findViewById(R.id.itemQuantity)
        val expiry: TextView = view.findViewById(R.id.itemExpiry)
        val expiredLabel: TextView = view.findViewById(R.id.expiredLabel)
        val cardView: CardView = view as CardView
        val btnEdit: ImageView = view.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_row, parent, false)
        return ViewHolder(view as CardView)
    }

    override fun getItemCount(): Int = itemList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itemList[position]
        holder.name.text = item.name
        holder.quantity.text = "Qty: ${item.quantity}"
        holder.expiry.text = item.expiry


        if (item.expiry.isEmpty()) {
            holder.cardView.setCardBackgroundColor(android.graphics.Color.WHITE)
            holder.expiredLabel.visibility = View.GONE
        } else {
            try {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val expiryDate = LocalDate.parse(item.expiry, formatter)
                val today = LocalDate.now()
                val daysLeft = ChronoUnit.DAYS.between(today, expiryDate)

                holder.cardView.setCardBackgroundColor(
                    when {
                        daysLeft < 0 -> android.graphics.Color.parseColor("#FFCDD2") // merah
                        daysLeft <= 3 -> android.graphics.Color.parseColor("#FFF9C4") // kuning
                        else -> android.graphics.Color.parseColor("#C8E6C9") // hijau
                    }
                )


                when {
                    daysLeft < 0 -> { // Sudah expired
                        holder.expiredLabel.text = "[EXPIRED]"
                        holder.expiredLabel.setTextColor(android.graphics.Color.parseColor("#D32F2F"))
                        holder.expiredLabel.visibility = View.VISIBLE
                    }
                    daysLeft <= 3 -> { // Hampir expired
                        holder.expiredLabel.text = "[Hampir Expired]"
                        holder.expiredLabel.setTextColor(android.graphics.Color.parseColor("#F57C00"))
                        holder.expiredLabel.visibility = View.VISIBLE
                    }
                    else -> { // Aman
                        holder.expiredLabel.visibility = View.GONE
                    }
                }

            } catch (_: Exception) {
                holder.cardView.setCardBackgroundColor(android.graphics.Color.WHITE)
                holder.expiredLabel.visibility = View.GONE
            }
        }

        holder.itemView.setOnClickListener { onItemClick(item) }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(item)
            true
        }

        holder.btnEdit.setOnClickListener { onEditClick(item) }
    }
}
