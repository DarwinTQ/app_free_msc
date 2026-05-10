# 🎧 FreeMSC

<p align="center">
  <img src="https://img.shields.io/badge/Android-Native-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spotify-Web%20API-1DB954?style=for-the-badge&logo=spotify&logoColor=white" />
  <img src="https://img.shields.io/badge/Supabase-Backend-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white" />
</p>

<p align="center">
  <b>Aplicación Android nativa de música en streaming</b><br>
  Catálogo musical con Spotify Web API, autenticación con Supabase y una experiencia moderna inspirada en apps premium de música.
</p>

---

## 📌 Descripción

**FreeMSC** es una aplicación Android desarrollada en **Java** que permite explorar música, buscar canciones, álbumes y artistas, guardar favoritos y gestionar información de usuario utilizando **Supabase** como backend.

La app consume la **Spotify Web API** para obtener catálogo musical y utiliza una arquitectura limpia basada en repositorios, Activities, Fragments y manejo de estados.

> Este proyecto tiene fines educativos y respeta los términos de uso de Spotify.  
> No descarga, almacena ni distribuye contenido protegido por derechos de autor.

---

## ✨ Características principales

- 🚀 Splash animado con verificación de sesión
- 🔐 Registro e inicio de sesión con Supabase Auth
- 🏠 Home con tendencias, álbumes populares y playlists destacadas
- 🔎 Búsqueda en tiempo real con debounce de 500 ms
- 🎵 Búsqueda por canciones, álbumes y artistas
- ❤️ Biblioteca de canciones favoritas
- 👤 Perfil de usuario con estadísticas y edición de nombre
- 🎧 Mini reproductor persistente
- 📱 BottomSheet de reproducción expandida
- 🌙 Tema oscuro premium con Material Components 3
- 🧩 Shimmer loading placeholders
- 🔒 Persistencia segura con EncryptedSharedPreferences
- 🛡️ Políticas RLS en Supabase

---

## 🛠️ Stack técnico

| Área | Tecnología |
|---|---|
| Lenguaje | Java |
| UI | XML + Material Components 3 |
| Arquitectura | MVVM simplificado |
| Red | Retrofit 2 + OkHttp 4 + Gson |
| Imágenes | Glide 4 |
| Listas | RecyclerView + DiffUtil |
| Auth | Supabase Auth |
| Backend | Supabase PostgreSQL + RLS |
| Música | Spotify Web API |
| Reproducción | Spotify App Remote SDK opcional |
| Seguridad | EncryptedSharedPreferences |
| Estados UI | Loading / Success / Empty / Error |

---

## 📷 Capturas de pantalla

> Puedes reemplazar estas imágenes por capturas reales de tu app.

<p align="center">
  <img src="screenshots/home.png" width="220" alt="Home" />
  <img src="screenshots/search.png" width="220" alt="Search" />
  <img src="screenshots/player.png" width="220" alt="Player" />
</p>

---

## 📋 Requisitos previos

Antes de ejecutar el proyecto necesitas:

