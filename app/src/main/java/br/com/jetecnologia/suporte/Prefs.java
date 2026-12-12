package br.com.jetecnologia.suporte;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;

/** Configurações salvas do app. */
final class Prefs {
    static final String DEFAULT_URL = "https://www.google.com";

    /** Tamanho da janela sobreposta. */
    static final int SIZE_FULL = 0, SIZE_LARGE = 1, SIZE_SMALL = 2;
    /** Interativo: o controle remoto navega na página. Apenas exibir: o controle continua no app de baixo. */
    static final int MODE_INTERACTIVE = 0, MODE_DISPLAY_ONLY = 1;

    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getSharedPreferences("config", Context.MODE_PRIVATE);
    }

    String url() { return sp.getString("url", DEFAULT_URL); }
    int size() { return sp.getInt("size", SIZE_FULL); }
    int mode() { return sp.getInt("mode", MODE_INTERACTIVE); }
    boolean autostart() { return sp.getBoolean("autostart", false); }

    void save(String url, int size, int mode, boolean autostart) {
        sp.edit().putString("url", url).putInt("size", size).putInt("mode", mode)
                .putBoolean("autostart", autostart).apply();
    }

    void setUrl(String url) { sp.edit().putString("url", url).apply(); }

    /** Garante que o link tenha http:// ou https://. */
    static String normalize(String url) {
        if (url == null) return DEFAULT_URL;
        url = url.trim();
        if (url.isEmpty()) return DEFAULT_URL;
        if (!url.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) url = "https://" + url;
        return url;
    }

    static boolean canDrawOverlays(Context c) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(c);
    }
}
