package com.pipe.avi.controller;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pipe.avi.R;
import com.pipe.avi.model.Programa;
import com.pipe.avi.network.ApiClient;
import com.pipe.avi.network.AspirantesApi;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Mapa extends AppCompatActivity {

    private WebView mapa3dWebView;
    private LinearLayout layoutBotonesRecomendados;
    private Button btnVerMasProgramas;
    private int aspiranteId;
    private ArrayList<String> programasNombresRecomendados;
    private List<Programa> todosLosProgramas = new ArrayList<>();

    private Animation pressAnim;
    private Animation pulseAnim;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);

        mapa3dWebView = findViewById(R.id.mapa3dWebView);
        layoutBotonesRecomendados = findViewById(R.id.layoutBotonesRecomendados);
        btnVerMasProgramas = findViewById(R.id.btnVerMasProgramas);

        aspiranteId = getIntent().getIntExtra("aspiranteId", 0);
        programasNombresRecomendados = getIntent().getStringArrayListExtra("programas");

        // Cargar animaciones
        pressAnim = AnimationUtils.loadAnimation(this, R.anim.boton_press);
        pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse);

        WebSettings webSettings = mapa3dWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);

        mapa3dWebView.addJavascriptInterface(new WebAppInterface(), "Android");
        mapa3dWebView.setWebViewClient(new WebViewClient());
        mapa3dWebView.loadUrl("file:///android_asset/viewer3d.html");

        cargarDatosProgramas();

        // 🔹 Botón VER MAS estático (sin animación de tamaño)
        btnVerMasProgramas.setOnClickListener(v -> {
            Intent intent = new Intent(Mapa.this, Programas.class);
            intent.putExtra("aspiranteId", aspiranteId);
            startActivity(intent);
        });

        findViewById(R.id.btnhome).setOnClickListener(v -> {
            v.startAnimation(pressAnim);
            finish();
        });

        findViewById(R.id.btnusuario).setOnClickListener(v -> {
            v.startAnimation(pressAnim);
            Intent intent = new Intent(Mapa.this, User.class);
            intent.putExtra("aspiranteId", aspiranteId);
            startActivity(intent);
        });
    }

    private void cargarDatosProgramas() {
        AspirantesApi api = ApiClient.getClient().create(AspirantesApi.class);
        api.getProgramas().enqueue(new Callback<List<Programa>>() {
            @Override
            public void onResponse(Call<List<Programa>> call, Response<List<Programa>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    todosLosProgramas = response.body();
                    if (programasNombresRecomendados != null && !programasNombresRecomendados.isEmpty()) {
                        crearBotonesProgramasReales();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Programa>> call, Throwable t) {
                Toast.makeText(Mapa.this, "Error al cargar programas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void crearBotonesProgramasReales() {
        layoutBotonesRecomendados.removeAllViews();

        for (int i = 0; i < programasNombresRecomendados.size(); i++) {
            String nombreRecomendado = programasNombresRecomendados.get(i);
            Programa programaReal = buscarProgramaPorNombre(nombreRecomendado);

            if (programaReal != null) {
                Button btn = new Button(this);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                params.setMargins(30, 15, 30, 15);
                btn.setLayoutParams(params);

                btn.setPadding(10, 10, 10, 10);
                btn.setText(programaReal.getNombre());
                btn.setTextSize(9);
                btn.setAllCaps(false);
                btn.setBackgroundResource(R.drawable.bg_boton_acceso);
                btn.setTextColor(Color.BLACK);

                btn.startAnimation(pulseAnim);
                animarColorBoton(btn);

                btn.setOnClickListener(v -> {
                    v.clearAnimation();
                    v.startAnimation(pressAnim);

                    String urlAR = programaReal.getAr();
                    if (urlAR != null && !urlAR.isEmpty()) {
                        Intent intent = new Intent(Mapa.this, ARActivity.class);
                        intent.putExtra("url_ar", urlAR);
                        intent.putExtra("programa", programaReal.getNombre());
                        intent.putExtra("aspiranteId", aspiranteId);

                        v.postDelayed(() -> startActivity(intent), 200);
                    } else {
                        Toast.makeText(Mapa.this, "Este programa no tiene experiencia AR.", Toast.LENGTH_SHORT).show();
                        v.startAnimation(pulseAnim);
                    }
                });

                layoutBotonesRecomendados.addView(btn);
            }
        }
    }

    private void animarColorBoton(Button btn) {
        int colorDesde = Color.WHITE;
        int colorHacia = Color.parseColor("#90EE90");

        ValueAnimator colorAnimation = ValueAnimator.ofObject(new ArgbEvaluator(), colorDesde, colorHacia);
        colorAnimation.setDuration(2000);
        colorAnimation.setRepeatCount(ValueAnimator.INFINITE);
        colorAnimation.setRepeatMode(ValueAnimator.REVERSE);

        colorAnimation.addUpdateListener(animator -> {
            int color = (int) animator.getAnimatedValue();
            if (btn.getBackground() != null) {
                btn.getBackground().setTint(color);
            }
        });

        colorAnimation.start();
    }

    private Programa buscarProgramaPorNombre(String nombre) {
        for (Programa p : todosLosProgramas) {
            if (p.getNombre() != null && p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
        }
        return null;
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void onModelReady() { }

        @JavascriptInterface
        public void onProgramClicked(String nombre) {
            runOnUiThread(() -> {
                Programa p = buscarProgramaPorNombre(nombre);
                if (p != null && p.getAr() != null && !p.getAr().isEmpty()) {
                    Intent intent = new Intent(Mapa.this, ARActivity.class);
                    intent.putExtra("url_ar", p.getAr());
                    startActivity(intent);
                } else {
                    Toast.makeText(Mapa.this, "Sin experiencia AR disponible.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}