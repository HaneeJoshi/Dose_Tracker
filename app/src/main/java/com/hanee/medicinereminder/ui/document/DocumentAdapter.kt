package com.hanee.medicinereminder.ui.document

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hanee.medicinereminder.data.model.Document
import com.hanee.medicinereminder.databinding.ItemDocumentBinding

class DocumentAdapter(
    private val list: List<Document>
) : RecyclerView.Adapter<DocumentAdapter.Holder>() {

    inner class Holder(val binding: ItemDocumentBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ItemDocumentBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val doc = list[position]
        holder.binding.tvDocName.text = doc.name

        holder.binding.root.setOnClickListener {
            val fullUrl = "http://YOUR_IP:5001/${doc.fileUrl}"

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))

            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = list.size
}
