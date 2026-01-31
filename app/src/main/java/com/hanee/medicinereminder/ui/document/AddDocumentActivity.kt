package com.hanee.medicinereminder.ui.document

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.hanee.medicinereminder.data.model.Document
import com.hanee.medicinereminder.databinding.ActivityAddDocumentBinding
import android.provider.OpenableColumns
import com.hanee.medicinereminder.data.api.ApiService
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.prefs.AuthManager
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import com.hanee.medicinereminder.utils.uriToMultipart


class AddDocumentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddDocumentBinding
    private var selectedUri: Uri? = null

    private val picker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                selectedUri = it
                contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                binding.tvFileName.text = getFileName(it)
            }
        }

    private fun uploadDocumentToBackend(uri: Uri) {
        val authManager = AuthManager(this)
        val token = authManager.getToken() ?: return

        val nameBody = okhttp3.RequestBody.create(
            "text/plain".toMediaTypeOrNull(),
            binding.tvFileName.text.toString()
        )

        val filePart = uriToMultipart(this, uri)

        lifecycleScope.launch {
            val response = RetrofitInstance.api.uploadDocument(
                "Bearer $token",
                nameBody,
                filePart
            )

            if (response.isSuccessful) {
                finish() // go back to list
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDocumentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnChoose.setOnClickListener {
            picker.launch(arrayOf("*/*"))
        }

        binding.btnSave.setOnClickListener {
            selectedUri?.let { uri ->
                uploadDocumentToBackend(uri)
            }
        }

    }

    private fun getFileName(uri: Uri): String {
        var name = "Document"
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst()) name = it.getString(index)
        }
        return name
    }
}
