package com.zidoo.launchergold;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    private final int GOLD = 0xFFFFD700;
    private final int WHITE = 0xFFFFF4D5;

    private final String[] titles = {
        "COLEÇÃO DE FILMES",
        "CINEMA GOLD",
        "CINEMA TRAILERS",
        "GLASS COVERS",
        "HDs EXTERNOS",
        "CONFIGURAÇÕES",
        "APLICATIVOS",
        "ZIDOO ORIGINAL"
    };

    private final String[] subtitles = {
        "Home Theater 5.0",
        "Cinema dourado",
        "Cinema vermelho",
        "Capas personalizadas",
        "Filmes e arquivos",
        "Ajustes do sistema",
        "Todos os aplicativos",
        "Tela inicial original"
    };

    private int selected = 0;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        immersive();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(32), dp(18), dp(32), dp(14));

        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFF252016, Color.BLACK, 0xFF100D07}
        ));

        TextView header = text(
            "ZIDOO LAUNCHER GOLD", 38, GOLD
        );

        header.setTypeface(
            Typeface.SERIF, Typeface.BOLD
        );

        root.addView(header);

        TextView sub = text(
            "HOME CINEMA • PREMIUM COLLECTION",
            15, WHITE
        );

        root.addView(sub);

        View line = new View(this);
        line.setBackgroundColor(GOLD);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, dp(2));

        lp.setMargins(0, dp(12), 0, dp(12));
        root.addView(line, lp);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);

        root.addView(grid,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        LinearLayout first = null;

        for (int r = 0; r < 2; r++) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            grid.addView(row,
                new LinearLayout.LayoutParams(-1, 0, 1)
            );

            for (int c = 0; c < 4; c++) {

                final int index = r * 4 + c;

                LinearLayout tile =
                    new LinearLayout(this);

                tile.setOrientation(
                    LinearLayout.VERTICAL
                );

                tile.setGravity(Gravity.CENTER);
                tile.setPadding(
                    dp(8), dp(8), dp(8), dp(8)
                );

                tile.setFocusable(true);
                tile.setClickable(true);
                tile.setBackground(frame(false));

                TextView number = text(
                    "0" + (index + 1), 28, GOLD
                );

                TextView title = text(
                    titles[index], 21, WHITE
                );

                title.setTypeface(
                    Typeface.DEFAULT, Typeface.BOLD
                );

                TextView subtitle = text(
                    subtitles[index], 14, GOLD
                );

                tile.addView(number);
                tile.addView(title);
                tile.addView(subtitle);

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(
                        0, -1, 1
                    );

                p.setMargins(
                    dp(6), dp(6), dp(6), dp(6)
                );

                row.addView(tile, p);

                tile.setOnFocusChangeListener(
                    (v, focused) -> {
                        v.setBackground(frame(focused));
                        if (focused) selected = index;
                    }
                );

                tile.setOnClickListener(
                    v -> open(index)
                );

                tile.setOnLongClickListener(v -> {
                    choose(index);
                    return true;
                });

                if (index == 0) first = tile;
            }
        }

        TextView footer = text(
            "SETAS: NAVEGAR     •     OK: ABRIR"
            + "     •     SEGURE OK: CONFIGURAR",
            14, GOLD
        );

        root.addView(footer);
        setContentView(root);

        if (first != null) first.requestFocus();
    }

    private int dp(float value) {
        return (int)(value *
            getResources().getDisplayMetrics().density
        + 0.5f);
    }

    private TextView text(
        String value, int size, int color
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(3), 0, dp(3));
        return t;
    }

    private GradientDrawable frame(boolean focused) {

        int[] colors = focused
            ? new int[]{
                0xFF80611C,
                0xFF302000,
                0xFF604515
            }
            : new int[]{
                0xFF282218,
                0xFF080808,
                0xFF17130A
            };

        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            colors
        );

        d.setCornerRadius(dp(14));

        d.setStroke(
            dp(focused ? 4 : 2),
            focused ? 0xFFFFE879 : 0xFFB8860B
        );

        return d;
    }

    private void immersive() {
        getWindow().getDecorView()
            .setSystemUiVisibility(5894);
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) immersive();
    }

    private void open(int index) {

        if (index == 5) {
            try {
                startActivity(new Intent(
                    Settings.ACTION_SETTINGS
                ));
            } catch (Exception e) {
                choose(index);
            }
            return;
        }

        if (index == 6) {
            choose(index);
            return;
        }

        String saved = getSharedPreferences(
            "launcher", MODE_PRIVATE
        ).getString("slot" + index, "");

        if (!saved.isEmpty()) {
            try {
                ComponentName component =
                    ComponentName.unflattenFromString(
                        saved
                    );

                Intent intent = new Intent(
                    Intent.ACTION_MAIN
                );

                intent.setComponent(component);
                intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                );

                startActivity(intent);
                return;

            } catch (Exception e) {
                choose(index);
                return;
            }
        }

        choose(index);
    }

    private void choose(final int index) {

        PackageManager pm = getPackageManager();

        final ArrayList<ResolveInfo> apps =
            new ArrayList<>();

        HashSet<String> seen = new HashSet<>();

        String[] categories = {
            Intent.CATEGORY_LAUNCHER,
            Intent.CATEGORY_LEANBACK_LAUNCHER,
            Intent.CATEGORY_HOME
        };

        for (String category : categories) {

            Intent query = new Intent(
                Intent.ACTION_MAIN
            );

            query.addCategory(category);

            for (ResolveInfo info :
                pm.queryIntentActivities(query, 0)) {

                String pkg =
                    info.activityInfo.packageName;

                String key = pkg + "/" +
                    info.activityInfo.name;

                if (!pkg.equals(getPackageName())
                    && seen.add(key)) {

                    apps.add(info);
                }
            }
        }

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString()
            .compareToIgnoreCase(
                b.loadLabel(pm).toString()
            )
        );

        String[] names = new String[apps.size()];

        for (int i = 0; i < apps.size(); i++) {
            names[i] = apps.get(i)
                .loadLabel(pm).toString();
        }

        new AlertDialog.Builder(this)
            .setTitle(
                index == 6
                ? "Escolher aplicativo"
                : "Configurar: " + titles[index]
            )
            .setItems(names, (dialog, which) -> {

                ResolveInfo info = apps.get(which);

                ComponentName component =
                    new ComponentName(
                        info.activityInfo.packageName,
                        info.activityInfo.name
                    );

                if (index != 6 && index != 5) {
                    getSharedPreferences(
                        "launcher", MODE_PRIVATE
                    ).edit().putString(
                        "slot" + index,
                        component.flattenToString()
                    ).apply();
                }

                try {
                    Intent launch = new Intent(
                        Intent.ACTION_MAIN
                    );

                    launch.setComponent(component);
                    launch.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                    );

                    startActivity(launch);

                } catch (Exception e) {
                    Toast.makeText(
                        this,
                        "Não foi possível abrir",
                        Toast.LENGTH_LONG
                    ).show();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public boolean onKeyDown(int key, KeyEvent event) {

        if (key == KeyEvent.KEYCODE_MENU) {
            choose(selected);
            return true;
        }

        return super.onKeyDown(key, event);
    }
}
