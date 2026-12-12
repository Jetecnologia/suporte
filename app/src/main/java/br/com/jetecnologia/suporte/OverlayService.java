package br.com.jetecnologia.suporte;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.Toast;

/**
 * Mostra uma página web numa janela que fica por cima de todos os outros apps
 * (permissão "Exibir sobre outros apps" / SYSTEM_ALERT_WINDOW).
 */
public class OverlayService extends Service {
    static final String ACTION_SHOW = "br.com.jetecnologia.suporte.SHOW";
    static final String ACTION_HIDE = "br.com.jetecnologia.suporte.HIDE";
    static final String EXTRA_URL = "url";

    private static final String CHANNEL = "overlay";
    private static final int NOTIF_ID = 1;

    private WindowManager wm;
    private FrameLayout root;
    private WebView web;

    /** Inicia (ou atualiza) a sobreposição. */
    static void show(Context c, String url) {
        Intent i = new Intent(c, OverlayService.class).setAction(ACTION_SHOW);
        if (url != null) i.putExtra(EXTRA_URL, url);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) c.startForegroundService(i);
        else c.startService(i);
    }

    static void hide(Context c) {
        c.stopService(new Intent(c, OverlayService.class));
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        goForeground();
        if (intent != null && ACTION_HIDE.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!Prefs.canDrawOverlays(this)) {
            Toast.makeText(this, "Sem permissão para exibir sobre outros apps", Toast.LENGTH_LONG).show();
            stopSelf();
            return START_NOT_STICKY;
        }
        Prefs prefs = new Prefs(this);
        String url = intent != null ? intent.getStringExtra(EXTRA_URL) : null;
        if (url != null) prefs.setUrl(Prefs.normalize(url));

        removeOverlay();
        addOverlay(prefs);
        web.loadUrl(Prefs.normalize(prefs.url()));
        return START_STICKY;
    }

    private void addOverlay(Prefs prefs) {
        final boolean interactive = prefs.mode() == Prefs.MODE_INTERACTIVE;

        web = WebViews.create(this);
        root = new FrameLayout(this) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (e.getAction() == KeyEvent.ACTION_UP) {
                        if (web.canGoBack()) web.goBack();
                        else stopSelf(); // VOLTAR na página inicial fecha a sobreposição
                    }
                    return true;
                }
                return super.dispatchKeyEvent(e);
            }
        };
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        int flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        if (interactive) {
            flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        } else {
            // Só exibe: controle remoto e toques continuam indo para o app que está por baixo.
            flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        }

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int w, h;
        switch (prefs.size()) {
            case Prefs.SIZE_LARGE:
                w = dm.widthPixels * 2 / 3; h = dm.heightPixels * 2 / 3; break;
            case Prefs.SIZE_SMALL:
                w = dm.widthPixels * 2 / 5; h = dm.heightPixels * 2 / 5; break;
            default:
                w = WindowManager.LayoutParams.MATCH_PARENT; h = WindowManager.LayoutParams.MATCH_PARENT;
        }

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                w, h, type, flags, PixelFormat.TRANSLUCENT);
        if (prefs.size() == Prefs.SIZE_FULL) {
            lp.gravity = Gravity.TOP | Gravity.START;
        } else {
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.x = dm.widthPixels / 40;
            lp.y = dm.heightPixels / 30;
        }
        lp.setTitle("SuporteTV-Overlay");

        wm.addView(root, lp);
        if (interactive) web.requestFocus(View.FOCUS_DOWN);
    }

    private void removeOverlay() {
        if (root != null) {
            try { wm.removeView(root); } catch (Exception ignored) { }
            root = null;
        }
        if (web != null) {
            web.destroy();
            web = null;
        }
    }

    private void goForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(new NotificationChannel(
                    CHANNEL, "Sobreposição", NotificationManager.IMPORTANCE_LOW));
            b = new Notification.Builder(this, CHANNEL);
        } else {
            b = new Notification.Builder(this);
        }
        int piFlags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent stop = PendingIntent.getService(this, 0,
                new Intent(this, OverlayService.class).setAction(ACTION_HIDE), piFlags);
        Notification n = b.setContentTitle(getString(R.string.app_name))
                .setContentText("Página sobreposta aberta")
                .setSmallIcon(R.drawable.ic_launcher)
                .setOngoing(true)
                .addAction(0, "Fechar", stop)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    @Override
    public void onDestroy() {
        removeOverlay();
        super.onDestroy();
    }
}
