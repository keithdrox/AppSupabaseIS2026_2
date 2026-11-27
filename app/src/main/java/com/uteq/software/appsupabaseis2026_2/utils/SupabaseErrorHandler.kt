package com.uteq.software.appsupabaseis2026_2.utils

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.jan.supabase.exceptions.RestException

object SupabaseErrorHandler {
    fun show(context: Context, e: RestException) {
        MaterialAlertDialogBuilder(context)
            .setTitle(e.error)
            .setMessage(e.description)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("Aceptar", null)
            .show()
    }

    fun show(context: Context, error: Throwable) {
        if (error is RestException) {
            show(context, error)
        } else {
            MaterialAlertDialogBuilder(context)
                .setTitle("Error de conexión")
                .setMessage(error.localizedMessage ?: "No se pudo completar la consulta.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }
}