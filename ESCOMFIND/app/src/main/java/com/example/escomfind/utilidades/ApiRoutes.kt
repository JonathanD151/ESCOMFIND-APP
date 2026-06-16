package com.example.escomfind.utilidades
import com.example.escomfind.BuildConfig
import com.example.escomfind.BuildConfig.BASE_URL

object ApiRoutes {

    ///BuildConfig definido en build.gradle.kts
    private const val BASE = BuildConfig.BASE_URL

    fun login(): String =
        "${BASE}login"

    fun refresh()  = "${BASE}auth/refresh"

    fun registro(): String =
        "${BASE}registro"

    fun todasLasPublicaciones() =
        "${BASE}publicaciones"

    fun crearPublicacion() =
        "${BASE}publicacion"

    fun detallePublicacion(idPublicacion: Int) =
        "${BASE}publicacion/$idPublicacion"

    fun buscarUsuarios(texto: String): String {
        return "${BASE_URL}usuarios?q=$texto"
    }

    fun editarPublicacion(idPublicacion: Int) =
        "${BASE}publicacion/$idPublicacion"   // MISMO endpoint (PUT)

    fun misPublicaciones() = "${BASE}mis-publicaciones"

    // 💬 Comentarios
    fun comentariosDePublicacion(idPublicacion: Int) =
        "${BASE}comentarios/publicacion/$idPublicacion"

    fun crearComentario() =
        "${BASE}comentarios/crear"

    // 🖼️ Imágenes LOCAL
//    fun imagen(nombreImagen: String) =
//        "${BASE}uploads/$nombreImagen"

    fun imagen(value: String) = if (value.startsWith("http"))
        value
    else
        "https://res.cloudinary.com/dtpdsuskn/image/upload/$value" // Cloudinary


    fun perfil() = "${BASE}perfil"


    fun contarComentarios(idPublicacion: Int) =
        "${BASE}comentarios/contar/$idPublicacion"

    fun eliminarComentario(id: Int) = "${BASE}comentarios/$id"

    fun desactivarCuenta() = "${BASE}desactivar"

    fun reactivarCuenta() = "${BASE}reactivar"
}