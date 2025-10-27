package com.example.perfilesfamiliares

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.perfilesfamiliares.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private lateinit var profileAdapter: ProfileAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadProfiles()

        binding.fabAddProfile.setOnClickListener {
            showAddProfileDialog()
        }
    }

    private fun setupRecyclerView() {
        profileAdapter = ProfileAdapter()
        binding.recyclerViewProfiles.apply {
            adapter = profileAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun loadProfiles() {
        val userId = auth.currentUser?.uid ?: return

        // Escucha cambios en tiempo real en la colección de perfiles del usuario
        db.collection("users").document(userId).collection("child_profiles")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Error al cargar perfiles", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val profiles = snapshots?.toObjects(ChildProfile::class.java) ?: emptyList()
                profileAdapter.updateProfiles(profiles)
            }
    }

    private fun showAddProfileDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_profile, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.editTextName)
        val ageEditText = dialogView.findViewById<EditText>(R.id.editTextAge)

        AlertDialog.Builder(this)
            .setTitle("Añadir Perfil")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val age = ageEditText.text.toString().toIntOrNull()

                if (name.isNotEmpty() && age != null) {
                    saveProfile(ChildProfile(name = name, age = age))
                } else {
                    Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun saveProfile(profile: ChildProfile) {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).collection("child_profiles")
            .add(profile)
            .addOnSuccessListener {
                Toast.makeText(this, "Perfil guardado", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
