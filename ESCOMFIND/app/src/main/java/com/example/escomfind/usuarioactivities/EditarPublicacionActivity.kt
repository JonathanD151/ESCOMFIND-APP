package com.example.escomfind.usuarioactivities

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.utilidades.ApiClient
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes
import com.google.android.material.card.MaterialCardView
import java.io.File
import android.graphics.drawable.Drawable
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import org.json.JSONArray


class EditarPublicacionActivity : NavegacionActivity()  {

    private val client by lazy {
        ApiClient.get(this) {
            // Este bloque es el onSessionExpired
            runOnUiThread {
                val intent = Intent(this@EditarPublicacionActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
    private var idPublicacion = 0
    private var imagenUri: Uri? = null

    private lateinit var spEstado: Spinner
    private lateinit var spCategoria: Spinner
    private lateinit var fechaEvento: EditText
    private lateinit var lugar: EditText
    private lateinit var descripcion: EditText
    private lateinit var imgSeleccionada: ImageView
    private lateinit var reclamo: AutoCompleteTextView

    private lateinit var publicar: Button
    private var fotoUri: Uri? = null
    private val REQUEST_TAKE_PHOTO = 200
    private val handler = android.os.Handler(Looper.getMainLooper())
    private var runnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editar_publicacion)
        setupNavigation()

        idPublicacion = intent.getIntExtra("idpublicacion", 0)

        spEstado = findViewById(R.id.spEstado)

        val adapterEstado = ArrayAdapter.createFromResource(
            this,
            R.array.estado_publicacioneditar,
            R.layout.spinner_item
        )

        reclamo = findViewById(R.id.reclamo)

        reclamo.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                runnable?.let {
                    handler.removeCallbacks(it)
                }

                runnable = Runnable {

                    val texto = s.toString()

                    if (texto.length >= 2) {
                        buscarUsuarios(texto)
                    }
                }

                handler.postDelayed(runnable!!, 300)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        adapterEstado.setDropDownViewResource(R.layout.spinner_item)
        spEstado.adapter = adapterEstado


        spCategoria = findViewById(R.id.spCategoria)
        val adapterCategoria = ArrayAdapter.createFromResource(
            this,
            R.array.categorias_objetos, // reemplaza con tu array
            R.layout.spinner_item
        )
        adapterEstado.setDropDownViewResource(R.layout.spinner_dropdown_item)
        adapterCategoria.setDropDownViewResource(R.layout.spinner_dropdown_item)

        spCategoria.adapter = adapterCategoria



        fechaEvento = findViewById(R.id.fechaEvento)
        lugar = findViewById(R.id.lugar)
        descripcion = findViewById(R.id.descripcion)
        imgSeleccionada = findViewById(R.id.imgSeleccionada)
        publicar = findViewById(R.id.Publicar)

        val cardImagen = findViewById<MaterialCardView>(R.id.cardImagen)
        cardImagen.setOnClickListener {
            mostrarOpcionesImagen()
        }

        cargarDatos()



        publicar.setOnClickListener {
            actualizarPublicacion()
        }
    }

    private fun cargarDatos() {

        val url = ApiRoutes.detallePublicacion(idPublicacion)
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}

            override fun onResponse(call: Call, response: Response) {

                val body = response.body?.string() ?: return
                val obj = JSONObject(body).getJSONObject("publicacion")

                runOnUiThread {

                    setSpinnerValue(spEstado, obj.getString("estado"))
                    setSpinnerValue(spCategoria, obj.getString("categoria"))

                    fechaEvento.setText(obj.getString("fecha_evento"))
                    lugar.setText(obj.getString("lugar"))
                    descripcion.setText(obj.getString("descripcion"))
                    reclamo.setText(obj.getString("reclamado_por"))

                    val nombreImagen = obj.getString("imagen")
                    val urlImagen = ApiRoutes.imagen(nombreImagen)

                    Glide.with(this@EditarPublicacionActivity)
                        .load(urlImagen)
                        .listener(object : RequestListener<Drawable> {
                            override fun onResourceReady(
                                resource: Drawable, model: Any, target: Target<Drawable>?,
                                dataSource: DataSource, isFirstResource: Boolean
                            ): Boolean {
                                findViewById<LinearLayout>(R.id.layoutIconoImagen).visibility = View.GONE
                                return false
                            }
                            override fun onLoadFailed(
                                e: GlideException?, model: Any?,
                                target: Target<Drawable>, isFirstResource: Boolean
                            ): Boolean = false
                        })
                        .into(imgSeleccionada)
                }
            }
        })
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 500 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            abrirCamara()
        } else {
            Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pedirPermisoCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                500
            )
        } else {
            abrirCamara()
        }
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        if (intent.resolveActivity(packageManager) != null) {

            val archivoFoto = File.createTempFile(
                "foto_${System.currentTimeMillis()}",
                ".jpg",
                externalCacheDir
            )

            fotoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                archivoFoto
            )

            intent.putExtra(MediaStore.EXTRA_OUTPUT, fotoUri)
            startActivityForResult(intent, REQUEST_TAKE_PHOTO)
        }
    }

    private fun mostrarOpcionesImagen() {
        val opciones = arrayOf("Tomar foto", "Elegir de galería")

        AlertDialog.Builder(this)
            .setTitle("Agregar imagen")
            .setItems(opciones) { _, which ->
                when (which) {
                    0 -> pedirPermisoCamara()
                    1 -> seleccionarImagen()
                }
            }
            .show()
    }

    private fun setSpinnerValue(spinner: Spinner, value: String) {
        val adapter = spinner.adapter
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString() == value) {
                spinner.setSelection(i)
                break
            }
        }
    }

    private fun buscarUsuarios(texto: String) {

        val url = ApiRoutes.buscarUsuarios(texto)

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {

            }

            override fun onResponse(call: Call, response: Response) {

                val body = response.body?.string() ?: return

                val jsonArray = JSONArray(body)

                val nombres = mutableListOf<String>()

                for (i in 0 until jsonArray.length()) {

                    val usuario = jsonArray.getJSONObject(i)

                    val nombre =
                        usuario.getString("nombre")

                    val apellidoP =
                        usuario.getString("apellido_paterno")

                    val username =
                        usuario.getString("username")

                    nombres.add(
                        "$nombre $apellidoP (@$username)"
                    )
                }

                runOnUiThread {

                    val adapter = ArrayAdapter(
                        this@EditarPublicacionActivity,
                        android.R.layout.simple_dropdown_item_1line,
                        nombres
                    )

                    reclamo.setAdapter(adapter)
                    reclamo.showDropDown()
                }
            }
        })
    }

    private fun seleccionarImagen() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, 1)
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == RESULT_OK) {
            imagenUri = data?.data
            imgSeleccionada.setImageURI(imagenUri)
            findViewById<LinearLayout>(R.id.layoutIconoImagen).visibility = View.GONE
        }

        if (requestCode == REQUEST_TAKE_PHOTO && resultCode == RESULT_OK) {
            imagenUri = fotoUri
            imgSeleccionada.setImageURI(fotoUri)
            findViewById<LinearLayout>(R.id.layoutIconoImagen).visibility = View.GONE
        }
    }

    private fun actualizarPublicacion() {

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)

        builder.addFormDataPart("estado", spEstado.selectedItem.toString())
        builder.addFormDataPart("categoria", spCategoria.selectedItem.toString())
        builder.addFormDataPart("fecha_evento", fechaEvento.text.toString())
        builder.addFormDataPart("lugar", lugar.text.toString())
        builder.addFormDataPart("descripcion", descripcion.text.toString())
        builder.addFormDataPart("reclamado_por", reclamo.text.toString())

        if (imagenUri != null) {
            val inputStream = contentResolver.openInputStream(imagenUri!!)
            val bytes = inputStream!!.readBytes()

            builder.addFormDataPart(
                "imagen",
                "imagen.jpg",
                bytes.toRequestBody("image/*".toMediaType())
            )
        }

        val request = Request.Builder()
            .url(ApiRoutes.editarPublicacion(idPublicacion))
            .put(builder.build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    Toast.makeText(
                        this@EditarPublicacionActivity,
                        "Publicación actualizada",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        })
    }
}

data class Usuario(
    val idusuario: Int,
    val username: String,
    val nombre: String,
    val apellido_paterno: String,
    val apellido_materno: String
)