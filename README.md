# Mi Biblioteca

**Proyecto final — Asignatura Aplicaciones Móviles**

Aplicación Android nativa desarrollada en Kotlin con Jetpack Compose. Permite consultar un catálogo de libros mediante **Google Books API**, gestionar favoritos y reseñas locales, y personalizar la interfaz con modo oscuro.

---

## Descripción general

**Mi Biblioteca** es un gestor personal de lecturas orientado a:

- Buscar libros por título, autor o palabra clave.
- Visualizar detalle bibliográfico (portada, autores, descripción).
- Guardar favoritos en almacenamiento local persistente.
- Registrar reseñas propias con texto y fotografía adjunta.
- Configurar el tema visual (modo claro / oscuro).

El flujo de navegación principal es: **Bienvenida → Búsqueda → Detalle**, con acceso a **Favoritos** y **Ajustes** mediante barra inferior.

---

## Stack tecnológico

| Componente | Implementación |
|------------|----------------|
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose, Material Design 3 |
| Arquitectura | Clean Architecture, MVVM, Patrón Repositorio |
| Navegación | Navigation Compose |
| Persistencia estructurada | Room Database |
| Preferencias de usuario | DataStore Preferences |
| Servicios REST | Retrofit, Gson |
| Carga de imágenes | Coil |
| Concurrencia | Corrutinas, `StateFlow`, `Flow` |
| Hardware | Cámara del dispositivo (`ActivityResultContracts`) |

---

## Arquitectura

El código se organiza en capas con responsabilidades definidas:

```
com.example.mibiblioteca/
├── ui/                 → Pantallas, componentes, navegación y ViewModels
├── dominio/            → Modelos de negocio e interfaces de repositorio
└── datos/
    ├── local/          → Room, DataStore, gestión de archivos de cámara
    ├── remoto/         → Cliente Retrofit, DTOs y utilidades de red
    └── repositorio/    → Implementación unificada de fuentes de datos
```

### Flujo de datos

1. La capa **UI** consume estado reactivo expuesto por los **ViewModels** (`StateFlow`).
2. Los **ViewModels** ejecutan la lógica de presentación y delegan persistencia/red al **Repositorio**.
3. **LibroRepositorioImpl** centraliza el acceso a:
   - **Retrofit** — consultas y detalle remoto (Google Books API).
   - **Room** — favoritos, reseñas y metadatos locales.
   - **DataStore** — preferencia de modo oscuro.

Los ViewModels no acceden directamente a DAOs ni al cliente HTTP.

### Diagrama de arquitectura

![Diagrama de capas UI / ViewModel / Repository / Room-Retrofit-DataStore](docs/capturas/diagrama_arquitectura.png)

---

## Integración con API REST

| Parámetro | Detalle |
|-----------|---------|
| Servicio | Google Books API |
| Documentación | https://developers.google.com/books/docs/v1/using |
| Base URL | `https://www.googleapis.com/books/v1/` |
| Endpoints | `GET /volumes?q={consulta}` · `GET /volumes/{id}` |
| Autenticación | API Key (Google Cloud Console) |

La clave de API se configura en el archivo local `local.properties` (excluido del control de versiones):

```properties
GOOGLE_BOOKS_API_KEY=clave_api
```

---

## Pantallas de la aplicación

| Pantalla | Descripción |
|----------|-------------|
| Bienvenida | Pantalla introductoria e ingreso a la aplicación |
| Búsqueda | Listado dinámico (`LazyColumn`) con catálogo sugerido y resultados de consulta |
| Detalle | Información del libro, favoritos, reseña y captura fotográfica |
| Favoritos | Registros persistidos en Room |
| Ajustes | Activación de modo oscuro mediante DataStore |

---

## Capturas de pantalla

### Bienvenida

![Pantalla de bienvenida](docs/capturas/01_bienvenida.png)

### Búsqueda

![Catálogo sugerido al iniciar](docs/capturas/02_busqueda.png)

![Resultados de consulta](docs/capturas/03_busqueda_resultados.png)

### Detalle

![Vista de detalle del libro](docs/capturas/04_detalle.png)

### Reseña con cámara

![Reseña local con imagen adjunta](docs/capturas/05_detalle_resena_camara.png)

### Favoritos

![Listado de libros favoritos](docs/capturas/06_favoritos.png)

### Ajustes

![Configuración de modo oscuro](docs/capturas/07_ajustes_modo_oscuro.png)

---

## Requisitos de ejecución

- Android 7.0 (API 24) o superior
- Acceso a internet (consultas API y carga de portadas)
- Cámara disponible (funcionalidad opcional para reseñas con foto)

---

## Instalación y compilación

1. Clonar el repositorio.
2. Importar el proyecto en Android Studio.
3. Definir `GOOGLE_BOOKS_API_KEY` en `local.properties`.
4. Sincronizar Gradle y ejecutar la variante **debug** en emulador o dispositivo.

---

## Artefactos de despliegue

Los binarios se generan con **Build → Generate Signed App Bundle or APK** (variante **release**).

| Artefacto | Nombre en Android Studio | Uso |
|-----------|--------------------------|-----|
| App Bundle | `app-release.aab` | Entrega tipo Play Store |
| APK | `app-release.apk` | Instalación directa en dispositivo |

### Importante: carpeta `app/release/`

Android Studio **no conserva ambos archivos a la vez** en `app/release/`. Si primero se genera el `.aab` y después el `.apk` en la misma ruta, **el APK reemplaza al bundle** en esa carpeta. Esto es comportamiento normal del asistente de firma.

**Solución recomendada:**

1. Generar el **`.aab`** firmado.
2. Copiarlo de inmediato a la carpeta `entrega/` del proyecto (o a Escritorio / Drive).
3. Generar el **`.apk`** firmado.
4. Copiar también el `.apk` a `entrega/`.

Así se conservan los dos archivos para la entrega académica.

---

## Autor

**Christopher Cesar Carpio Chuqui**

| Dato | Información |
|------|-------------|
| Institución | Instituto Rumíñahui |
| Carrera | Desarrollo de Software |
| Asignatura | Aplicaciones Móviles |
| Proyecto | Trabajo final individual — **Mi Biblioteca** |

---

## Licencia

Proyecto con fines académicos. Uso educativo.
