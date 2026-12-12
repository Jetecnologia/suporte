package br.com.jetecnologia.suporte;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;

/** Navegador em tela cheia (modo normal, sem sobreposição). */
public class BrowserActivity extends Activity {
    static final String EXTRA_URL = "url";
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = WebViews.create(this);
        setContentView(web);
        String url = getIntent().getStringExtra(EXTRA_URL);
        web.loadUrl(Prefs.normalize(url != null ? url : new Prefs(this).url()));
        web.requestFocus(View.FOCUS_DOWN);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