- Android Studio Hedgehog `2023.1.1` o superior
- JDK 17
- Gradle 8.2+
- Cuenta en [Supabase](https://supabase.com)
- Proyecto registrado en [Spotify Developer Dashboard](https://developer.spotify.com/dashboard)
- Dispositivo o emulador Android con API 24+

---

## ⚙️ Configuración paso a paso

### 1. Crear una app en Spotify Developer Dashboard

1. Ingresa a [Spotify Developer Dashboard](https://developer.spotify.com/dashboard).
2. Haz clic en **Create App**.
3. Usa el nombre:

```text
FreeMSC
```

4. Agrega esta Redirect URI:

```text
freemsc://callback
```

5. Marca **Web API** como servicio.
6. Guarda el **Client ID**.
7. No uses `Client Secret` dentro de la app Android.
8. En **User Management**, agrega los correos de prueba necesarios.

---

### 2. Configurar Supabase

1. Crea un nuevo proyecto en [Supabase](https://supabase.com).
2. Ve a **SQL Editor**.
3. Pega el contenido del archivo:

```text
supabase_schema.sql
```

4. Ejecuta el script para crear tablas, índices, triggers y políticas RLS.
5. Ve a **Project Settings > API** y copia:

```text
Project URL
anon public key
```

---

### 3. Configurar variables locales

Puedes usar `gradle.properties` o un archivo local separado.

#### Opción A: `gradle.properties`

Crea o edita tu archivo `gradle.properties`:

```properties
spotifyClientId=TU_CLIENT_ID_DE_SPOTIFY
spotifyClientIdDebug=TU_CLIENT_ID_DEBUG
spotifyRedirectUri=freemsc://callback
spotifyRedirectUriDebug=freemsc://callback

supabaseUrl=https://TU_PROYECTO.supabase.co
supabaseAnonKey=TU_CLAVE_ANONIMA_DE_SUPABASE
```

#### Opción B: `gradle.properties.local`

Crea un archivo en la raíz del proyecto:

```text
gradle.properties.local
```

Con el siguiente contenido:

```properties
spotifyClientId=TU_CLIENT_ID_DE_SPOTIFY
spotifyClientIdDebug=TU_CLIENT_ID_DEBUG
spotifyRedirectUri=freemsc://callback
spotifyRedirectUriDebug=freemsc://callback

supabaseUrl=https://TU_PROYECTO.supabase.co
supabaseAnonKey=TU_CLAVE_ANONIMA_DE_SUPABASE
```

Luego en `app/build.gradle` puedes cargarlo así:

```gradle
def localProps = new Properties()
def localFile = rootProject.file('gradle.properties.local')

if (localFile.exists()) {
    localFile.withInputStream { localProps.load(it) }
}
```

> ⚠️ **Importante:**  
> No subas archivos con claves reales al repositorio.

Agrega esto a tu `.gitignore`:

```gitignore
gradle.properties.local
*.keystore
local.properties
```

---

## ▶️ Ejecutar el proyecto

1. Abre Android Studio.
2. Selecciona **Open an existing project**.
3. Elige la carpeta del proyecto `FreeMSC`.
4. Espera a que Gradle sincronice dependencias.
5. Conecta un dispositivo Android o inicia un emulador.
6. Presiona **Run** o usa:

```text
Shift + F10
```

---

## 🧭 Estructura del proyecto

```text
app/src/main/java/com/freemsc/app/
├── FreeMSCApplication.java
├── data/
│   ├── api/
│   │   ├── ApiClient.java
│   │   ├── AuthInterceptor.java
│   │   ├── SpotifyApiService.java
│   │   ├── SupabaseApiService.java
│   │   └── SupabaseAuthClient.java
│   ├── model/
│   │   ├── Track.java
│   │   ├── Album.java
│   │   ├── Artist.java
│   │   ├── Playlist.java
│   │   ├── SearchResponse.java
│   │   ├── UserProfile.java
│   │   ├── FavoriteTrack.java
│   │   ├── UserPlaylist.java
│   │   └── PlaybackState.java
│   └── repository/
│       ├── AuthRepository.java
│       ├── SpotifyRepository.java
│       ├── UserRepository.java
│       └── PlaylistRepository.java
├── ui/
│   ├── splash/
│   │   └── SplashActivity.java
│   ├── auth/
│   │   ├── LoginActivity.java
│   │   └── RegisterActivity.java
│   ├── main/
│   │   └── MainActivity.java
│   ├── home/
│   │   ├── HomeFragment.java
│   │   └── FeaturedAdapter.java
│   ├── search/
│   │   ├── SearchFragment.java
│   │   ├── TrackAdapter.java
│   │   ├── AlbumAdapter.java
│   │   └── ArtistAdapter.java
│   ├── library/
│   │   ├── LibraryFragment.java
│   │   └── FavoriteAdapter.java
│   ├── profile/
│   │   └── ProfileFragment.java
│   └── player/
│       ├── MiniPlayerView.java
│       ├── PlayerBottomSheetFragment.java
│       └── PlayerManager.java
└── util/
    ├── Constants.java
    ├── TokenManager.java
    ├── SecurePrefs.java
    ├── Resource.java
    ├── UiState.java
    └── Debouncer.java
```

---

## 🔐 Seguridad

La app implementa buenas prácticas para proteger credenciales y tokens:

- No se almacena `client_secret` en el cliente Android.
- Los tokens se guardan usando `EncryptedSharedPreferences`.
- Supabase utiliza Row Level Security.
- Las claves reales deben mantenerse fuera del repositorio.
- El flujo recomendado para Spotify es OAuth PKCE.

---

## 🎵 Notas sobre reproducción legal

FreeMSC **no descarga ni reproduce música sin autorización**.

La reproducción funciona bajo estas condiciones:

| Caso | Comportamiento |
|---|---|
| Spotify Premium + app instalada | Puede controlarse la reproducción usando Spotify App Remote SDK |
| Sin Spotify conectado | Se muestra un mensaje para conectar Spotify |
| Tracks con `preview_url` | Se pueden reproducir previews de 30 segundos |
| Música offline | No está soportada |
| Scraping o APIs no oficiales | No se utilizan |

---

## 🔑 Flujo OAuth recomendado

Para una app Android segura se recomienda:

1. Usar **Authorization Code Flow with PKCE**.
2. No incluir `client_secret` en la app.
3. Realizar el intercambio de tokens desde un backend seguro.
4. Guardar tokens en `EncryptedSharedPreferences`.
5. Renovar tokens con `refresh_token` cuando expiren.

Actualmente, la app puede usar una alternativa simplificada:

```text
Client Credentials Flow
```

Este flujo permite acceder a datos públicos como:

- Búsquedas
- Álbumes
- Artistas
- Playlists públicas
- Tracks públicos

Para acceder a datos del usuario o reproducción completa, se requiere OAuth PKCE.

---

## ✅ Funcionalidades implementadas

- [x] Splash animado
- [x] Verificación de sesión
- [x] Login con Supabase Auth
- [x] Registro con Supabase Auth
- [x] Home musical
- [x] Búsqueda en tiempo real
- [x] Debounce de búsqueda
- [x] Tabs para tracks, álbumes y artistas
- [x] Favoritos con Supabase
- [x] Perfil de usuario
- [x] Estadísticas del usuario
- [x] Mini player persistente
- [x] BottomSheet de reproducción
- [x] Loading states
- [x] Empty states
- [x] Error states
- [x] Shimmer placeholders
- [x] Tema oscuro premium
- [x] Material Components 3
- [x] EncryptedSharedPreferences
- [x] Row Level Security

---

## ⚠️ Limitaciones conocidas

- La reproducción completa requiere Spotify Premium.
- Para reproducción real se necesita Spotify App Remote SDK.
- Sin Spotify instalado, solo pueden usarse previews cuando estén disponibles.
- No hay descarga de canciones para modo offline.
- El Client Credentials Flow solo permite acceder a datos públicos.
- Para playlists privadas y datos del usuario se necesita OAuth PKCE completo.

---

## 🚧 Próximas mejoras

- [ ] Implementar OAuth PKCE completo
- [ ] Integrar Spotify App Remote SDK
- [ ] Crear playlists personalizadas
- [ ] Agregar historial de reproducción
- [ ] Mejorar recomendaciones musicales
- [ ] Añadir modo claro
- [ ] Implementar notificaciones de reproducción
- [ ] Agregar tests unitarios
- [ ] Agregar CI/CD con GitHub Actions

---

## 🤝 Contribución

Las contribuciones son bienvenidas.

Puedes colaborar de esta forma:

1. Haz un fork del repositorio.
2. Crea una rama nueva:

```bash
git checkout -b feature/nueva-funcionalidad
```

3. Realiza tus cambios.
4. Haz commit:

```bash
git commit -m "Agrega nueva funcionalidad"
```

5. Sube la rama:

```bash
git push origin feature/nueva-funcionalidad
```

6. Abre un Pull Request.

---

## 📄 Licencia

Este proyecto es de uso educativo.

No está afiliado, respaldado ni patrocinado por:

- Spotify AB
- Supabase Inc.

El uso de Spotify Web API debe cumplir con los términos oficiales de Spotify.

---

## 👨‍💻 Autor

Desarrollado con ❤️ para aprender Android, APIs modernas y backend con Supabase.

```text
FreeMSC
Android Native Music Streaming App
```

---
