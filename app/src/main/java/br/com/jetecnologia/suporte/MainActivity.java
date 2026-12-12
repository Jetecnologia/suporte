package br.com.jetecnologia.suporte;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

/** Tela de configuração: link, tamanho, modo e botões de ação. */
public class MainActivity extends Activity {
    private EditText url;
    private Spinner size, mode;
    private CheckBox autostart;
    private TextView status;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        prefs = new Prefs(this);

        url = findViewById(R.id.url);
        size = findViewById(R.id.size);
        mode = findViewById(R.id.mode);
        autostart = findViewById(R.id.autostart);
        status = findViewById(R.id.status);

        size.setAdapter(adapter("Tela cheia", "Janela grande (canto)", "Janela pequena (canto)"));
        mode.setAdapter(adapter("Interativo (controle navega na página)",
                "Somente exibir (controle fica no app de baixo)"));

        url.setText(prefs.url());
        size.setSelection(prefs.size());
        mode.setSelection(prefs.mode());
        autostart.setChecked(prefs.autostart());

        findViewById(R.id.btn_overlay).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openOverlay(); }
        });
        findViewById(R.id.btn_stop).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                OverlayService.hide(MainActivity.this);
                status.setText("Sobreposição fechada.");
            }
        });
        findViewById(R.id.btn_full).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                save();
                startActivity(new Intent(MainActivity.this, BrowserActivity.class)
                        .putExtra(BrowserActivity.EXTRA_URL, prefs.url()));
            }
        });
        findViewById(R.id.btn_permission).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestOverlayPermission(); }
        });

        findViewById(R.id.btn_overlay).requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void openOverlay() {
        save();
        if (!Prefs.canDrawOverlays(this)) {
            requestOverlayPermission();
            return;
        }
        OverlayService.show(this, prefs.url());
        // Vai para a tela inicial para mostrar a página por cima dos outros apps.
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void save() {
        String u = Prefs.normalize(url.getText().toString());
        url.setText(u);
        prefs.save(u, size.getSelectedItemPosition(), mode.getSelectedItemPosition(),
                autostart.isChecked());
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        Intent[] tries = {
                new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())),
                new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
        };
        for (Intent i : tries) {
            try {
                startActivity(i);
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) { }
        }
        // Muitas TVs Android não têm essa tela de configuração.
        status.setText("Esta TV não tem a tela de permissão \"Exibir sobre outros apps\".\n"
                + "Libere pelo computador (ADB) com o comando:\n"
                + "adb shell appops set " + getPackageName() + " SYSTEM_ALERT_WINDOW allow");
    }

    private void updateStatus() {
        if (Prefs.canDrawOverlays(this)) {
            status.setText("Permissão de sobreposição: liberada ✔");
        } else {
            status.setText("Permissão de sobreposição: NÃO liberada. Use o botão "
                    + "\"Permitir exibir sobre outros apps\".");
        }
    }

    private ArrayAdapter<String> adapter(String... items) {
        ArrayAdapter<String> a = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(16);
                tv.setPadding(24, 0, 24, 0);
                return tv;
            }
        };
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }
}
