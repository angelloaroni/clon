package com.example.epsprograma.data.api

import android.content.Context
import android.util.Log
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer

class AuthInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val builder = originalRequest.newBuilder()

        // 1. JWT Token
        val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        prefs.getString("jwt_token", null)?.let {
            builder.header("Authorization", "Bearer $it")
        }

        // 2. Cifrado de envío (Request)
        var request = builder.build()
        if (request.method == "POST" || request.method == "PUT") {
            request.body?.let { body ->
                val buffer = Buffer()
                body.writeTo(buffer)
                val bodyString = buffer.readUtf8()
                
                // Cifrar solo si es JSON plano
                if (bodyString.startsWith("{") || bodyString.startsWith("[")) {
                    try {
                        val encrypted = EncryptionUtil.cifrarDatos(bodyString)
                        Log.d("AuthInterceptor", "Petición cifrada enviada: $encrypted")
                        request = request.newBuilder()
                            .post(encrypted.toRequestBody("text/plain".toMediaType()))
                            .header("Content-Type", "text/plain")
                            .build()
                    } catch (e: Exception) {
                        Log.e("AuthInterceptor", "Error cifrando request: ${e.message}")
                    }
                }
            }
        }

        // 3. Header para solicitar respuesta cifrada
        request = request.newBuilder().addHeader("Accept-Encryption", "true").build()
        
        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            throw e
        }

        // 4. Descifrado de respuesta (Response)
        val isEncrypted = response.header("x-encrypted") == "true"
        if (isEncrypted) {
            val responseBody = response.body
            val encryptedContent = responseBody?.string() // Consumimos el stream
            
            if (!encryptedContent.isNullOrBlank()) {
                Log.d("AuthInterceptor", "Dato cifrado recibido: $encryptedContent")
                try {
                    val decrypted = EncryptionUtil.descifrarDatos(encryptedContent)
                    Log.d("AuthInterceptor", "Dato descifrado con éxito: $decrypted")
                    val contentType = responseBody.contentType()
                    return response.newBuilder()
                        .body(decrypted.toResponseBody(contentType))
                        .build()
                } catch (e: Exception) {
                    Log.e("AuthInterceptor", "FALLO DESCIFRADO: ${e.message}. Devolviendo body original para debug.")
                    // Devolvemos el body original para evitar el error "closed"
                    val fallbackBody = encryptedContent.toResponseBody(responseBody.contentType())
                    return response.newBuilder().body(fallbackBody).build()
                }
            }
        }

        return response
    }
}