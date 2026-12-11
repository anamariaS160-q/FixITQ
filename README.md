# FixITQ — Sistema de Reporte de Incidencias en Campus

## 1. Datos del proyecto

| Especificación | Descripción |
|---|---|
| **App** | FixITQ |
| **PRD seleccionado** | FixITQ: Sistema de Reporte de Incidencias en Campus (Cámara, GPS, Firebase Auth, Storage, FCM) |
| **Asignatura** | Tópicos Avanzados de Programación (SCD-1027) |
| **Institución** | TecNM Campus Querétaro |
| **Periodo** | Agosto – Diciembre 2026 |
| **Estudiante(s)** | _Ana Maria Serratos Moreno_ — _25140195_ |
| **Docente** | _Luis Arturo Barajas Hernandez_ |
| **Fecha de entrega** | _Viernes 11 de Diciembre de 2026 (23:55 hrs)_ |

## 2. Visión general y roles

Reportar algun equipo descompuesto, o problema de una falla electrica, una fuga o una banca rota en el campus suele implicar trámites lentos y sin seguimiento.
**FixITQ** permite que cualquier estudiante levante un reporte en segundos con **foto**, **ubicación GPS** y
descripción, y que el personal de mantenimiento lo atienda y actualice su estado. Ambos reciben **notificaciones push**.

| Rol | Qué puede hacer |
|---|---|
| **Estudiante** (`student`, rol por defecto al registrarse) | Registrarse/iniciar sesión, crear incidencias (foto + GPS), ver **solo sus** reportes en tiempo real, ver el detalle y abrirlo en el mapa, recibir aviso cuando cambia el estado. |
| **Mantenimiento** (`admin`) | Ver **todas** las incidencias, cambiar el estado (*Pendiente → En proceso → Resuelta*) y recibir aviso por cada nueva incidencia. |

> El rol `admin` solo se asigna manualmente en Firestore (campo `role` del documento `users/{uid}`); las reglas de seguridad impiden que un usuario se lo asigne a sí mismo.

## 3. Matriz de requisitos técnicos

| Módulo | Implementación | Archivos clave |
|---|---|---|
| **Autenticación** | Firebase Auth (correo/contraseña), perfil + rol en Firestore | `AuthRepository`, `LoginActivity`, `RegisterActivity` |
| **Persistencia NoSQL** | Cloud Firestore (`users`, `incidents`) con listeners en tiempo real | `IncidentRepository` |
| **Almacenamiento de imágenes** | Foto comprimida (JPEG ≤ 800 px) en Base64 dentro del documento de Firestore. *Se evitó Firebase Storage porque exige el plan Blaze (tarjeta).* | `ImageUtils`, `IncidentRepository.create()` |
| **Cámara** | `TakePicture` + `FileProvider` + permiso en runtime | `ReportActivity` |
| **GPS** | `FusedLocationProviderClient.getCurrentLocation` + permisos | `ReportActivity` |
| **Notificaciones FCM** | Token FCM por usuario, tema `admins`, `FirebaseMessagingService`; avisos locales por cambios en Firestore; envío push remoto desde la consola de Firebase (o Cloud Functions opcionales) | `FixITQMessagingService`, `NotificationHelper`, `functions/index.js` |
| **Arquitectura MVVM** | `model` / `repository` / `viewmodel` / `ui` con LiveData y ViewBinding | `app/src/main/java/mx/edu/itq/fixitq/` |
| **Seguridad** | Reglas de Firestore por rol y por dueño | `firestore.rules` |
| **Pruebas** | JUnit 4 (validaciones/modelos) y Espresso (login/registro) | `app/src/test`, `app/src/androidTest` |

Estructura de paquetes:

```
mx.edu.itq.fixitq
├── model        Incident, User
├── repository   AuthRepository, IncidentRepository   (Firebase)
├── viewmodel    AuthViewModel, IncidentViewModel     (LiveData)
├── ui           Login, Register, Main, Report, Detail + IncidentAdapter
├── service      FixITQMessagingService (FCM)
└── util         ValidationUtils, Callback
```

