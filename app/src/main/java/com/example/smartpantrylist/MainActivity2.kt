package com.example.smartpantrylist

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpantrylist.adapters.PantryListAdapter
import com.example.smartpantrylist.models.PantryItem
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity2 : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PantryListAdapter

    private val shoppingList = mutableListOf<PantryItem>()
    private val filteredList = mutableListOf<PantryItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)
        setSupportActionBar(findViewById(R.id.toolbar))

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance().reference

        recyclerView = findViewById(R.id.recyclerViewShopping)
        adapter = PantryListAdapter(
            filteredList,
            onItemClick = { moveToStock(it) },
            onItemLongClick = { deleteItem(it) },
            onEditClick = { showEditDialog(it) } // tombol edit sekarang berfungsi
        )

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<FloatingActionButton>(R.id.fabAddItem).setOnClickListener { showAddItemDialog() }
        findViewById<FloatingActionButton>(R.id.fabStock).setOnClickListener {
            startActivity(Intent(this, StockActivity::class.java))
        }

        setupSearchBar()
        loadShoppingList()
    }

    private fun loadShoppingList() {
        val userId = auth.currentUser?.uid ?: return
        db.child("users").child(userId).child("shoppingList")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    shoppingList.clear()
                    for (child in snapshot.children) {
                        val item = child.getValue(PantryItem::class.java)
                        item?.let {
                            it.id = child.key
                            shoppingList.add(it)
                        }
                    }
                    filteredList.clear()
                    filteredList.addAll(shoppingList)
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupSearchBar() {
        val searchView = findViewById<SearchView>(R.id.searchViewShopping)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.lowercase() ?: ""
                filteredList.clear()
                if (query.isEmpty()) filteredList.addAll(shoppingList)
                else filteredList.addAll(shoppingList.filter { it.name.lowercase().contains(query) })
                adapter.notifyDataSetChanged()
                return true
            }
        })
    }

    private fun showAddItemDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val nameField = view.findViewById<EditText>(R.id.editItemName)
        val quantityField = view.findViewById<EditText>(R.id.editItemQuantity)
        val expiryField = view.findViewById<EditText>(R.id.editItemExpiry)

        AlertDialog.Builder(this)
            .setTitle("Tambah Item")
            .setView(view)
            .setPositiveButton("Tambah") { _, _ ->
                val name = nameField.text.toString().trim()
                val qty = quantityField.text.toString().toIntOrNull() ?: 0
                val expiry = expiryField.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Nama item harus diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val item = PantryItem(name = name, quantity = qty, expiry = expiry)
                val userId = auth.currentUser?.uid ?: return@setPositiveButton
                val key = db.child("users").child(userId).child("shoppingList").push().key
                key?.let {
                    item.id = it
                    db.child("users").child(userId).child("shoppingList").child(it).setValue(item)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditDialog(item: PantryItem) {
        val view = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val nameField = view.findViewById<EditText>(R.id.editItemName)
        val quantityField = view.findViewById<EditText>(R.id.editItemQuantity)
        val expiryField = view.findViewById<EditText>(R.id.editItemExpiry)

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

                val userId = auth.currentUser?.uid ?: return@setPositiveButton
                item.name = name
                item.quantity = qty
                item.expiry = expiry

                item.id?.let { key ->
                    db.child("users").child(userId).child("shoppingList").child(key).setValue(item)
                    Toast.makeText(this, "Item berhasil diperbarui ✅", Toast.LENGTH_SHORT).show()
                }


            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun moveToStock(item: PantryItem) {
        val userId = auth.currentUser?.uid ?: return
        db.child("users").child(userId).child("shoppingList")
            .orderByChild("name").equalTo(item.name)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (child in snapshot.children) {
                        child.ref.removeValue()
                        val key = db.child("users").child(userId).child("stockList").push().key
                        key?.let { db.child("users").child(userId).child("stockList").child(it).setValue(item) }
                    }
                    Toast.makeText(this@MainActivity2, "${item.name} dipindah ke Stok Dapur ✅", Toast.LENGTH_SHORT).show()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun deleteItem(item: PantryItem) {
        val userId = auth.currentUser?.uid ?: return
        AlertDialog.Builder(this)
            .setTitle("Hapus Item")
            .setMessage("Yakin ingin menghapus ${item.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                db.child("users").child(userId).child("shoppingList")
                    .orderByChild("name").equalTo(item.name)
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            for (child in snapshot.children) child.ref.removeValue()
                            Toast.makeText(this@MainActivity2, "${item.name} dihapus", Toast.LENGTH_SHORT).show()
                        }
                        override fun onCancelled(error: DatabaseError) {}
                    })
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
