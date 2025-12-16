package com.example.financetracker

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol Hapus Semua
        val btnDeleteAll = view.findViewById<LinearLayout>(R.id.btnDeleteAll)

        btnDeleteAll.setOnClickListener {
            showConfirmationDialog()
        }
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Semua Data?")
            .setMessage("Tindakan ini tidak bisa dibatalkan. Semua riwayat transaksi akan hilang.")
            .setPositiveButton("Hapus") { dialog, _ ->
                // Eksekusi Hapus
                val db = AppDatabase.getDatabase(requireContext())
                db.transactionDao().nukeTable()

                Toast.makeText(requireContext(), "Data berhasil direset!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}