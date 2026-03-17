package com.pipe.avi.controller;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebView;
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

    private static final String TAG = "PRETEST_FLOW";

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

        AvatarHelper.setupAvatar(avatarWebView);

        findViewById(R.id.main).startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        btnContinuarTest.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.boton_press));
            validarYIniciarFlujo();
        });
    }

    private void validarYIniciarFlujo() {
        if (aspiranteId == 0) {
            Toast.makeText(this, "Error: aspiranteId no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validación simple de campos
        if (pregunta1.getText().toString().trim().isEmpty() || 
            pregunta2.getText().toString().trim().isEmpty() ||
            pregunta3.getCheckedRadioButtonId() == -1 ||
            pregunta4.getCheckedRadioButtonId() == -1 ||
            pregunta5.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Por favor responde todas las preguntas", Toast.LENGTH_SHORT).show();
            return;
        }

        btnContinuarTest.setEnabled(false);
        progressContinuar.setVisibility(View.VISIBLE);
        
        // PRIMER PASO: Crear el reporte en el servidor
        crearReporte();
    }

    private void crearReporte() {
        Log.d(TAG, "Paso 1: Creando reporte para aspiranteId: " + aspiranteId);
        
        Map<String, Object> body = new HashMap<>();
        body.put("aspiranteId", aspiranteId);

        TestApi api = ApiClient.getClient().create(TestApi.class);
        api.startTest(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Intentamos obtener el ID en ambos formatos comunes
                    Object idObj = response.body().get("reporteId");
                    if (idObj == null) idObj = response.body().get("reporte_id");

                    if (idObj instanceof Number) {
                        int reporteId = ((Number) idObj).intValue();
                        Log.d(TAG, "Reporte creado exitosamente. ID: " + reporteId);
                        
                        // SEGUNDO PASO: Solo si tenemos reporteId, enviamos el pretest
                        enviarPretest(reporteId);
                    } else {
                        errorUI("El servidor no devolvió un ID de reporte válido");
                    }
                } else {
                    Log.e(TAG, "Error en startTest: " + response.code());
                    errorUI("Error al iniciar el test en el servidor");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e(TAG, "Falla de red en startTest", t);
                errorUI("Error de conexión");
            }
        });
    }

    private void enviarPretest(int reporteId) {
        Log.d(TAG, "Paso 2: Enviando respuestas del pretest para reporteId: " + reporteId);

        String r3 = ((RadioButton) findViewById(pregunta3.getCheckedRadioButtonId())).getText().toString();
        String r4 = ((RadioButton) findViewById(pregunta4.getCheckedRadioButtonId())).getText().toString();
        String r5 = ((RadioButton) findViewById(pregunta5.getCheckedRadioButtonId())).getText().toString();

        List<String> answers = new ArrayList<>();
        answers.add(pregunta1.getText().toString().trim());
        answers.add(pregunta2.getText().toString().trim());
        answers.add(r3); answers.add(r4); answers.add(r5);

        Map<String, Object> body = new HashMap<>();
        body.put("aspiranteId", aspiranteId);
        body.put("reporteId", reporteId);
        body.put("answers", answers);

        TestApi api = ApiClient.getClient().create(TestApi.class);
        api.pretest(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String sessionId = (String) response.body().get("session_id");
                    Log.d(TAG, "Pretest completado. Sesión: " + sessionId);

                    Intent intent = new Intent(PretestActivity.this, Test.class);
                    intent.putExtra("session_id", sessionId);
                    intent.putExtra("reporteId", reporteId);
                    intent.putExtra("aspiranteId", aspiranteId);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                } else {
                    Log.e(TAG, "Error en pretest call: " + response.code());
                    errorUI("Error al guardar las respuestas del pretest");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                errorUI("Error de conexión al enviar respuestas");
            }
        });
    }

    private void errorUI(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
        btnContinuarTest.setEnabled(true);
        progressContinuar.setVisibility(View.GONE);
    }
}