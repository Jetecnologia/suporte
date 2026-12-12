package br.com.jetecnologia.suporte;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * - Ao ligar a TV: abre a sobreposição se "iniciar automaticamente" estiver marcado.
 * - Comandos por ADB:
 *   adb shell am broadcast -n br.com.jetecnologia.suporte/.CommandReceiver -a br.com.jetecnologia.suporte.SHOW --es url "https://site"
 *   adb shell am broadcast -n br.com.jetecnologia.suporte/.CommandReceiver -a br.com.jetecnologia.suporte.HIDE
 */
public class CommandReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;
        switch (action) {
            case Intent.ACTION_BOOT_COMPLETED:
            case "android.intent.action.QUICKBOOT_POWERON":
                if (new Prefs(context).autostart() && Prefs.canDrawOverlays(context)) {
                    OverlayService.show(context, null);
                }
                break;
            case OverlayService.ACTION_SHOW:
                OverlayService.show(context, intent.getStringExtra(OverlayService.EXTRA_URL));
                break;
            case OverlayService.ACTION_HIDE:
                OverlayService.hide(context);
                break;
        }
    }
}
