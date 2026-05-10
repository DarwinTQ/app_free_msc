-- ============================================================
-- FreeMSC - Esquema de Base de Datos Supabase
-- ============================================================
-- Ejecuta esto en el SQL Editor de tu proyecto Supabase.
-- ============================================================

-- 1. Tabla de perfiles de usuario
CREATE TABLE IF NOT EXISTS profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT,
    avatar_url TEXT,
    email TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 2. Tabla de canciones favoritas
CREATE TABLE IF NOT EXISTS favorite_tracks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    spotify_track_id TEXT NOT NULL,
    title TEXT NOT NULL,
    artist TEXT NOT NULL,
    album TEXT,
    image_url TEXT,
    preview_url TEXT,
    duration_ms BIGINT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 3. Tabla de playlists del usuario
CREATE TABLE IF NOT EXISTS user_playlists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    description TEXT DEFAULT '',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 4. Tabla de tracks en playlists
CREATE TABLE IF NOT EXISTS playlist_tracks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    playlist_id UUID NOT NULL REFERENCES user_playlists(id) ON DELETE CASCADE,
    spotify_track_id TEXT NOT NULL,
    title TEXT NOT NULL,
    artist TEXT NOT NULL,
    image_url TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 5. Índices para rendimiento
CREATE INDEX IF NOT EXISTS idx_favorite_tracks_user_id ON favorite_tracks(user_id);
CREATE INDEX IF NOT EXISTS idx_favorite_tracks_spotify_id ON favorite_tracks(spotify_track_id);
CREATE INDEX IF NOT EXISTS idx_user_playlists_user_id ON user_playlists(user_id);
CREATE INDEX IF NOT EXISTS idx_playlist_tracks_playlist_id ON playlist_tracks(playlist_id);

-- ============================================================
-- POLÍTICAS RLS (Row Level Security)
-- ============================================================

-- Habilitar RLS en todas las tablas
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE favorite_tracks ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_playlists ENABLE ROW LEVEL SECURITY;
ALTER TABLE playlist_tracks ENABLE ROW LEVEL SECURITY;

-- === PROFILES ===

-- Crear perfil automáticamente al registrarse (trigger)
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.profiles (id, full_name, email, avatar_url)
    VALUES (
        NEW.id,
        NEW.raw_user_meta_data->>'full_name',
        NEW.email,
        NULL
    );
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Trigger para crear perfil al registrarse
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW
    EXECUTE FUNCTION public.handle_new_user();

-- Política: cada usuario solo puede ver/editar su propio perfil
CREATE POLICY "Usuarios ven su propio perfil"
    ON profiles FOR SELECT
    USING (auth.uid() = id);

CREATE POLICY "Usuarios actualizan su propio perfil"
    ON profiles FOR UPDATE
    USING (auth.uid() = id);

-- Permitir inserción desde el trigger (auth.uid() no existe en inserción inicial)
-- Esta política permite a usuarios autenticados insertar su propio perfil
CREATE POLICY "Usuarios insertan su propio perfil"
    ON profiles FOR INSERT
    WITH CHECK (auth.uid() = id);

-- === FAVORITE TRACKS ===

CREATE POLICY "Usuarios ven sus propios favoritos"
    ON favorite_tracks FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY "Usuarios añaden sus propios favoritos"
    ON favorite_tracks FOR INSERT
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Usuarios eliminan sus propios favoritos"
    ON favorite_tracks FOR DELETE
    USING (auth.uid() = user_id);

-- === USER PLAYLISTS ===

CREATE POLICY "Usuarios ven sus propias playlists"
    ON user_playlists FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY "Usuarios crean sus propias playlists"
    ON user_playlists FOR INSERT
    WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Usuarios eliminan sus propias playlists"
    ON user_playlists FOR DELETE
    USING (auth.uid() = user_id);

-- === PLAYLIST TRACKS ===

CREATE POLICY "Usuarios ven tracks de sus playlists"
    ON playlist_tracks FOR SELECT
    USING (
        EXISTS (
            SELECT 1 FROM user_playlists
            WHERE user_playlists.id = playlist_tracks.playlist_id
            AND user_playlists.user_id = auth.uid()
        )
    );

CREATE POLICY "Usuarios añaden tracks a sus playlists"
    ON playlist_tracks FOR INSERT
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM user_playlists
            WHERE user_playlists.id = playlist_tracks.playlist_id
            AND user_playlists.user_id = auth.uid()
        )
    );

CREATE POLICY "Usuarios eliminan tracks de sus playlists"
    ON playlist_tracks FOR DELETE
    USING (
        EXISTS (
            SELECT 1 FROM user_playlists
            WHERE user_playlists.id = playlist_tracks.playlist_id
            AND user_playlists.user_id = auth.uid()
        )
    );

-- ============================================================
-- FIN DEL ESQUEMA
-- ============================================================
