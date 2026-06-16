package com.example.escomfind.usuarioactivities

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.utilidades.ApiClient

import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody

import java.io.FileOutputStream
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes
import com.google.android.material.card.MaterialCardView

@Suppress("DEPRECATION")
class PublicarActivity : NavegacionActivity() {


    private lateinit var spEstado: Spinner
    private lateinit var spCategoria: Spinner
//    private lateinit var btnSeleccionarImagen: Button
    private lateinit var fechaEvento: EditText
    private lateinit var lugar: EditText
    private lateinit var descripcion: EditText
    private lateinit var btnPublicar: Button
    private lateinit var imgSeleccionada: ImageView

    private var imagenUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 100
    private val calendar = Calendar.getInstance()
    private lateinit var progressDialog: ProgressDialog // Declarar aquí para acceder desde todos los métodos
    // Para la camara
    private val REQUEST_TAKE_PHOTO = 200
    private var fotoUri: Uri? = null

    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@PublicarActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.crear_publicacion)
        setupNavigation()

        // Vincular vistas
        spEstado = findViewById(R.id.spEstado)

        val adapterEstado = ArrayAdapter.createFromResource(
            this,
            R.array.estado_publicacion,
            R.layout.spinner_item
        )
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
        btnPublicar = findViewById(R.id.Publicar)
        imgSeleccionada = findViewById(R.id.imgSeleccionada)


        val cardImagen = findViewById<MaterialCardView>(R.id.cardImagen)
        cardImagen.setOnClickListener {
            mostrarOpcionesImagen()
        }

        // Configurar el DatePicker
        configurarDatePicker()

        // Inicializar ProgressDialog
        progressDialog = ProgressDialog(this).apply {
            setMessage("Subiendo imagen...")
            setCancelable(false)
        }


        btnPublicar.setOnClickListener { subirPublicacion() }

        // Ocultar ImageView inicialmente
        imgSeleccionada.visibility = View.GONE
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

    private fun uriToFile(uri: Uri): File {

        val inputStream = contentResolver.openInputStream(uri)
        val file = File(cacheDir, "imagen_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return file
    }


    private fun configurarDatePicker() {
        fechaEvento.apply {
            inputType = InputType.TYPE_NULL
            isFocusable = false
            setOnClickListener { mostrarDatePicker() }

            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    mostrarDatePicker()
                }
            }
        }
    }

    private fun mostrarDatePicker() {
        // Detectar modo oscuro
        val isNightMode = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        val theme = if (isNightMode) R.style.DatePickerThemeDark
        else R.style.DatePickerTheme

        val datePicker = DatePickerDialog(
            this,
            theme, // <-- tema dinámico
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                fechaEvento.setText(sdf.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        val hoy = Calendar.getInstance().timeInMillis
        val tresMesesAtras = Calendar.getInstance().apply {
            add(Calendar.MONTH, -3)
        }.timeInMillis

        datePicker.datePicker.maxDate = hoy
        datePicker.datePicker.minDate = tresMesesAtras

        datePicker.setOnShowListener {
            val buttonColor = if (isNightMode) Color.WHITE else Color.BLACK

            datePicker.getButton(DatePickerDialog.BUTTON_POSITIVE).setTextColor(buttonColor)
            datePicker.getButton(DatePickerDialog.BUTTON_NEGATIVE).setTextColor(buttonColor)
        }

        datePicker.show()
    }


    private fun seleccionarImagen() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }

        try {
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo abrir el selector de imágenes", Toast.LENGTH_SHORT).show()
            Log.e("PublicarActivity", "Error al abrir selector: ${e.message}")
        }
    }

    private fun subirPublicacion() {

        val estado = spEstado.selectedItem?.toString() ?: ""
        val categoria = spCategoria.selectedItem?.toString() ?: ""
        val fecha_evento = fechaEvento.text.toString().trim()
        val lugarTexto = lugar.text.toString().trim()
        val descripcionTexto = descripcion.text.toString().trim()



        if (imagenUri == null) {
            Toast.makeText(this, "Selecciona una imagen", Toast.LENGTH_SHORT).show()
            return
        }

        if (fecha_evento.isEmpty() || lugarTexto.isEmpty() || descripcionTexto.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        progressDialog.setMessage("Subiendo publicación...")
        progressDialog.show()

        val imageFile = uriToFile(imagenUri!!)

        val requestFile =
            imageFile.asRequestBody("image/*".toMediaTypeOrNull())

        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("estado", estado)
            .addFormDataPart("categoria", categoria)
            .addFormDataPart("fecha_evento", fecha_evento)
            .addFormDataPart("lugar", lugarTexto)
            .addFormDataPart("descripcion", descripcionTexto)
            .addFormDataPart("imagen", imageFile.name, requestFile)
            .build()

        val request = Request.Builder()
            .url(ApiRoutes.crearPublicacion())
            .post(body)
            .build()


        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    progressDialog.dismiss()
                    Toast.makeText(applicationContext, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {

                runOnUiThread {

                    progressDialog.dismiss()

                    if (response.isSuccessful) {
                        Toast.makeText(applicationContext, "Publicación creada", Toast.LENGTH_SHORT).show()
                        resetearImagen()
                        finish()
                    } else {
                        Toast.makeText(applicationContext, "Error al publicar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return

        when (requestCode) {

            REQUEST_TAKE_PHOTO -> {
                fotoUri?.let { uri ->
                    imagenUri = uri   // IMPORTANTE
                    mostrarImagenEnImageView(uri)
                    Toast.makeText(this, "Foto tomada correctamente", Toast.LENGTH_SHORT).show()
                }
            }

            PICK_IMAGE_REQUEST -> {
                data?.data?.let { uri ->
                    imagenUri = uri



                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)

                    mostrarImagenEnImageView(uri)
                    Toast.makeText(this, "Imagen seleccionada correctamente", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    private fun mostrarImagenEnImageView(uri: Uri) {
        try {
            imgSeleccionada.visibility = View.VISIBLE


            /*
            Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(imgSeleccionada)
            */

            // Si no usas Glide, usa esto:
            imgSeleccionada.setImageURI(uri)

//            btnSeleccionarImagen.text = "Cambiar imagen"

        } catch (e: Exception) {
            Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show()
            Log.e("PublicarActivity", "Error al mostrar imagen: ${e.message}")
        }
    }


    private fun resetearImagen() {
        imgSeleccionada.visibility = View.GONE
        imgSeleccionada.setImageURI(null)
//        btnSeleccionarImagen.text = "Seleccionar imagen"
        imagenUri = null
    }



    // Método para limpiar recursos si es necesario
    override fun onDestroy() {
        super.onDestroy()
        // Cerrar el progressDialog si está mostrándose
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
    }
}



//listo