package com.pipe.avi.controller;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pipe.avi.R;
import com.pipe.avi.network.ApiClient;
import com.pipe.avi.network.TestApi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PretestActivity extends AppCompatActivity {

    Button btnContinuarTest;
    ProgressBar progressContinuar;
    WebView avatarWebView;

    EditText pregunta1, pregunta2;
    RadioGroup pregunta3, pregunta4, pregunta5;

    int aspiranteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pretest);

        // 1. IMPORTANTE: Inicializar ApiClient para evitar el error 401
        ApiClient.init(this);

        aspiranteId = getIntent().getIntExtra("aspiranteId", 0);

        btnContinuarTest = findViewById(R.id.btnContinuarTest);
        progressContinuar = findViewById(R.id.progressContinuar);
        avatarWebView = findViewById(R.id.avatarWebView);

        pregunta1 = findViewById(R.id.pregunta1);
        pregunta2 = findViewById(R.id.pregunta2);
        pregunta3 = findViewById(R.id.pregunta3);
        pregunta4 = findViewById(R.id.pregunta4);
        pregunta5 = findViewById(R.id.pregunta5);

        configurarWebView();

        // Animación de entrada
        findViewById(R.id.main).startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        btnContinuarTest.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.boton_press));
            validarYContinuar();
        });
    }

    private void configurarWebView() {
        WebSettings settings = avatarWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true); // Requerido para 3D
        settings.setAllowFileAccess(true);
        
        // Optimizar para 3D
        avatarWebView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        avatarWebView.setBackgroundColor(0); // Transparente

        avatarWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // ID de avatar público de ejemplo para pruebas
                String avatarId = "64b56f8f7c9e5a1b2c3d4e5f"; 
                String rpmUrl = "https://models.readyplayer.me/" + avatarId + ".html?v=1&quality=low";
                avatarWebView.evaluateJavascript("loadAvatar('" + rpmUrl + "')", null);
                animarBoca(true);
            }
        });
        avatarWebView.loadUrl("file:///android_asset/src/avatar_handler.html");
    }

    private void animarBoca(boolean hablar) {
        if (!hablar) {
            avatarWebView.evaluateJavascript("setMouthOpen(0)", null);
            return;
        }
        new Thread(() -> {
            try {
                for (int i = 0; i < 15; i++) {
                    float open = (i % 2 == 0) ? 0.6f : 0.1f;
                    runOnUiThread(() -> avatarWebView.evaluateJavascript("setMouthOpen(" + open + ")", null));
                    Thread.sleep(150);
                }
                runOnUiThread(() -> avatarWebView.evaluateJavascript("setMouthOpen(0)", null));
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }

    // ... (Mantener métodos validarYContinuar, crearReporte y enviarPretest iguales)
    private void validarYContinuar() {
        if (aspiranteId == 0) {
            Toast.makeText(this,"Error aspiranteId",Toast.LENGTH_LONG).show();
            return;
        }
        boolean valido = true;
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        if (pregunta1.getText().toString().trim().isEmpty()) { pregunta1.setError("Obligatorio"); pregunta1.startAnimation(shake); valido = false; }
        if (pregunta2.getText().toString().trim().isEmpty()) { pregunta2.setError("Obligatorio"); pregunta2.startAnimation(shake); valido = false; }
        if (pregunta3.getCheckedRadioButtonId() == -1){ pregunta3.startAnimation(shake); valido = false; }
        if (pregunta4.getCheckedRadioButtonId() == -1){ pregunta4.startAnimation(shake); valido = false; }
        if (pregunta5.getCheckedRadioButtonId() == -1){ pregunta5.startAnimation(shake); valido = false; }
        if(!valido){ Toast.makeText(this,"Responde todas las preguntas",Toast.LENGTH_LONG).show(); return; }
        btnContinuarTest.setEnabled(false);
        progressContinuar.setVisibility(View.VISIBLE);
        crearReporte();
    }

    private void crearReporte(){
        Map<String,Object> body = new HashMap<>();
        body.put("aspiranteId",aspiranteId);
        TestApi api = ApiClient.getClient().create(TestApi.class);
        api.startTest(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if(response.isSuccessful() && response.body()!=null){
                    Number reporteNumber = (Number) response.body().get("reporteId");
                    if(reporteNumber != null) enviarPretest(reporteNumber.intValue());
                } else { errorUI("Error 401 o Servidor"); }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) { errorUI("Error conexión"); }
        });
    }

    private void enviarPretest(int reporteId){
        String r3 = ((RadioButton)findViewById(pregunta3.getCheckedRadioButtonId())).getText().toString();
        String r4 = ((RadioButton)findViewById(pregunta4.getCheckedRadioButtonId())).getText().toString();
        String r5 = ((RadioButton)findViewById(pregunta5.getCheckedRadioButtonId())).getText().toString();
        List<String> answers = new ArrayList<>();
        answers.add(pregunta1.getText().toString().trim());
        answers.add(pregunta2.getText().toString().trim());
        answers.add(r3); answers.add(r4); answers.add(r5);
        Map<String,Object> body = new HashMap<>();
        body.put("aspiranteId",aspiranteId);
        body.put("reporteId",reporteId);
        body.put("answers",answers);
        TestApi api = ApiClient.getClient().create(TestApi.class);
        api.pretest(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if(response.isSuccessful() && response.body()!=null){
                    String sessionId = (String) response.body().get("session_id");
                    Intent intent = new Intent(PretestActivity.this, Test.class);
                    intent.putExtra("session_id",sessionId);
                    intent.putExtra("reporteId",reporteId);
                    intent.putExtra("aspiranteId",aspiranteId);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                } else { errorUI("Error al enviar pretest"); }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) { errorUI("Error conexión"); }
        });
    }

    private void errorUI(String mensaje){
        Toast.makeText(PretestActivity.this,mensaje,Toast.LENGTH_LONG).show();
        btnContinuarTest.setEnabled(true);
        progressContinuar.setVisibility(View.GONE);
    }
}