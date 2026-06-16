package com.example.escomfind.legalidad

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.escomfind.R
import io.noties.markwon.Markwon

class PrivacidadActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.privacidad)

        val textView = findViewById<TextView>(R.id.txtPrivacidad)

        val markdown = """
# Aviso de Privacidad

ESCOMFIND, con domicilio en la Ciudad de México, Mexico, es responsable del uso y protección de los datos personales que recaba de sus usuarios, de conformidad con la Ley Federal de Protección de Datos Personales en Posesión de los Particulares.

---

## Datos personales que se recaban

Para el uso de la aplicación, se recaban los siguientes datos personales proporcionados directamente por el usuario:

- Nombre
- Apellido paterno y apellido materno
- Nombre de usuario
- Correo electrónico institucional
- Fotografías subidas por el usuario dentro de la aplicación
- Información asociada a las publicaciones realizadas

Estos datos permiten verificar que el usuario pertenece al Instituto Politécnico Nacional y a la Escuela Superior de Cómputo (ESCOM).

---

## Finalidad del tratamiento de los datos

Los datos personales recabados serán utilizados exclusivamente para:

- Verificar la identidad del usuario y su pertenencia al IPN/ESCOM
- Crear y administrar la cuenta del usuario dentro de la aplicación
- Permitir la publicación de reportes de objetos perdidos
- Mostrar información asociada a dichas publicaciones
- Mantener la seguridad y correcto funcionamiento de la plataforma

---

## Protección de la información

La aplicación implementa medidas de seguridad técnicas y administrativas para proteger los datos personales.

- Las contraseñas se almacenan de forma cifrada.
- El acceso a la base de datos está restringido únicamente al administrador del sistema.
- Las imágenes y datos personales no son compartidos con terceros.
- La información se utiliza únicamente para los fines descritos en este aviso.

---

## Derechos ARCO

El usuario tiene derecho a ejercer en cualquier momento sus derechos ARCO:

- Acceder a sus datos personales
- Rectificar sus datos cuando sean inexactos
- Cancelar sus datos cuando considere que no se requieren para las finalidades señaladas
- Oponerse al uso de sus datos para fines específicos

---

## Transferencia de datos

La aplicación no comparte, vende ni transfiere los datos personales a terceros.

---

## Cambios al aviso de privacidad

Cualquier cambio a este aviso de privacidad será notificado dentro de la aplicación.
""".trimIndent()

        val markwon = Markwon.create(this)
        markwon.setMarkdown(textView, markdown)
    }
}