package com.app.pocketticket;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long DURACION_SPLASH_MS = 3500L;

    private final Handler manejador = new Handler(Looper.getMainLooper());

    private final Runnable abrirPrincipal = new Runnable() {
        @Override
        public void run() {
            if (isFinishing()) {
                return;
            }
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        manejador.postDelayed(abrirPrincipal, DURACION_SPLASH_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        manejador.removeCallbacks(abrirPrincipal);
    }
}
