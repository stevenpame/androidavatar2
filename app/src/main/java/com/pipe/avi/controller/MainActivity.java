package com.pipe.avi.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.pipe.avi.R;
import com.pipe.avi.network.RetrofitClient;

public class MainActivity extends AppCompatActivity {

    Button btniniciosesion, btnregistro;
    TextView titulo;
    ImageView gato;
    CardView cardBotones;
    Animation animBoton, animTitulo, animGato, animCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // INICIALIZACIÓN CRÍTICA DE RETROFIT
        RetrofitClient.init(this);

        btniniciosesion = findViewById(R.id.btniniciosesion);
        btnregistro = findViewById(R.id.btnregistro);
        titulo = findViewById(R.id.textView);
        gato = findViewById(R.id.gato);
        cardBotones = findViewById(R.id.cardBotones);

        animBoton = AnimationUtils.loadAnimation(this, R.anim.boton_press);
        animTitulo = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        animGato = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        animCard = AnimationUtils.loadAnimation(this, R.anim.slide_up);

        titulo.startAnimation(animTitulo);
        gato.startAnimation(animGato);
        cardBotones.startAnimation(animCard);

        btniniciosesion.setOnClickListener(v -> {
            v.startAnimation(animBoton);
            startActivity(new Intent(this, IniciarSesion.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnregistro.setOnClickListener(v -> {
            v.startAnimation(animBoton);
            startActivity(new Intent(this, Registro.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}