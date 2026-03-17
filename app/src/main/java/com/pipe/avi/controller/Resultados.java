package com.pipe.avi.controller;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pipe.avi.R;
import com.pipe.avi.model.ResultResponse;

import java.util.ArrayList;
import java.util.List;

public class Resultados extends AppCompatActivity {

    private TextView txtPuntajes;
    private WebView avatarWebView;
    private LinearLayout layoutRecomendaciones;

    private Button btnVerMapa;
    private ImageButton btnhome, btnusuario, btnmap;

    private ArrayList<String> programNames = new ArrayList<>();
    private Animation fadeIn, slideUp, zoomIn;

    @SuppressLint({"MissingInflatedId", "SetJavaScriptEnabled"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultados);

        txtPuntajes = findViewById(R.id.txtPuntajes);
        avatarWebView = findViewById(R.id.avatarWebView);
        layoutRecomendaciones = findViewById(R.id.layoutRecomendaciones);
        btnVerMapa = findViewById(R.id.btnVerMapa);
        btnhome = findViewById(R.id.btnhome);
        btnusuario = findViewById(R.id.btnusuario);
        btnmap = findViewById(R.id.btnmap);

        AvatarHelper.setupAvatar(avatarWebView);

        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);

        btnhome.setOnClickListener(v -> finish());
        btnusuario.setOnClickListener(v -> startActivity(new Intent(Resultados.this, User.class)));

        btnVerMapa.setOnClickListener(v -> {
            if (programNames != null && !programNames.isEmpty()) {
                Intent intent = new Intent(Resultados.this, InfoProgramas.class);
                intent.putStringArrayListExtra("programas", programNames);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Cargando recomendaciones...", Toast.LENGTH_SHORT).show();
            }
        });

        ResultResponse resultado = (ResultResponse) getIntent().getSerializableExtra("resultadoIA");
        if(resultado == null){
            Toast.makeText(this, "No se recibieron resultados", Toast.LENGTH_LONG).show();
            return;
        }

        mostrarResultados(resultado);
        
        avatarWebView.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                AvatarHelper.setSpeaking(avatarWebView, true);
                avatarWebView.postDelayed(() -> AvatarHelper.setSpeaking(avatarWebView, false), 3000);
                v.performClick();
            }
            return false;
        });
    }

    private void mostrarResultados(ResultResponse result){
        layoutRecomendaciones.removeAllViews();
        programNames.clear();

        ResultResponse.Reporte reporte = result.getReporte();
        if (reporte != null) {
            txtPuntajes.setText(
                    "Realista: "+reporte.getPuntajeR()+"\n"+
                    "Investigador: "+reporte.getPuntajeI()+"\n"+
                    "Artístico: "+reporte.getPuntajeA()+"\n"+
                    "Social: "+reporte.getPuntajeS()+"\n"+
                    "Emprendedor: "+reporte.getPuntajeE()+"\n"+
                    "Convencional: "+reporte.getPuntajeC()
            );
        }

        txtPuntajes.startAnimation(fadeIn);
        AvatarHelper.setSpeaking(avatarWebView, true);
        avatarWebView.postDelayed(() -> AvatarHelper.setSpeaking(avatarWebView, false), 4000);

        if(result.getResultadoIA() != null && result.getResultadoIA().getRecommendations() != null){
            new android.os.Handler().postDelayed(() -> {
                List<ResultResponse.Recommendation> recomendaciones = result.getResultadoIA().getRecommendations();
                int limite = Math.min(3, recomendaciones.size());
                int delay = 0;

                for(int i = 0; i < limite; i++){
                    ResultResponse.Recommendation rec = recomendaciones.get(i);
                    programNames.add(rec.getName());
                    final int finalDelay = delay;
                    new android.os.Handler().postDelayed(() -> agregarTarjetaPrograma(rec.getName()), finalDelay);
                    delay += 250;
                }
            }, 1200);
        }

        btnVerMapa.setVisibility(View.VISIBLE);
        btnVerMapa.startAnimation(slideUp);
    }

    private void agregarTarjetaPrograma(String nombre){
        View view = LayoutInflater.from(this).inflate(R.layout.item_recomendacion, layoutRecomendaciones,false);
        TextView txtNombre = view.findViewById(R.id.txtNombre);
        TextView txtNivel = view.findViewById(R.id.txtNivel);

        txtNombre.setText(nombre);
        String nivel = (nombre.toLowerCase().contains("tecnico") || nombre.toLowerCase().contains("técnico")) ? "Nivel: Técnico" : "Nivel: Tecnólogo";
        txtNivel.setText(nivel);

        view.startAnimation(zoomIn);
        layoutRecomendaciones.addView(view);
    }
}