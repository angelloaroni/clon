# 🔐 Autenticación JWT + 🔒 Cifrado de Datos - Backend EPS

## Descripción General

El backend ahora implementa **autenticación con JWT** para proteger todos los endpoints de datos sensibles, además de **cifrado de datos** para proteger la información en tránsito entre el backend y la aplicación móvil.

---

## 🔒 Cifrado de Datos

### ¿Cómo funciona?

1. **Peticiones entrantes**: La app puede enviar datos cifrados, el backend los descifra automáticamente
2. **Respuestas salientes**: El backend puede cifrar las respuestas si la app lo solicita
3. **Cifrado**: AES-256-CBC con clave de 32 bytes
4. **IV**: Se genera aleatoriamente por cada cifrado

### Configuración

En tu archivo `.env`, agrega:

```env
ENCRYPTION_KEY=tu-clave-de-cifrado-de-32-caracteres-cambiar-en-produccion
```

**Generar clave segura:**
```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

---

## 📱 Uso desde la App (Android/Retrofit)

### 1. **Enviar Datos Cifrados**

```java
// Cifrar datos antes de enviar
String datosOriginales = "{\"nombreUsuario\":\"Juan Pérez\",\"contrasena\":\"123456\"}";
String datosCifrados = cifrarDatos(datosOriginales);

// Enviar como texto plano
RequestBody body = RequestBody.create(datosCifrados, MediaType.get("text/plain"));
```

### 2. **Solicitar Respuestas Cifradas**

```java
// Agregar header para solicitar cifrado
Request request = new Request.Builder()
    .url("http://tu-ip:5000/api/fichas")
    .addHeader("Authorization", "Bearer " + token)
    .addHeader("Accept-Encryption", "true")  // 🔑 Solicitar cifrado
    .build();
```

### 3. **Descifrar Respuestas**

```java
// Si la respuesta viene cifrada, descifrarla
if (response.header("x-encrypted") != null) {
    String respuestaCifrada = response.body().string();
    String respuestaOriginal = descifrarDatos(respuestaCifrada);
    // Parsear JSON normalmente
}
```

---

## 🔧 Funciones de Cifrado (Java/Kotlin)

```java
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

public class EncryptionUtil {
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_SPEC = "AES";
    private static final int IV_LENGTH = 16;

    // Tu clave de 32 caracteres
    private static final String ENCRYPTION_KEY = "tu-clave-de-32-caracteres-hex";

    public static String cifrarDatos(String data) throws Exception {
        byte[] keyBytes = hexStringToByteArray(ENCRYPTION_KEY);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, KEY_SPEC);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        byte[] iv = new byte[IV_LENGTH];
        new java.security.SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        byte[] encrypted = cipher.doFinal(data.getBytes("UTF-8"));

