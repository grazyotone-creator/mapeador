package com.exemplo.mapeador;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        Button acc = new Button(this);
        acc.setText("1. Ativar acessibilidade");
        acc.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(acc);

        TextView t = new TextView(this);
        t.setText("2. Toque no jogo para abrir:");
        root.addView(t);

        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(q, 0);
        List<String> nomes = new ArrayList<>();
        for (ResolveInfo r : apps) nomes.add(r.loadLabel(getPackageManager()).toString());

        ListView lista = new ListView(this);
        lista.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nomes));
        lista.setOnItemClickListener((p, v, i, id) -> {
            String pkg = apps.get(i).activityInfo.packageName;
            getSharedPreferences("map", MODE_PRIVATE).edit().putString("jogo", pkg).apply();
            Intent abrir = getPackageManager().getLaunchIntentForPackage(pkg);
            if (abrir != null) startActivity(abrir);
        });
        root.addView(lista);
        setContentView(root);
    }
}
