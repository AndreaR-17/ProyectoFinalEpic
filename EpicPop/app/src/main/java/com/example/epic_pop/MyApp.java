package com.example.epic_pop;

import android.app.Application;
import android.content.Intent;
import android.util.Log;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Date;
import java.io.IOException;

public class MyApp extends Application {
    private static final String TAG = "EpicPop";

    @Override
    public void onCreate() {
        super.onCreate();

        // Manejador global para capturar crashes lo antes posible
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                Log.e(TAG, "Uncaught exception (Application-level)", e);
                try {
                    File f = new File(getCacheDir(), "epicpop_crash.log");
                    FileWriter fw = new FileWriter(f, true);
                    PrintWriter pw = new PrintWriter(fw);
                    pw.println("---- " + new Date().toString() + " ----");
                    e.printStackTrace(pw);
                    pw.flush();
                    pw.close();
                } catch (IOException ioe) {
                    Log.e(TAG, "Error saving crash log (app)", ioe);
                }

                try {
                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                } catch (Exception ex) {
                    Log.e(TAG, "Error intentando reiniciar LoginActivity tras crash (app)", ex);
                }

                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(2);
            }
        });
    }
}