        // Combinar IV + datos cifrados
        byte[] combined = new byte[IV_LENGTH + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
        System.arraycopy(encrypted, 0, combined, IV_LENGTH, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    public static String descifrarDatos(String encryptedData) throws Exception {
        byte[] keyBytes = hexStringToByteArray(ENCRYPTION_KEY);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, KEY_SPEC);

        byte[] combined = Base64.getDecoder().decode(encryptedData);

        // Extraer IV (primeros 16 bytes)
        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(combined, 0, iv, 0, IV_LENGTH);

        // Extraer datos cifrados
        byte[] encrypted = new byte[combined.length - IV_LENGTH];
        System.arraycopy(combined, IV_LENGTH, encrypted, 0, encrypted.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, "UTF-8");
    }

    private static byte[] hexStringToByteArray(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
```

---

## 🧪 Pruebas de Cifrado

### 1. **Probar sin cifrado (normal):**
```bash
curl -X GET "http://localhost:5000/api/login?nombreUsuario=Juan&DNI=123"
```

### 2. **Probar con cifrado:**
```bash
# Solicitar respuesta cifrada
curl -X GET "http://localhost:5000/api/login?nombreUsuario=Juan&DNI=123" \
  -H "Accept-Encryption: true"
```

### 3. **Enviar datos cifrados:**
```bash
# Cifrar datos en JavaScript/Node.js
node -e "
const crypto = require('crypto');
const key = 'tu-clave-de-32-caracteres-hex';
const data = JSON.stringify({test: 'hello'});
const cipher = crypto.createCipher('aes-256-cbc', key);
let encrypted = cipher.update(data, 'utf8', 'hex');
encrypted += cipher.final('hex');
console.log('Datos cifrados:', encrypted);
"
```

---

## ⚠️ Consideraciones de Seguridad

### ✅ **Lo que hace el cifrado:**
- Protege datos sensibles en tránsito
- Previene ataques MITM (Man-in-the-Middle)
- Mantiene confidencialidad de la información

### 🚨 **Lo que NO hace:**
- **NO reemplaza HTTPS**: Siempre usa HTTPS en producción
- **NO protege contra ataques de replay**: Implementa timestamps si es necesario
- **NO valida integridad**: Los datos podrían ser modificados (considera HMAC)

### 🔐 **Recomendaciones:**
1. **Siempre usa HTTPS** además del cifrado
2. **Rota las claves periódicamente**
3. **Monitorea logs** de cifrado/descifrado
4. **Valida el tamaño** de datos cifrados (previene ataques)
5. **Implementa rate limiting** en endpoints sensibles

---

## 📋 Headers de Cifrado

| Header | Descripción | Ejemplo |
|--------|-------------|---------|
| `Accept-Encryption: true` | Solicita respuesta cifrada | Para respuestas cifradas |
| `x-encrypted: true` | Indica que la respuesta está cifrada | En respuestas del servidor |
| `x-encrypt-response: true` | Alias de Accept-Encryption | Para compatibilidad |

---

## 🔍 Debugging

### Logs del servidor:
```
🔓 Descifrando body de petición: /api/fichas
✅ Body descifrado: {"nombre":"test"}

🔒 Cifrando respuesta para: /api/fichas
✅ Respuesta cifrada enviada
```

### Errores comunes:
- **"Error al descifrar datos"**: Clave incorrecta o datos corruptos
- **"Error al cifrar respuesta"**: Problema con el algoritmo de cifrado
- **Datos muy largos**: El cifrado aumenta el tamaño, considera límites

---

---

## 🚀 Configuración Inicial

### 1. Configurar la JWT_SECRET

En tu archivo `.env`, agrega una clave secreta fuerte:

```env
JWT_SECRET=tu-clave-muy-secreta-y-larga-que-nadie-pueda-adivinar
```

**Para generar una clave segura en Node.js:**
```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

### 2. Migración: Actualizar contraseñas existentes (IMPORTANTE)

Las contraseñas antiguas estaban en texto plano. Necesitas migrarlas a hash:

```javascript
// Ejecuta esto UNA SOLA VEZ en tu backend
const bcrypt = require('bcrypt');

async function migratePasswords() {
    const usuarios = await prisma.usuario.findMany();
    
    for (const usuario of usuarios) {
        if (usuario.contrasena && !usuario.contrasena.startsWith('$2')) {
            const hash = await bcrypt.hash(usuario.contrasena, 10);
            await prisma.usuario.update({
                where: { id_usuario: usuario.id_usuario },
                data: { contrasena: hash }
            });
        }
    }
}
```

---

## 📝 Endpoints de Autenticación

### 1. **GET /api/login** - Iniciar Sesión (Endpoint Original)

**Mantiene compatibilidad con el endpoint anterior**

**Request:**
```bash
GET /api/login?nombreUsuario=Juan%20Pérez&DNI=miContraseña123
```

**Response (Éxito - 200):**
```json
{
    "status": 200,
    "message": "Información correcta",
    "data": {
        "id_usuario": 1,
        "codigo_usuario": "USR-1234",
        "dni_usuario": "12345678",
        "nombre_completo": "Juan Pérez",
        "id_eps": 1,
        "cargo_usuario": "Inspector",
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    }
}
```

### 2. **POST /auth/login** - Iniciar Sesión (Nuevo Endpoint Recomendado)

**Request:**
```bash
POST /auth/login
Content-Type: application/json

{
    "nombreUsuario": "Juan Pérez",
    "contrasena": "miContraseña123"
}
```

**Response (Éxito - 200):**
```json
{
    "status": 200,
    "message": "Login exitoso",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
        "usuario": {
            "id_usuario": 1,
            "codigo_usuario": "USR-1234",
            "dni_usuario": "12345678",
            "nombre_completo": "Juan Pérez",
            "id_eps": 1,
            "cargo_usuario": "Inspector"
        }
    }
}
```

**Response (Error - 401):**
```json
{
    "status": 401,
    "message": "Contraseña incorrecta",
    "type": "LOGIN_FAILED"
}
```

---

### 2. **POST /auth/registro** - Registrar Nuevo Usuario

Crea una nueva cuenta de usuario.

**Request:**
```bash
POST /auth/registro
Content-Type: application/json

{
    "nombre_completo": "Carlos López",
    "dni_usuario": "87654321",
    "id_eps": 1,
    "contrasena": "miContraseña456",
    "cargo_usuario": "Inspector"
}
```

**Response (Éxito - 201):**
```json
{
    "status": 201,
    "message": "Usuario registrado exitosamente",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
        "usuario": {
            "id_usuario": 2,
            "codigo_usuario": "USR-9876543210123",
            "dni_usuario": "87654321",
            "nombre_completo": "Carlos López",
            "id_eps": 1,
            "cargo_usuario": "Inspector"
        }
    }
}
```

---

### 3. **GET /auth/me** - Obtener Información del Usuario Actual

Retorna los datos del usuario autenticado.

**Request:**
```bash
GET /auth/me
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200):**
```json
{
    "status": 200,
    "message": "Información del usuario",
    "data": {
        "id_usuario": 1,
        "codigo_usuario": "USR-1234",
        "dni_usuario": "12345678",
        "nombre_completo": "Juan Pérez",
        "id_eps": null,
        "cargo_usuario": null
    }
}
```

---

## 🔒 Usar el Token en Peticiones Protegidas

### Todos los endpoints que requieren autenticación necesitan el header:

```
Authorization: Bearer <tu-token-aqui>
```

**Ejemplo:**
```bash
POST /api/fichas
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
    "ficha": { ... },
    "condicion_del_predio": { ... },
    ...
}
```

---

## 📋 Endpoints Protegidos (Requieren Token)

**TODOS los endpoints de la API requieren autenticación JWT:**

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/fichas` | Crear ficha |
| GET | `/api/fichas/verificador` | Obtener fichas para verificar |
| POST | `/api/fichas/test` | Test de fichas |
| POST | `/api/upload` | Subir fotos |
| GET | `/api/suministros_para_ficha` | Obtener suministros |
| GET | `/api/informacionFicha` | Obtener catálogos |
| POST | `/api/verificado` | Verificar ficha |

---

## 📋 Endpoints Públicos (No Requieren Token)

**Solo los endpoints de autenticación son públicos:**

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/login` | **✅ RESTAURADO** - Iniciar sesión (endpoint original) |
| POST | `/auth/login` | Iniciar sesión (nuevo endpoint recomendado) |
| POST | `/auth/registro` | Registrar usuario |
| GET | `/auth/me` | Información del usuario autenticado |

---

## ⚠️ Códigos de Error

| Código | Tipo | Descripción |
|--------|------|-------------|
| 400 | MISSING_FIELDS | Faltan campos requeridos |
| 400 | WEAK_PASSWORD | Contraseña muy corta |
| 401 | NO_TOKEN | No se envió token |
| 401 | INVALID_FORMAT | Formato de token incorrecto |
| 401 | INVALID_TOKEN | Token inválido o expirado |
| 401 | LOGIN_FAILED | Credenciales incorrectas |
| 410 | DEPRECATED | Endpoint deprecado (GET /api/login antiguo) |
| 500 | - | Error en el servidor |

---

## 🔐 Seguridad

### ✅ Lo que se implementó:

1. **Contraseñas hasheadas** con bcrypt (salt rounds: 10)
2. **JWT tokens** con expiración de 24 horas
3. **Middleware de validación** en todos los endpoints sensibles
4. **Extracción de token** desde header `Authorization: Bearer`
5. **Información del usuario** incluida en el token

### 🚨 Lo que DEBES hacer en producción:

1. Cambiar `JWT_SECRET` a una clave compleja
2. Usar HTTPS/SSL en todos los endpoints
3. Implementar rate limiting en `/auth/login`
4. Agregar refresh tokens (solicita esta funcionalidad si la necesitas)
5. Hacer auditoría de seguridad
6. Implementar 2FA si es necesario

---

## 📦 Para el Frontend (Retrofit)

### En Android, usa un interceptor:

```java
public class AuthInterceptor implements Interceptor {
    private String token;

    public AuthInterceptor(String token) {
        this.token = token;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        Request.Builder builder = originalRequest.newBuilder();
        
        if (token != null && !token.isEmpty()) {
            builder.header("Authorization", "Bearer " + token);
        }
        
        Request newRequest = builder.build();
        return chain.proceed(newRequest);
    }
}
```

Luego úsalo en tu Retrofit:

```java
OkHttpClient client = new OkHttpClient.Builder()
    .addInterceptor(new AuthInterceptor(userToken))
    .build();

Retrofit retrofit = new Retrofit.Builder()
    .baseUrl("http://tu-ip:5000")
    .client(client)
    .addConverterFactory(GsonConverterFactory.create())
    .build();
```

---

## 🧪 Prueba Rápida

```bash
# 1. Login
curl -X POST http://localhost:5000/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "nombreUsuario": "Juan Pérez",
    "contrasena": "miContraseña123"
  }'

# Copiar el token de la respuesta (en "data.token")

# 2. Usar el token
curl -X GET http://localhost:5000/auth/me \
  -H "Authorization: Bearer <tu-token-aquí>"
```

---

## ❓ Preguntas Frecuentes

**P: ¿Cuánto tiempo dura el token?**
R: 24 horas. Después debe hacer login nuevamente.

**P: ¿Qué pasa si olvido el token?**
R: Debe hacer login nuevamente para obtener uno nuevo.

**P: ¿Puedo cambiar la duración del token?**
R: Sí, en `src/auth/authService.ts` cambia `JWT_EXPIRATION`.

**P: ¿Las contraseñas antiguas funcionarán?**
R: No, necesitan ser migradas a hash. Ver sección "Migración" arriba.

---

## 📞 Soporte

Para dudas o problemas, revisa:
- Los logs del servidor (`console.error`)
- El tipo de error en la respuesta (verifica el campo `type`)
- Que el token sea válido y no esté expirado
