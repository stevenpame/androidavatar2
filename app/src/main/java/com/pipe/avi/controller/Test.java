package com.pipe.avi.controller;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.pipe.avi.R;
import com.pipe.avi.model.NextQuestionRequest;
import com.pipe.avi.model.QuestionResponse;
import com.pipe.avi.model.ResultResponse;
import com.pipe.avi.model.RiasecScores;
import com.pipe.avi.network.RetrofitClient;
import com.pipe.avi.network.TestApi;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Test extends AppCompatActivity {

    TextView txtPregunta, txtContador;
    ImageView imgLoader;
    WebView avatarWebView;
    ProgressBar progressTest;

    Button btn5, btn4, btn3, btn2, btn1;

    String sessionId;
    int reporteId;
    int aspiranteId;

    int preguntaId;
    int preguntaActual = 1;
    int totalPreguntas = 10;

    String categoriaActual;

    RiasecScores riasecScores = new RiasecScores();

    Animation fadeIn;
    Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        txtPregunta = findViewById(R.id.txtPregunta);
        txtContador = findViewById(R.id.txtContador);
        imgLoader = findViewById(R.id.imgLoader);
        avatarWebView = findViewById(R.id.avatarWebView);
        progressTest = findViewById(R.id.progressTest);

        btn5 = findViewById(R.id.btn5);
        btn4 = findViewById(R.id.btn4);
        btn3 = findViewById(R.id.btn3);
        btn2 = findViewById(R.id.btn2);
        btn1 = findViewById(R.id.btn1);

        configurarWebView();

        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);

        sessionId = getIntent().getStringExtra("session_id");
        reporteId = getIntent().getIntExtra("reporteId", 0);
        aspiranteId = getIntent().getIntExtra("aspiranteId", 0);

        iniciarRIASEC();
        cargarPregunta();

        btn5.setOnClickListener(v -> responder(5));
        btn4.setOnClickListener(v -> responder(4));
        btn3.setOnClickListener(v -> responder(3));
        btn2.setOnClickListener(v -> responder(2));
        btn1.setOnClickListener(v -> responder(1));
    }

    private void configurarWebView() {
        WebSettings settings = avatarWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        
        avatarWebView.setBackgroundColor(0);
        
        // 🚀 CAMBIO PARA EL ERROR "BAD ALLOC": Forzamos Software para evitar que la GPU Mali falle
        avatarWebView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        avatarWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Simplificamos la URL: Menor calidad para evitar que crashee
                String avatarId = "64b56f8f7c9e5a1b2c3d4e5f"; 
                String rpmUrl = "https://models.readyplayer.me/" + avatarId + ".html?v=1&frameApi&quality=low";
                avatarWebView.evaluateJavascript("loadAvatar('" + rpmUrl + "')", null);
            }
        });
        avatarWebView.loadUrl("file:///android_asset/src/avatar_handler.html");
    }

    private void iniciarRIASEC(){
        riasecScores.setR(0);
        riasecScores.setI(0);
        riasecScores.setA(0);
        riasecScores.setS(0);
        riasecScores.setE(0);
        riasecScores.setC(0);
    }

    private void cargarPregunta(){
        TestApi api = RetrofitClient.getClient().create(TestApi.class);
        NextQuestionRequest request = new NextQuestionRequest(1, riasecScores, sessionId);

        api.nextQuestion(request).enqueue(new Callback<QuestionResponse>() {
            @Override
            public void onResponse(Call<QuestionResponse> call, Response<QuestionResponse> response) {
                if(response.isSuccessful() && response.body()!=null){
                    QuestionResponse pregunta = response.body();
                    preguntaId = pregunta.getId();
                    categoriaActual = pregunta.getCategory();

                    // Formato HTML
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                        txtPregunta.setText(Html.fromHtml(pregunta.getQuestion(), Html.FROM_HTML_MODE_LEGACY));
                    } else {
                        txtPregunta.setText(Html.fromHtml(pregunta.getQuestion()));
                    }

                    txtContador.setText("Pregunta "+preguntaActual+" de "+totalPreguntas);

                    actualizarProgreso();
                    mostrarPregunta();
                    animarBoca(true);
                } else {
                    Toast.makeText(Test.this, "No se pudo cargar pregunta", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<QuestionResponse> call, Throwable t) {
                Toast.makeText(Test.this, "Error cargando pregunta", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void animarBoca(boolean hablar) {
        if (!hablar) {
            avatarWebView.evaluateJavascript("setMouthOpen(0)", null);
            return;
        }
        new Thread(() -> {
            try {
                // Simulación sencilla de habla reduciendo mensajes a la GPU
                for (int i = 0; i < 5; i++) {
                    float open = (i % 2 == 0) ? 0.6f : 0.0f;
                    runOnUiThread(() -> avatarWebView.evaluateJavascript("setMouthOpen(" + open + ")", null));
                    Thread.sleep(200);
                }
                runOnUiThread(() -> avatarWebView.evaluateJavascript("setMouthOpen(0)", null));
            } catch (InterruptedException e) { e.printStackTrace(); }
        }).start();
    }

    private void responder(int valor){
        ocultarPregunta();
        mostrarLoader(true);
        handler.postDelayed(() -> guardarRespuesta(valor), 150);
    }

    private void guardarRespuesta(int valor){
        Map<String,Object> body = new HashMap<>();
        body.put("aspiranteId", aspiranteId);
        body.put("preguntaId", preguntaId);
        body.put("valor", valor);
        body.put("reporteId", reporteId);

        TestApi api = RetrofitClient.getClient().create(TestApi.class);
        api.saveAnswer(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                actualizarRIASEC(valor);
                preguntaActual++;
                if(preguntaActual > totalPreguntas){
                    finalizarTest();
                } else {
                    cargarPregunta();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(Test.this, "Error guardando respuesta", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarPregunta(){
        mostrarLoader(false);
        txtPregunta.setVisibility(View.VISIBLE);
        txtContador.setVisibility(View.VISIBLE);
        btn1.setVisibility(View.VISIBLE);
        btn2.setVisibility(View.VISIBLE);
        btn3.setVisibility(View.VISIBLE);
        btn4.setVisibility(View.VISIBLE);
        btn5.setVisibility(View.VISIBLE);
        txtPregunta.startAnimation(fadeIn);
    }

    private void ocultarPregunta(){
        txtPregunta.setVisibility(View.INVISIBLE);
        txtContador.setVisibility(View.INVISIBLE);
        btn1.setVisibility(View.INVISIBLE);
        btn2.setVisibility(View.INVISIBLE);
        btn3.setVisibility(View.INVISIBLE);
        btn4.setVisibility(View.INVISIBLE);
        btn5.setVisibility(View.INVISIBLE);
    }

    private void actualizarRIASEC(int valor){
        if(categoriaActual != null){
            riasecScores.updateScore(categoriaActual, valor);
        }
    }

    private void actualizarProgreso(){
        int progreso = (preguntaActual * 100) / totalPreguntas;
        ObjectAnimator.ofInt(progressTest, "progress", progreso)
                .setDuration(400)
                .start();
    }

    private void mostrarLoader(boolean mostrar){
        if(mostrar){
            imgLoader.setVisibility(View.VISIBLE);
            Glide.with(this).asGif().load(R.drawable.loader).into(imgLoader);
        } else {
            imgLoader.setVisibility(View.GONE);
        }
    }

    private void finalizarTest(){
        TestApi api = RetrofitClient.getClient().create(TestApi.class);
        Map<String,Object> body = new HashMap<>();
        body.put("reporteId", reporteId);
        body.put("riasec_scores", riasecScores);

        api.finishTest(body).enqueue(new Callback<ResultResponse>() {
            @Override
            public void onResponse(Call<ResultResponse> call, Response<ResultResponse> response) {
                if(response.isSuccessful() && response.body()!=null){
                    ResultResponse resultado = response.body();
                    Intent intent = new Intent(Test.this, Resultados.class);
                    intent.putExtra("resultadoIA", (Serializable) resultado);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onFailure(Call<ResultResponse> call, Throwable t) {
                Toast.makeText(Test.this, "Error finalizando test", Toast.LENGTH_LONG).show();
            }
        });
    }
}