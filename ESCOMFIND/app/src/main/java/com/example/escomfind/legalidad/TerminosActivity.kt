package com.example.escomfind.legalidad

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.escomfind.R
import io.noties.markwon.Markwon


class TerminosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.terminos_y_condiciones)
        val textView = findViewById<TextView>(R.id.txtTerminos)

        val markdown = """
**Última actualización:** 14 de mayo de 2026

Bienvenido(a) a la aplicación móvil para el reporte y consulta de objetos perdidos dentro de las instalaciones de la Escuela Superior de Cómputo (ESCOM) del Instituto Politécnico Nacional (IPN).

El uso de esta aplicación implica la aceptación total de los presentes Términos y Condiciones.

---

## 1. Objeto de la aplicación

La aplicación tiene como finalidad permitir a miembros de la comunidad ESCOM/IPN:

- Reportar objetos perdidos
- Consultar objetos encontrados
- Facilitar la recuperación de pertenencias dentro de las instalaciones

---

## 2. Requisitos para el uso

Para utilizar la aplicación, el usuario debe:

- Pertenecer a la comunidad del IPN/ESCOM
- Registrarse con datos reales y verificables
- Proporcionar correo institucional para su verificación
- Aceptar el Aviso de Privacidad y estos Términos y Condiciones

El uso de datos falsos o suplantación de identidad será motivo de suspensión permanente.

---

## 3. Registro y cuenta de usuario

El usuario es responsable de:

- Mantener la confidencialidad de su contraseña
- Toda actividad realizada desde su cuenta
- Notificar cualquier uso no autorizado

La aplicación no se hace responsable por el uso indebido de cuentas comprometidas por negligencia del usuario.

---

## 4. Publicaciones dentro de la aplicación

Las fotografías y descripciones que el usuario publique deben:

- Estar relacionadas exclusivamente con objetos perdidos o encontrados
- No contener contenido ofensivo, ilegal o inapropiado
- No vulnerar la privacidad de otras personas

La administración podrá eliminar cualquier publicación que incumpla estas reglas.

---

## 5. Uso indebido de la plataforma

Está prohibido:

- Usar la aplicación para fines distintos a los establecidos
- Publicar información falsa
- Intentar vulnerar la seguridad del sistema
- Acceder a cuentas ajenas
- Extraer información de otros usuarios

Cualquier intento de ataque o uso malicioso podrá derivar en bloqueo inmediato y reporte a las autoridades correspondientes del IPN.

---

## 6. Disponibilidad del servicio

La aplicación puede presentar interrupciones por mantenimiento, actualizaciones o fallas técnicas. No se garantiza disponibilidad continua.

---

## 7. Eliminación de cuentas

La administración podrá suspender o eliminar cuentas cuando:

- Se detecte uso indebido
- Se incumplan estos términos
- Se detecte suplantación de identidad

El usuario también puede solicitar la eliminación de su cuenta y datos personales conforme al Aviso de Privacidad.

---

## 8. Propiedad del contenido

Las fotografías y contenido publicados por el usuario siguen siendo de su propiedad, pero el usuario concede permiso a la aplicación para mostrarlos dentro de la plataforma con fines del servicio.

---

## 9. Responsabilidad

La aplicación actúa únicamente como medio de contacto entre usuarios. No se hace responsable por:

- Pérdida definitiva de objetos
- Interacciones fuera de la plataforma
- Información proporcionada por los usuarios

---

## 10. Modificaciones a los términos

Estos términos pueden actualizarse en cualquier momento. Se notificará a los usuarios cuando existan cambios relevantes.

---

## 11. Aceptación

El uso de la aplicación implica la aceptación total de estos Términos y Condiciones.
""".trimIndent()

        val markwon = Markwon.create(this)
        markwon.setMarkdown(textView, markdown)
    }
}