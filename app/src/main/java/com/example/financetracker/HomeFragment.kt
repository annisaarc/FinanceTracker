package com.example.financetracker

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    // Deklarasi variabel
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var db: AppDatabase
    private lateinit var tvBalance: TextView
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 1. Inflate Layout
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2. Setup Database (Pakai requireContext() sebagai pengganti 'this')
        db = AppDatabase.getDatabase(requireContext())

        // 3. Kenalan dengan Komponen UI
        tvBalance = view.findViewById(R.id.tvBalance)
        recyclerView = view.findViewById(R.id.recyclerView)
        val btnAdd = view.findViewById<FloatingActionButton>(R.id.btnAdd)

        // 4. Setup List (RecyclerView)
        transactionAdapter = TransactionAdapter(emptyList()) { transaction ->
            // INI AKSI KALAU ITEM DIKLIK:
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            // Kita titipkan data ke Intent
            intent.putExtra("id", transaction.id)
            intent.putExtra("label", transaction.label)
            intent.putExtra("amount", transaction.amount)
            intent.putExtra("type", transaction.type)

            startActivity(intent)
        }

        recyclerView.adapter = transactionAdapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 5. Setup Fitur Geser Hapus (Swipe to Delete)
        setupSwipeToDelete()

        // 6. Setup Tombol Tambah
        btnAdd.setOnClickListener {
            // Pindah ke halaman Tambah Transaksi
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val transactions = db.transactionDao().getAll()
        transactionAdapter.setData(transactions)

        // Hitung Saldo
        val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        // Format Rupiah
        val indonesianLocale = Locale("id", "ID")
        val formatter = NumberFormat.getCurrencyInstance(indonesianLocale)
        formatter.maximumFractionDigits = 0
        tvBalance.text = formatter.format(balance)
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(r: RecyclerView, v: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Hapus Data
                val position = viewHolder.adapterPosition
                val transaction = transactionAdapter.getItem(position)

                db.transactionDao().delete(transaction)
                loadData() // Refresh

                Toast.makeText(requireContext(), "Transaksi Dihapus", Toast.LENGTH_SHORT).show()
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}