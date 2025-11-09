package com.example.smartpantrylist

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpantrylist.adapters.ShoppingListAdapter
import com.example.smartpantrylist.models.ShoppingItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class StockActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ShoppingListAdapter
    private val stockList = mutableListOf<ShoppingItem>()
    private val filteredList = mutableListOf<ShoppingItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock)
        setSupportActionBar(findViewById(R.id.toolbarStock))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance().reference

        recyclerView = findViewById(R.id.recyclerViewStock)
        adapter = ShoppingListAdapter(
            filteredList,
            onItemClick = { item -> moveToShoppingList(item) },
            onItemLongClick = { item -> deleteItem(item) },
            onEditClick = { item -> showEditDialog(item) }  // 🔹 fungsi edit
        )


        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadStockList()
        setupSearchBar()
        setupSortSpinner()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun setupSearchBar() {
        val searchView = findViewById<SearchView>(R.id.searchViewStock)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.lowercase()?.trim() ?: ""
                filteredList.clear()
                filteredList.addAll(
                    if (query.isEmpty()) stockList
                    else stockList.filter { it.name.lowercase().contains(query) }
                )
                adapter.notifyDataSetChanged()
                return true
            }
        })
    }
    private fun showEditDialog(item: ShoppingItem) {
        val view = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val nameField = view.findViewById<EditText>(R.id.editItemName)
        val quantityField = view.findViewById<EditText>(R.id.editItemQuantity)
        val expiryField = view.findViewById<EditText>(R.id.editItemExpiry)

        // isi field dengan data lama
        nameField.setText(item.name)
        quantityField.setText(item.quantity.toString())
        expiryField.setText(item.expiry)

        AlertDialog.Builder(this)
            .setTitle("Edit Item")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->
                val name = nameField.text.toString().trim()
                val qty = quantityField.text.toString().toIntOrNull() ?: 0
                val expiry = expiryField.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(this, "Nama item harus diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updatedItem = ShoppingItem(name = name, quantity = qty, expiry = expiry)
                updatedItem.id = item.id // pakai id yang sama agar update di Firebase

                item.id?.let { id ->
                    db.child("users").child(auth.currentUser!!.uid)
                        .child("stockList").child(id)
                        .setValue(updatedItem)
                        .addOnSuccessListener { Toast.makeText(this, "${name} berhasil diperbarui ✅", Toast.LENGTH_SHORT).show() }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }


    private fun setupSortSpinner() {
        val spinner = findViewById<Spinner>(R.id.spinnerSort)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                when (position) {
                    0 -> filteredList.sortBy { it.name.lowercase() } // Nama A-Z
                    1 -> filteredList.sortBy { it.expiry }           // Kadaluarsa terdekat
                }
                adapter.notifyDataSetChanged()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadStockList() {
        val userId = auth.currentUser?.uid ?: return
        db.child("users").child(userId).child("stockList")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    stockList.clear()
                    for (child in snapshot.children) {
                        val item = child.getValue(ShoppingItem::class.java)
                        item?.id = child.key
                        item?.let { stockList.add(it) }
                    }
                    filteredList.clear()
                    filteredList.addAll(stockList)
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@StockActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun moveToShoppingList(item: ShoppingItem) {
        val userId = auth.currentUser?.uid ?: return
        item.id?.let { id ->
            db.child("users").child(userId).child("stockList").child(id)
                .removeValue()
                .addOnSuccessListener {
                    val key = db.child("users").child(userId).child("shoppingList").push().key
                    key?.let { db.child("users").child(userId).child("shoppingList").child(it).setValue(item) }
                    Toast.makeText(this, "${item.name} dipindah ke Daftar Belanja ✅", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun deleteItem(item: ShoppingItem) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Penghapusan")
            .setMessage("Apakah Anda yakin ingin menghapus '${item.name}' dari Stok Dapur?")
            .setPositiveButton("Hapus") { _, _ ->
                item.id?.let {
                    db.child("users").child(auth.currentUser!!.uid).child("stockList").child(it).removeValue()
                        .addOnSuccessListener { Toast.makeText(this, "${item.name} dihapus ❌", Toast.LENGTH_SHORT).show() }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
