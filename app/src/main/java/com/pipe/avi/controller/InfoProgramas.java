package com.pipe.avi.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pipe.avi.R;

import java.util.ArrayList;

public class InfoProgramas extends AppCompatActivity {

    TextView txtPrograma1, txtPrograma2, txtPrograma3;
    TextView txtNivel1, txtNivel2, txtNivel3;
    TextView txtDuracion1, txtDuracion2, txtDuracion3;
    TextView txtDescripcion1, txtDescripcion2, txtDescripcion3;

    Button btnMapa;

    ArrayList<String> programas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info_programas);

        txtPrograma1 = findViewById(R.id.txtPrograma1);
        txtPrograma2 = findViewById(R.id.txtPrograma2);
        txtPrograma3 = findViewById(R.id.txtPrograma3);

        txtNivel1 = findViewById(R.id.txtNivel1);
        txtNivel2 = findViewById(R.id.txtNivel2);
        txtNivel3 = findViewById(R.id.txtNivel3);

        txtDuracion1 = findViewById(R.id.txtDuracion1);
        txtDuracion2 = findViewById(R.id.txtDuracion2);
        txtDuracion3 = findViewById(R.id.txtDuracion3);

        txtDescripcion1 = findViewById(R.id.txtDescripcion1);
        txtDescripcion2 = findViewById(R.id.txtDescripcion2);
        txtDescripcion3 = findViewById(R.id.txtDescripcion3);

        btnMapa = findViewById(R.id.btnMapa);

        programas = getIntent().getStringArrayListExtra("programas");

        if(programas != null){

            if(programas.size() > 0){
                llenarPrograma(programas.get(0), txtPrograma1, txtNivel1, txtDuracion1, txtDescripcion1);
            }

            if(programas.size() > 1){
                llenarPrograma(programas.get(1), txtPrograma2, txtNivel2, txtDuracion2, txtDescripcion2);
            }

            if(programas.size() > 2){
                llenarPrograma(programas.get(2), txtPrograma3, txtNivel3, txtDuracion3, txtDescripcion3);
            }
        }

        btnMapa.setOnClickListener(v -> {

            Intent intent = new Intent(InfoProgramas.this, Mapa.class);
            intent.putStringArrayListExtra("programas", programas);
            startActivity(intent);

        });
    }

    private void llenarPrograma(String nombre,
                                TextView txtNombre,
                                TextView txtNivel,
                                TextView txtDuracion,
                                TextView txtDescripcion){

        txtNombre.setText(nombre);

        String nivel;
        String duracion;

        String nombreLower = nombre.toLowerCase();

        if(nombreLower.contains("tecnico") || nombreLower.contains("técnico")){

            nivel = "Nivel: Técnico";
            duracion = "Duración: 2 años";

        }else{

            nivel = "Nivel: Tecnólogo";
            duracion = "Duración: 3 años";
        }

        txtNivel.setText(nivel);
        txtDuracion.setText(duracion);

        txtDescripcion.setText(
                "Este programa de formación en " + nombre +
                        " permite desarrollar habilidades técnicas y prácticas " +
                        "en el área. Durante el proceso formativo aprenderás " +
                        "a aplicar conocimientos tecnológicos, resolver problemas " +
                        "del sector productivo y fortalecer competencias " +
                        "profesionales para tu desarrollo laboral."
        );
    }
}