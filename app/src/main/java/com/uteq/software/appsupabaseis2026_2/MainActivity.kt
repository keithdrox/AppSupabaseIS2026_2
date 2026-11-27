package com.uteq.software.appsupabaseis2026_2

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.uteq.software.appsupabaseis2026_2.adapters.AlumnoAdapter
import com.uteq.software.appsupabaseis2026_2.data.SupabaseManager
import com.uteq.software.appsupabaseis2026_2.models.Alumno
import com.uteq.software.appsupabaseis2026_2.models.Materia
import com.uteq.software.appsupabaseis2026_2.utils.SupabaseErrorHandler
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var listaNiveles: AutoCompleteTextView
    private lateinit var actvmaterias: AutoCompleteTextView
    private lateinit var lvAlumnos: ListView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listaNiveles = findViewById(R.id.listaNiveles)
        actvmaterias = findViewById(R.id.actvmaterias)
        lvAlumnos = findViewById(R.id.lvAlumnos)
        progressBar = findViewById(R.id.progressBar)

        configurarSelectorNiveles()
        configurarListViewAlumnos()
    }

    private fun configurarSelectorNiveles() {
        val nivelesArray = resources.getStringArray(R.array.niveles)
        val adapterNiveles = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            nivelesArray
        )
        listaNiveles.setAdapter(adapterNiveles)

        listaNiveles.setOnItemClickListener { parent, _, position, _ ->
            val selectedItem = parent.getItemAtPosition(position).toString()
            Log.d("SUPABASE_MATERIAS", "Nivel seleccionado posición: $position ($selectedItem, nivel BD: ${position + 1})")
            Toast.makeText(this, "Seleccionaste: $selectedItem", Toast.LENGTH_SHORT).show()

            actvmaterias.setText("", false)
            actvmaterias.setAdapter(null)

            val listaNombresMaterias = ArrayList<String>()

            lifecycleScope.launch {
                try {
                    val materias = SupabaseManager.client
                        .from("materias")
                        .select {
                            filter {
                                eq("nivel", position + 1)
                            }
                            order("nombre", Order.ASCENDING)
                        }
                        .decodeList<Materia>()

                    Log.d("SUPABASE_MATERIAS", "Materias recibidas para nivel ${position + 1}: ${materias.size}")
                    listaNombresMaterias.addAll(materias.mapNotNull { it.nombre })
                } catch (e: RestException) {
                    Log.e("SUPABASE_MATERIAS", "RestException al consultar materias", e)
                    SupabaseErrorHandler.show(this@MainActivity, e)
                    listaNombresMaterias.clear()
                } catch (e: Exception) {
                    Log.e("SUPABASE_MATERIAS", "Exception al consultar materias", e)
                    SupabaseErrorHandler.show(this@MainActivity, e)
                } finally {
                    val adapterMaterias = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        listaNombresMaterias
                    )
                    actvmaterias.setAdapter(adapterMaterias)

                    if (listaNombresMaterias.isEmpty()) {
                        Toast.makeText(this@MainActivity, "Sin materias para este nivel", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun configurarListViewAlumnos() {
        val header = layoutInflater.inflate(R.layout.ly_header, lvAlumnos, false)
        lvAlumnos.addHeaderView(header)

        var lstAlumnos = ArrayList<Alumno>()
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val alumnos = SupabaseManager.client
                    .from("alumnos")
                    .select {
                        order("nombres", Order.ASCENDING)
                    }
                    .decodeList<Alumno>()

                lstAlumnos = ArrayList(alumnos)
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@MainActivity, e)
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@MainActivity, e)
            } finally {
                val adapter = AlumnoAdapter(this@MainActivity, lstAlumnos)
                lvAlumnos.adapter = adapter
                progressBar.visibility = View.GONE
            }
        }

        lvAlumnos.setOnItemClickListener { parent, _, position, _ ->
            val alumno = parent.getItemAtPosition(position) as? Alumno ?: return@setOnItemClickListener
            Toast.makeText(this@MainActivity, "Item Seleccionado ${alumno.nombres}", Toast.LENGTH_SHORT).show()
        }
    }
}