## 4. Demostración visual


### ESTUDIANTES
| Login | Nuevo Reporte | Lista |
|---|---|---|---|
| ![](docs/screenshots/login.png) | ![](docs/screenshots/report.png) | ![](docs/screenshots/lists.png) | 

### ADMINISTRACION
| Login | Estado del Reporte | Lista |
|---|---|---|---|
| ![](docs/screenshots/loginad.png) | ![](docs/screenshots/estado.png) | ![](docs/screenshots/listad.png) |

## 5. Instrucciones de compilación y ejecución

**Prerrequisitos:** Android Studio (Koala o superior), **JDK 17** (incluido en Android Studio), dispositivo/AVD con **Android 8.0+ (API 26)** y, para el AVD, una imagen con *Google Play* (necesaria para FCM y ubicación). Se requiere conexión a internet.

1. **Clonar**
   ```bash
   git clone https://github.com/anamariaS160-q/FixITQ.git
   cd FixITQ
   ```
2. **Firebase:** el archivo `app/google-services.json` ya está incluido en el repositorio, por lo que **no es necesario crear un proyecto Firebase** para ejecutar la app. La app usa Firebase Authentication (correo/contraseña) y Cloud Firestore, y las reglas de seguridad (`firestore.rules`) ya están publicadas en ese proyecto.

   *(Opcional: para usar tu propio proyecto Firebase, registra una app Android con el paquete `mx.edu.itq.fixitq`, activa Authentication → Correo/Contraseña, crea Firestore (edición Standard), publica las reglas de `firestore.rules` y reemplaza `app/google-services.json` por el que descargues.)*
3. **Abrir en Android Studio:** *File → Open* y selecciona la carpeta del proyecto. Espera la **sincronización de Gradle** (*File → Sync Project with Gradle Files*) y pulsa **Run ▶**.
4. **Generar la APK:** `./gradlew assembleDebug` (se copia sola a `apk/app-debug.apk`).
5. **(Opcional) Cloud Functions** para push automático desde servidor. Requiere plan Blaze y no es necesario para ejecutar la app:
   ```bash
   cd functions && npm install && cd ..
   firebase deploy --only functions
   ```
6. Si falta el wrapper de Gradle: `gradle wrapper --gradle-version 8.7`.

## 6. Ejecución de pruebas

```bash
# Pruebas unitarias (JUnit 4) – no requieren emulador
./gradlew test

# Pruebas de interfaz (Espresso) – requieren AVD/dispositivo conectado y google-services.json
./gradlew connectedDebugAndroidTest
```

## 7. Cuentas de prueba (Demo Accounts)

Crear en Firebase Console → Authentication, y en Firestore → `users/{uid}` agregar los campos indicados:

| Rol | Correo | Contraseña | Campos en `users/{uid}` |
|---|---|---|---|
| Estudiante | `alumno@fixitq.demo` | `alumnos` | `name`: "Alumno Demo", `email`, `role`: `student` |
| Mantenimiento | `mantenimiento@fixitq.demo` | `administrador` | `name`: "Mantenimiento ITQ", `email`, `role`: `admin` |

(El estudiante también puede crearse desde la propia app con **Regístrate**.)

## Flujo de notificaciones

- **Locales (plan Spark):** la app escucha Firestore en tiempo real y muestra una notificación al admin cuando llega una incidencia nueva y al estudiante cuando cambia el estado de su reporte.
- **FCM remoto:** cada usuario guarda su token en `users/{uid}.fcmToken` y el admin se suscribe al tema `admins`. Se puede probar desde Firebase Console → Messaging → *Nueva campaña/Enviar mensaje de prueba*.
- **Opcional (Blaze):** `functions/index.js` envía el push automáticamente desde el servidor.

## Entrega

- Repositorio público en GitHub con commits incrementales.
- APK en `/apk/app-debug.apk`.
