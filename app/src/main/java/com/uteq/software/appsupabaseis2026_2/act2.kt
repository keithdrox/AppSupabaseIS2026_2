package com.uteq.software.appsupabaseis2026_2

import android.os.Bundle
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.uteq.software.appsupabaseis2026_2.data.SupabaseManager
import com.uteq.software.appsupabaseis2026_2.models.Alumno
import com.uteq.software.appsupabaseis2026_2.models.Materia
import com.uteq.software.appsupabaseis2026_2.utils.SupabaseErrorHandler
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class act2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_act2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val listaNiveles = findViewById<MaterialAutoCompleteTextView>(R.id.listaNiveles)
        listaNiveles.setOnItemClickListener { _, _, position, _ ->
            cargarMaterias(position + 1)
        }

        val lvAlumnos = findViewById<ListView>(R.id.lvAlumnos)
        val header = layoutInflater.inflate(R.layout.ly_header, lvAlumnos, false)
        lvAlumnos.addHeaderView(header, null, false)
        lvAlumnos.setOnItemClickListener { parent, _, position, _ ->
            val alumno = parent.getItemAtPosition(position) as? Map<*, *>
                ?: return@setOnItemClickListener
            Toast.makeText(
                this, "Item seleccionado: ${alumno["nombres"]}",
                Toast.LENGTH_SHORT
            ).show()
        }
        cargarAlumnos()
    }

    private fun cargarMaterias(nivel: Int) {
        lifecycleScope.launch {
            val selector = findViewById<MaterialAutoCompleteTextView>(
                R.id.listaMaterias
            )
            selector.setText("")
            selector.setSimpleItems(emptyArray<String>())
            try {
                val materias = SupabaseManager.client.from("materias")
                    .select {
                        filter { eq("nivel", nivel) }
                        order("nombre", Order.ASCENDING)
                    }
                    .decodeList<Materia>()
                selector.setSimpleItems(
                    materias.map { it.nombre.orEmpty() }.toTypedArray()
                )
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@act2, e)
            }
        }
    }

    private fun cargarAlumnos() {
        lifecycleScope.launch {
            try {
                val alumnos = SupabaseManager.client.from("alumnos")
                    .select { order("nombres", Order.ASCENDING) }
                    .decodeList<Alumno>()
                val datos = alumnos.map {
                    mapOf(
                        "id" to it.id,
                        "nombres" to it.nombres.orEmpty(),
                        "correo" to it.correo.orEmpty(),
                        "telefono" to it.telefono.orEmpty()
                    )
                }
                findViewById<ListView>(R.id.lvAlumnos).adapter = SimpleAdapter(
                    this@act2, datos, R.layout.item_alumno,
                    arrayOf("nombres", "correo", "telefono"),
                    intArrayOf(R.id.txtNombre, R.id.txtCorreo, R.id.txtTelefono)
                )
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@act2, e)
            }
        }
    }
}