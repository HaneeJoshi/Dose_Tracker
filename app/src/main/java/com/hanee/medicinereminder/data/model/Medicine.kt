package com.hanee.medicinereminder.data.model

import java.io.Serializable

data class Medicine(
    val _id: String? = null,
    val name: String,
    val type: String,
    val times: List<String>,   // 🔥 multiple times
    val dose: Int,
    val total: Int,
    val days: List<String>
) : Serializable

