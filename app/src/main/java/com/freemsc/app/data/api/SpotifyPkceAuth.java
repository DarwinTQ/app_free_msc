package com.freemsc.app.data.api;

import android.net.Uri;
import android.util.Base64;

import com.freemsc.app.util.Constants;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class SpotifyPkceAuth {

    public static final String SCOPE = "user-read-private user-read-email playlist-read-private playlist-read-collaborative user-library-read user-top-read user-read-playback-state user-modify-playback-state streaming";

    public static String generateCodeVerifier() {
        SecureRandom sr = new SecureRandom();
        byte[] code = new byte[64];
        sr.nextBytes(code);
        return Base64.encodeToString(code, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    public static String generateCodeChallenge(String verifier) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(verifier.getBytes());
            return Base64.encodeToString(digest, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        } catch (NoSuchAlgorithmException e) {
            return verifier;
        }
    }

    public static String buildAuthorizationUrl(String clientId, String redirectUri, String codeChallenge) {
        return Uri.parse(Constants.SPOTIFY_ACCOUNTS_BASE_URL + "authorize")
                .buildUpon()
                .appendQueryParameter("client_id", clientId)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("redirect_uri", redirectUri)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("code_challenge", codeChallenge)
                .appendQueryParameter("scope", SCOPE)
                .appendQueryParameter("show_dialog", "true")
                .build()
                .toString();
    }

    public static String extractCodeFromRedirect(Uri uri) {
        if (uri == null) return null;
        String code = uri.getQueryParameter("code");
        if (code != null) return code;
        if (uri.getFragment() != null) {
            for (String param : uri.getFragment().split("&")) {
                String[] parts = param.split("=", 2);
                if (parts.length == 2 && "code".equals(parts[0])) {
                    return parts[1];
                }
            }
        }
        return null;
    }
}
