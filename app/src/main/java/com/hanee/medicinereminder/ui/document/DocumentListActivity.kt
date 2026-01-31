package com.hanee.medicinereminder.ui.document

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hanee.medicinereminder.data.model.Document
import com.hanee.medicinereminder.databinding.ActivityDocumentListBinding
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.prefs.AuthManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
class DocumentListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDocumentListBinding
    private val documents = mutableListOf<Document>()
    private lateinit var adapter: DocumentAdapter

    private fun fetchDocuments() {
        val authManager = AuthManager(this)
        val token = authManager.getToken() ?: return

        lifecycleScope.launch {
            val response =
                RetrofitInstance.api.getDocuments("Bearer $token")

            if (response.isSuccessful) {
                documents.clear()
                documents.addAll(response.body()!!)
                adapter.notifyDataSetChanged()
            }
        }
    }




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDocumentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = DocumentAdapter(documents)
        binding.rvDocuments.layoutManager = LinearLayoutManager(this)
        binding.rvDocuments.adapter = adapter

        fetchDocuments()

        binding.btnAddDocument.setOnClickListener {
            startActivity(Intent(this, AddDocumentActivity::class.java))
        }
    }

}
