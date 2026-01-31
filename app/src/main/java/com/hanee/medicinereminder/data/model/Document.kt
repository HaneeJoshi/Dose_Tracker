package com.hanee.medicinereminder.data.model

import java.io.Serializable

data class Document(
    val _id: String,
    val name: String,
    val fileUrl: String
) : Serializable
