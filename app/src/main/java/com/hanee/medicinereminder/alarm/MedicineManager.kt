package com.hanee.medicinereminder.alarm

import android.content.Context
import com.hanee.medicinereminder.data.api.RetrofitInstance
import com.hanee.medicinereminder.data.prefs.AuthManager
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

object MedicineManager {

    fun markTaken(context: Context, medicineId: String) {
        val token = AuthManager(context).getToken() ?: return

        GlobalScope.launch {
            try {
                RetrofitInstance.api.reduceMedicine(
                    "Bearer $token",
                    medicineId
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
