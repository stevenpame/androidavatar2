package com.pipe.avi.controller;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pipe.avi.R;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class RankingProgramas extends AppCompatActivity {

    private Spinner spinner1, spinner2, spinner3;
    private Button btnGuardar;

    private ArrayList<String> programas;
    private int aspiranteId;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking_programas);

        spinner1 = findViewById(R.id.spinnerPrimero);
        spinner2 = findViewById(R.id.spinnerSegundo);
        spinner3 = findViewById(R.id.spinnerTercero);
        btnGuardar = findViewById(R.id.btnGuardarRanking);

        programas = getIntent().getStringArrayListExtra("programas");
        aspiranteId = getIntent().getIntExtra("aspiranteId",0);

        if(programas == null){
            programas = new ArrayList<>();
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_dropdown_item,
                        programas);

        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);
        spinner3.setAdapter(adapter);

        btnGuardar.setOnClickListener(v -> guardarRanking());
    }

    private void guardarRanking(){

        String primero = spinner1.getSelectedItem().toString();
        String segundo = spinner2.getSelectedItem().toString();
        String tercero = spinner3.getSelectedItem().toString();

        if(primero.equals(segundo) || primero.equals(tercero) || segundo.equals(tercero)){

            Toast.makeText(this,
                    "No puedes repetir programas",
                    Toast.LENGTH_LONG).show();
            return;
        }

        new Thread(() -> {

            try{

                URL url = new URL("https://avibackcopia2-production.up.railway.app/api/ranking");

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type","application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();

                json.put("aspiranteId", aspiranteId);
                json.put("primer_puesto", primero);
                json.put("segundo_puesto", segundo);
                json.put("tercer_puesto", tercero);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int response = conn.getResponseCode();

                runOnUiThread(() -> {

                    if(response == 200 || response == 201){

                        Toast.makeText(RankingProgramas.this,
                                "Ranking guardado correctamente",
                                Toast.LENGTH_LONG).show();

                        finish();

                    }else{

                        Toast.makeText(RankingProgramas.this,
                                "Error al guardar ranking",
                                Toast.LENGTH_LONG).show();
                    }

                });

            }catch (Exception e){

                runOnUiThread(() ->
                        Toast.makeText(RankingProgramas.this,
                                "Error de conexión",
                                Toast.LENGTH_LONG).show());
            }

        }).start();
    }
}