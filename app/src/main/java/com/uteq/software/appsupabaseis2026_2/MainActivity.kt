package com.uteq.software.appsupabaseis2026_2

import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.uteq.software.appsupabaseis2026_2.data.SupabaseManager
import com.uteq.software.appsupabaseis2026_2.models.Alumno
import com.uteq.software.appsupabaseis2026_2.models.Materia
import com.uteq.software.appsupabaseis2026_2.utils.SupabaseErrorHandler
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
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
                if (materias.isEmpty()) {
                    Toast.makeText(this@MainActivity, "No hay materias para este nivel", Toast.LENGTH_SHORT).show()
                } else {
                    selector.setSimpleItems(
                        materias.map { it.nombre.orEmpty() }.toTypedArray()
                    )
                }
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@MainActivity, e)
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
                        "telefono" to it.telefono.orEmpty(),
                        "foto" to it.foto.orEmpty(),
                        "paralelo" to it.paralelo.orEmpty()
                    )
                }
                val adapter = SimpleAdapter(
                    this@MainActivity, datos, R.layout.item_alumno,
                    arrayOf("nombres", "correo", "telefono", "paralelo", "foto"),
                    intArrayOf(R.id.txtNombre, R.id.txtCorreo, R.id.txtTelefono, R.id.txtParalelo, R.id.imgFoto)
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        R.id.txtNombre -> {
                            val textView = view as? TextView ?: return@ViewBinder false
                            val raw = data?.toString().orEmpty()
                            textView.text = raw.lowercase().split(" ").joinToString(" ") { word ->
                                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                            }
                            true
                        }
                        R.id.imgFoto -> {
                            val imageView = view as? ImageView ?: return@ViewBinder false
                            val url = (data as? String)?.trim()
                            if (!url.isNullOrEmpty()) {
                                imageView.load(url) {
                                    placeholder(android.R.drawable.ic_menu_camera)
                                    error(android.R.drawable.ic_menu_camera)
                                    crossfade(true)
                                }
                            } else {
                                imageView.setImageResource(android.R.drawable.ic_menu_camera)
                            }
                            true
                        }
                        R.id.txtParalelo -> {
                            val textView = view as? TextView ?: return@ViewBinder false
                            textView.text = data?.toString().orEmpty()
                            true
                        }
                        else -> false
                    }
                }
                findViewById<ListView>(R.id.lvAlumnos).adapter = adapter
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@MainActivity, e)
            }
        }
    }
}