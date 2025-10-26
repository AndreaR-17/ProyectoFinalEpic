package com.example.epic_pop;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Date;
import java.io.IOException;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "EpicPop";
    private static final int SPLASH_DURATION = 2000; // 2 segundos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "SplashActivity iniciando...");

        // Manejador global de excepciones para capturar crashes al inicio y guardar stacktrace
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                Log.e(TAG, "Uncaught exception", e);
                try {
                    File f = new File(getCacheDir(), "epicpop_crash.log");
                    FileWriter fw = new FileWriter(f, true);
                    PrintWriter pw = new PrintWriter(fw);
                    pw.println("---- " + new Date().toString() + " ----");
                    e.printStackTrace(pw);
                    pw.flush();
                    pw.close();
                } catch (IOException ioe) {
                    Log.e(TAG, "Error saving crash log", ioe);
                }

                try {
                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                } catch (Exception ex) {
                    Log.e(TAG, "Error intentando reiniciar LoginActivity tras crash", ex);
                }

                // Terminar proceso
                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(2);
            }
        });

        try {
            setContentView(R.layout.activity_splash);
            Log.d(TAG, "Layout del splash cargado exitosamente");

            // Navegar a LoginActivity después del splash usando Handler moderno
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    Log.d(TAG, "Navegando a LoginActivity...");
                    Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    Log.e(TAG, "Error navegando a LoginActivity", e);
                }
            }, SPLASH_DURATION);

        } catch (Exception e) {
            Log.e(TAG, "Error en SplashActivity onCreate", e);
            // Si hay error, ir directamente al login sin delay
            try {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } catch (Exception e2) {
                Log.e(TAG, "Error crítico en fallback", e2);
            }
        }
    }
}
