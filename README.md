# FreeMSC

Aplicación Android nativa de música en streaming que consume la **Spotify Web API** para catálogo musical y utiliza **Supabase** como backend de usuarios, favoritos y playlists.

## Stack técnico

- **Lenguaje:** Java
- **UI:** XML + Material Components 3
- **Arquitectura:** MVVM simplificado (Repositories + Activities/Fragments)
- **Red:** Retrofit 2 + OkHttp 4 + Gson
- **Imágenes:** Glide 4
- **Listas:** RecyclerView + DiffUtil
- **Auth:** Supabase Auth (email/password)
- **Backend:** Supabase (PostgreSQL + RLS)
- **Reproducción:** Spotify Web API + Spotify App Remote SDK (opcional)
- **Persistencia segura:** EncryptedSharedPreferences
- **Manejo de estados:** Loading / Success / Empty / Error

## Requisitos previos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Gradle 8.2+
- Una cuenta en [Supabase](https://supabase.com)
- Un proyecto registrado en [Spotify Developer Dashboard](https://developer.spotify.com/dashboard)

## Configuración paso a paso

### 1. Crear proyecto en Spotify Developer Dashboard

1. Ve a [Spotify Developer Dashboard](https://developer.spotify.com/dashboard) e inicia sesión.
2. Haz clic en **"Create App"**.
3. Ponle nombre: `FreeMSC` y una descripción breve.
4. En **Redirect URIs**, agrega: `freemsc://callback`
5. Marca **"Web API"** como servicio.
6. Guarda el **Client ID**. No necesitas el Client Secret porque la app usa OAuth PKCE.
7. En **User Management**, agrega los emails de prueba que necesites.

### 2. Configurar Supabase

1. Crea un proyecto nuevo en [Supabase](https://supabase.com).
2. Ve a **SQL Editor** y pega el contenido del archivo `supabase_schema.sql` (incluido en el proyecto).
3. Ejecuta el script para crear tablas, índices, triggers y políticas RLS.
4. Ve a **Project Settings > API** y copia:
   - **Project URL** (la URL de tu proyecto, ej: `https://xxxxxx.supabase.co`)
   - **anon public key** (la clave anónima)

### 3. Configurar variables en el proyecto

Opción A — Usando `gradle.properties` local:

Crea o edita `~/.gradle/gradle.properties` (o `gradle.properties` en la raíz del proyecto) con:

```properties
spotifyClientId=TU_CLIENT_ID_DE_SPOTIFY
spotifyClientIdDebug=TU_CLIENT_ID_DEBUG
spotifyRedirectUri=freemsc://callback
spotifyRedirectUriDebug=freemsc://callback
supabaseUrl=https://TU_PROYECTO.supabase.co
supabaseAnonKey=TU_CLAVE_ANONIMA_DE_SUPABASE
```

Opción B — Usando un archivo `gradle.properties.local`:

Crea `gradle.properties.local` en la raíz del proyecto con las mismas variables. Luego en `app/build.gradle`, asegúrate de cargarlo:

```gradle
def localProps = new Properties()
def localFile = rootProject.file('gradle.properties.local')
if (localFile.exists()) {
    localFile.withInputStream { localProps.load(it) }
}
// Luego usa localProps.getProperty('spotifyClientId') en lugar de la variable directa
```

> **⚠️ IMPORTANTE:** No subas `gradle.properties.local` ni `~/.gradle/gradle.properties` al repositorio. Puedes ignorar estos archivos editando `.gitignore`. El archivo `gradle.properties` de ejemplo ya tiene placeholders seguros.

### 4. Abrir y ejecutar en Android Studio

1. Abre Android Studio.
2. Selecciona **"Open an existing project"** y navega a la carpeta `FreeMSC`.
3. Espera a que Gradle sincronice las dependencias (puede tomar 2-3 minutos la primera vez).
4. Conecta un dispositivo Android (API 24+) o inicia un emulador.
5. Haz clic en **Run** (triángulo verde) o presiona `Shift + F10`.

### 5. Notas sobre reproducción legal

Esta aplicación **NO** descarga ni reproduce canciones sin autorización:

- **Con Spotify App Remote SDK:** Si el usuario tiene Spotify Premium y la app de Spotify instalada, puede controlar la reproducción real desde la app.
- **Sin autorización:** La app muestra un mensaje "Conecta Spotify para reproducir este contenido" y no reproduce música.
- **Preview URLs:** Cuando Spotify las provee (tracks con `preview_url` no nulo), se pueden reproducir fragmentos de 30 segundos usando ExoPlayer, lo cual está dentro de los términos de Spotify.
- **No se almacena ni distribuye contenido protegido por derechos de autor.**
- **No se usan APIs no autorizadas ni técnicas de scraping.**

### 6. Flujo OAuth recomendado

Para una app Android con seguridad mejorada:

1. Usa **OAuth PKCE** (Authorization Code with PKCE) para obtener tokens de Spotify.
2. Nunca almacenes el `client_secret` en el cliente Android.
3. Idealmente, el intercambio de tokens debe hacerse desde un backend (Supabase Edge Function o un servicio propio).
4. Los tokens de acceso se almacenan en **EncryptedSharedPreferences** (AES-256).
5. Si el token expira, se usa el refresh token para obtener uno nuevo.

**Alternativa simplificada (implementada):** La app usa el `Client Credentials Flow` para acceder a datos públicos (búsqueda, álbumes, artistas, playlists). Para reproducción y datos de usuario se necesita el flujo completo PKCE.

### 7. Estructura del proyecto

```
app/src/main/java/com/freemsc/app/
├── FreeMSCApplication.java
├── data/
│   ├── api/
│   │   ├── ApiClient.java              # Singleton Retrofit
│   │   ├── AuthInterceptor.java        # Interceptor de tokens
│   │   ├── SpotifyApiService.java      # Endpoints Spotify
│   │   ├── SupabaseApiService.java     # Endpoints Supabase
│   │   └── SupabaseAuthClient.java     # Auth HTTP directo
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
│   ├── splash/SplashActivity.java
│   ├── auth/LoginActivity.java
│   ├── auth/RegisterActivity.java
│   ├── main/MainActivity.java
│   ├── home/HomeFragment.java + FeaturedAdapter.java
│   ├── search/SearchFragment.java + Track|Album|ArtistAdapter.java
│   ├── library/LibraryFragment.java + FavoriteAdapter.java
│   ├── profile/ProfileFragment.java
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

### 8. Funcionalidades implementadas

- [x] Splash animado con verificación de sesión
- [x] Registro e inicio de sesión con Supabase Auth
- [x] Home con tendencias, álbumes populares y playlists destacadas
- [x] Búsqueda en tiempo real con debounce de 500ms
- [x] Búsqueda por tracks, álbumes y artistas (tabulador)
- [x] Biblioteca de canciones favoritas (guardadas en Supabase)
- [x] Perfil de usuario con estadísticas y edición de nombre
- [x] Mini reproductor persistente con navegación entre fragments
- [x] BottomSheet de reproducción expandida
- [x] Manejo de loading, error, empty states
- [x] Shimmer loading placeholders
- [x] Tema oscuro premium Material 3
- [x] Diseño responsive con tarjetas redondeadas
- [x] Seguridad con EncryptedSharedPreferences
- [x] Políticas RLS en Supabase

### 9. Limitaciones conocidas

- La reproducción real requiere Spotify Premium + Spotify App Remote SDK.
- Sin Spotify instalado, solo se muestran previews de 30s cuando están disponibles.
- La app no puede descargar música para reproducción offline.
- El Client Credentials Flow obtiene solo datos públicos de Spotify.
- Para acceder a playlists del usuario se necesita OAuth PKCE completo.

### 10. Licencia

Este proyecto es educativo. No está afiliado ni respaldado por Spotify AB ni Supabase Inc.
#   a p p _ f r e e _ m s c  
 