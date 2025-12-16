package com.example.financetracker

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class AddTransactionActivity : AppCompatActivity() {

    private var transactionId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        val etLabel = findViewById<TextInputEditText>(R.id.etLabel)
        val etAmount = findViewById<TextInputEditText>(R.id.etAmount)
        val rbIncome = findViewById<RadioButton>(R.id.rbIncome)
        val rbExpense = findViewById<RadioButton>(R.id.rbExpense)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val tvTitle = findViewById<TextView>(0)

        if (intent.hasExtra("id")) {
            // Berarti ini Edit! Ambil datanya
            transactionId = intent.getIntExtra("id", 0)
            val label = intent.getStringExtra("label")
            val amount = intent.getDoubleExtra("amount", 0.0)
            val type = intent.getStringExtra("type")

            // Isi form dengan data lama
            etLabel.setText(label)
            etAmount.setText(amount.toLong().toString())

            if (type == "INCOME") rbIncome.isChecked = true
            else rbExpense.isChecked = true

            btnSave.text = "Update Data"
        }

        // --- LOGIKA SAVE ---
        btnSave.setOnClickListener {
            val label = etLabel.text.toString()
            val amountStr = etAmount.text.toString()

            if (label.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Mohon isi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDouble()
            val type = if (rbIncome.isChecked) "INCOME" else "EXPENSE"
            val db = AppDatabase.getDatabase(this)

            // Cek ID
            if (transactionId == 0) {
                // ID 0 = Data Baru (Insert)
                val newTransaction = Transaction(label = label, amount = amount, type = type)
                db.transactionDao().insertAll(newTransaction)
            } else {
                // ID > 0 = Data Lama (Update)
                val updateTransaction = Transaction(transactionId, label, amount, type)
                db.transactionDao().update(updateTransaction)
            }

            finish() // Tutup halaman
        }
    }
}