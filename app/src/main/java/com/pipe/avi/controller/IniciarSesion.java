package com.pipe.avi.controller;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.transition.platform.MaterialFadeThrough;
import com.pipe.avi.R;
import com.pipe.avi.model.LoginRequest;
import com.pipe.avi.model.LoginResponse;
import com.pipe.avi.network.ApiClient;
import com.pipe.avi.network.AspirantesApi;
import com.pipe.avi.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IniciarSesion extends AppCompatActivity {

    private Button btniniciosesion;
    private EditText edtId, edtPass;
    private ProgressBar progressLogin;

    private View burbujaContainer;
    private View cardLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        /* TRANSICIÓN MATERIAL DESIGN */
        getWindow().setEnterTransition(new MaterialFadeThrough());
        getWindow().setExitTransition(new MaterialFadeThrough());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iniciar_sesion);

        // INICIALIZAR API CLIENTS
        ApiClient.init(this);
        RetrofitClient.init(this);

        btniniciosesion = findViewById(R.id.btniniciosesion);
        edtId = findViewById(R.id.edtId);
        edtPass = findViewById(R.id.edtPass);
        progressLogin = findViewById(R.id.progressLogin);

        burbujaContainer = findViewById(R.id.burbujaContainer);
        cardLogin = findViewById(R.id.cardLogin);

        Animation zoom = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        Animation slide = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        Animation fade = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation press = AnimationUtils.loadAnimation(this, R.anim.boton_press);

        if (burbujaContainer != null) burbujaContainer.startAnimation(zoom);
        if (cardLogin != null) cardLogin.startAnimation(slide);

        edtId.postDelayed(() -> edtId.startAnimation(fade), 200);
        edtPass.postDelayed(() -> edtPass.startAnimation(fade), 350);
        btniniciosesion.postDelayed(() -> btniniciosesion.startAnimation(fade), 500);

        btniniciosesion.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) v.startAnimation(press);
            return false;
        });

        btniniciosesion.setOnClickListener(v -> loginAspirante());
    }

    private void loginAspirante() {
        String idTexto = edtId.getText().toString().trim();
        String password = edtPass.getText().toString().trim();

        if (idTexto.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        btniniciosesion.setEnabled(false);
        progressLogin.setVisibility(View.VISIBLE);

        LoginRequest loginRequest = new LoginRequest(Integer.parseInt(idTexto), password);
        AspirantesApi api = ApiClient.getClient().create(AspirantesApi.class);
        
        api.loginAspirante(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                btniniciosesion.setEnabled(true);
                progressLogin.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.isSuccess()) {
                        
                        // 🔑 GUARDAR TOKEN DE FORMA UNIFICADA
                        SharedPreferences prefs = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("TOKEN", loginResponse.getToken()); // Clave UNIFICADA: TOKEN
                        editor.putInt("aspiranteId", Integer.parseInt(idTexto));
                        editor.apply();

                        Intent intent = new Intent(IniciarSesion.this, Principal.class);
                        intent.putExtra("aspiranteId", Integer.parseInt(idTexto));
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(IniciarSesion.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btniniciosesion.setEnabled(true);
                progressLogin.setVisibility(View.GONE);
                Toast.makeText(IniciarSesion.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}