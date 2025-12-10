package com.Huga.post8_139

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.Huga.post8_139.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.*

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {

    fun show() {

        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                context,
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d)
                    val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
                    dialogBinding.editTextRelease.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Buku")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { dialog, _ ->

                val title = dialogBinding.editTextTitleBook.text.toString()
                val desc = dialogBinding.editTextDeskripsiBook.text.toString()
                val releaseDate = dialogBinding.editTextRelease.text.toString()

                if (title.isEmpty() || releaseDate.isEmpty()) {
                    Toast.makeText(context, "Isi judul dan tanggal!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                saveData(title, desc, releaseDate)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveData(title: String, desc: String, releaseDate: String) {
        val id = booksRef.push().key
        val book = Book(title, desc, releaseDate)

        id?.let {
            booksRef.child(id).setValue(book)
                .addOnSuccessListener {
                    Toast.makeText(context, "Berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
