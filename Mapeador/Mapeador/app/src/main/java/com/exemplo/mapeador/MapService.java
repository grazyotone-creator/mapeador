package com.exemplo.mapeador;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.widget.*;

public class MapService extends AccessibilityService {
    private WindowManager wm;
    private Button botao;
    private View editor;
    private String jogo = "";
    private float x = -1, y = -1;

    private SharedPreferences prefs() { return getSharedPreferences("map", MODE_PRIVATE); }

    @Override
    protected void onServiceConnected() { wm = (WindowManager) getSystemService(WINDOW_SERVICE); }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        String pkg = String.valueOf(e.getPackageName());
        String classe = String.valueOf(e.getClassName());
        // ignora as janelas do próprio overlay, teclado e barra do sistema
        if (pkg.equals(getPackageName()) && !classe.endsWith("MainActivity")) return;
        if (pkg.equals("com.android.systemui") || pkg.contains("inputmethod")) return;
        jogo = prefs().getString("jogo", "");
        if (pkg.equals(jogo)) mostrarBotao(); else esconder();
    }

    private WindowManager.LayoutParams params(int w, int h) {
        return new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
    }

    private void mostrarBotao() {
        if (botao != null) return;
        botao = new Button(this);
        botao.setText("Mapear");
        botao.setOnClickListener(v -> { if (editor == null) abrirEditor(); else fecharEditor(); });
        WindowManager.LayoutParams p = params(-2, -2);
        p.gravity = Gravity.TOP | Gravity.START;
        wm.addView(botao, p);
    }

    private void abrirEditor() {
        TextView tv = new TextView(this);
        tv.setText("Toque na posição e depois aperte uma tecla");
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(0xffffffff);
        tv.setBackgroundColor(0x88000000);
        tv.setOnTouchListener((v, ev) -> {
            x = ev.getRawX();
            y = ev.getRawY();
            tv.setText("Agora aperte a tecla");
            return true;
        });
        editor = tv;
        wm.addView(editor, params(-1, -1));
        // recoloca o botão por cima do editor
        wm.removeView(botao);
        botao = null;
        mostrarBotao();
        botao.setText("Fechar");
    }

    private void fecharEditor() {
        if (editor != null) wm.removeView(editor);
        editor = null;
        x = y = -1;
        if (botao != null) botao.setText("Mapear");
    }

    private void esconder() {
        fecharEditor();
        if (botao != null) wm.removeView(botao);
        botao = null;
    }

    @Override
    protected boolean onKeyEvent(KeyEvent k) {
        if (botao == null) return false;
        int c = k.getKeyCode();
        if (c == KeyEvent.KEYCODE_BACK || c == KeyEvent.KEYCODE_HOME
                || c == KeyEvent.KEYCODE_VOLUME_UP || c == KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        String chave = jogo + ":" + c;
        boolean desce = k.getAction() == KeyEvent.ACTION_DOWN && k.getRepeatCount() == 0;

        if (editor != null) {
            if (desce && x >= 0) {
                prefs().edit().putString(chave, x + "," + y).apply();
                x = y = -1;
                Toast.makeText(this, KeyEvent.keyCodeToString(c) + " salva", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        String pos = prefs().getString(chave, null);
        if (pos == null) return false;
        if (desce) {
            String[] s = pos.split(",");
            Path path = new Path();
            path.moveTo(Float.parseFloat(s[0]), Float.parseFloat(s[1]));
            dispatchGesture(new GestureDescription.Builder()
                    .addStroke(new GestureDescription.StrokeDescription(path, 0, 40))
                    .build(), null, null);
        }
        return true;
    }

    @Override
    public void onInterrupt() {}
}
