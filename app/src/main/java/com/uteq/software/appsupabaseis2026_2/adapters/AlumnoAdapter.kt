package com.uteq.software.appsupabaseis2026_2.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.uteq.software.appsupabaseis2026_2.R
import com.uteq.software.appsupabaseis2026_2.models.Alumno

class AlumnoAdapter(
    context: Context,
    var alumnos: ArrayList<Alumno>
) : ArrayAdapter<Alumno>(context, R.layout.item_alumno, alumnos) {

    private class ViewHolder(
        val txtNombre: TextView,
        val txtCorreo: TextView,
        val txtTelefono: TextView
    )

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_alumno, parent, false)
            viewHolder = ViewHolder(
                txtNombre = view.findViewById(R.id.txtNombre),
                txtCorreo = view.findViewById(R.id.txtCorreo),
                txtTelefono = view.findViewById(R.id.txtTelefono)
            )
            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        val alumno = getItem(position)
        viewHolder.txtNombre.text = alumno?.nombres ?: "Sin nombre"
        viewHolder.txtCorreo.text = alumno?.correo ?: "Sin correo"
        viewHolder.txtTelefono.text = alumno?.telefono ?: "Sin teléfono"

        return view
    }
}