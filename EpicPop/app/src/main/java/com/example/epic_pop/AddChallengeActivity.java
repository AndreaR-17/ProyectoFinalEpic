package com.example.epic_pop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.epic_pop.database.EpicPopDatabase;
import com.example.epic_pop.models.Reto;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Collections;
import com.example.epic_pop.network.WebhookHelper;

public class AddChallengeActivity extends AppCompatActivity {

    private static final String TAG = "EpicPop";
    private EditText etTitle, etDescription;
    private Spinner spinnerCategory, spinnerDifficulty;
    private Button btnSaveReto;
    private TextInputLayout tilTitle, tilDescription;
    private EpicPopDatabase database;
    private ExecutorService executor;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "AddChallengeActivity iniciando...");

        try {
            setContentView(R.layout.activity_add_challenge);

            database = EpicPopDatabase.getDatabase(this);
            executor = Executors.newSingleThreadExecutor();
            getUserId();

            initViews();
            setupSpinners();
            setupClickListeners();

        } catch (Exception e) {
            Log.e(TAG, "Error en AddChallengeActivity onCreate", e);
        }
    }

    private void getUserId() {
        SharedPreferences prefs = getSharedPreferences("epic_pop_prefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);
    }

    private void initViews() {
        try {
            etTitle = findViewById(R.id.et_reto_title);
            etDescription = findViewById(R.id.et_reto_description);
            spinnerCategory = findViewById(R.id.spinner_category);
            spinnerDifficulty = findViewById(R.id.spinner_difficulty);
            btnSaveReto = findViewById(R.id.btn_save_reto);
            tilTitle = findViewById(R.id.til_reto_title);
            tilDescription = findViewById(R.id.til_reto_description);
        } catch (Exception e) {
            Log.e(TAG, "Error inicializando vistas en AddChallengeActivity", e);
        }
    }

    private void setupSpinners() {
        try {
            // Configurar spinner de categorías
            List<String> categories = Arrays.asList("Deportes", "Estudio", "Ecología", "Salud", "Creatividad");
            ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
            spinnerCategory.setAdapter(categoryAdapter);

            // Configurar spinner de dificultad
            List<String> difficulties = Arrays.asList("Fácil", "Medio", "Difícil");
            ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, difficulties);
            spinnerDifficulty.setAdapter(difficultyAdapter);
        } catch (Exception e) {
            Log.e(TAG, "Error configurando spinners", e);
        }
    }

    private void setupClickListeners() {
        try {
            btnSaveReto.setOnClickListener(v -> attemptSaveReto());
            findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        } catch (Exception e) {
            Log.e(TAG, "Error configurando click listeners", e);
        }
    }

    private void attemptSaveReto() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String difficulty = spinnerDifficulty.getSelectedItem().toString();

        // Limpiar errores previos
        tilTitle.setError(null);
        tilDescription.setError(null);

        // Validaciones
        if (TextUtils.isEmpty(title)) {
            tilTitle.setError("El título es requerido");
            etTitle.requestFocus();
            return;
        }

        if (title.length() < 3) {
            tilTitle.setError("El título debe tener al menos 3 caracteres");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("La descripción es requerida");
            etDescription.requestFocus();
            return;
        }

        // Guardar reto usando ExecutorService
        saveReto(title, description, category, difficulty);
    }

    private void saveReto(String title, String description, String category, String difficulty) {
        btnSaveReto.setEnabled(false);
        btnSaveReto.setText("Guardando...");

        executor.execute(() -> {
            boolean success = false;
            try {
                Reto reto = new Reto(userId, title, description, difficulty, category);
                long result = database.retoDao().insertReto(reto);
                success = result > 0;

                Log.d(TAG, "Reto guardado con ID: " + result);

                // Si se guardó exitosamente, notificar al MainActivity para sincronizar
                if (success) {
                    // Preparar datos para enviar de vuelta al MainActivity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("nuevo_reto_creado", true);
                    resultIntent.putExtra("reto_title", title);
                    setResult(RESULT_OK, resultIntent);

                    // --- Enviar datos al webhook de n8n ---
                    try {
                        // Obtener username desde SharedPreferences
                        SharedPreferences prefs = getSharedPreferences("epic_pop_prefs", MODE_PRIVATE);
                        String username = prefs.getString("username", "Usuario");

                        // Calcular stats por día para los últimos 7 días (incluye hoy)
                        List<WebhookHelper.DayStatsPayload> stats = new ArrayList<>();
                        long now = System.currentTimeMillis();
                        Calendar cal = Calendar.getInstance();
                        cal.setTimeInMillis(now);
                        cal.set(Calendar.HOUR_OF_DAY, 0);
                        cal.set(Calendar.MINUTE, 0);
                        cal.set(Calendar.SECOND, 0);
                        cal.set(Calendar.MILLISECOND, 0);

                        // Cargar todos los retos del usuario una sola vez
                        List<Reto> allRetos = database.retoDao().getRetosByUserId(userId);

                        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
                            Calendar dayStart = (Calendar) cal.clone();
                            dayStart.add(Calendar.DATE, -daysAgo);
                            long start = dayStart.getTimeInMillis();
                            long end = start + 24L * 60L * 60L * 1000L - 1L;

                            int completed = 0;
                            int pending = 0;
                            int inProgress = 0;

                            for (Reto r : allRetos) {
                                // Completed: basado en completedDate si existe
                                String cd = r.getCompletedDate();
                                if (cd != null) {
                                    try {
                                        long cdMillis = Long.parseLong(cd);
                                        if (cdMillis >= start && cdMillis <= end) completed++;
                                    } catch (NumberFormatException ignored) {}
                                }

                                // Pending/In Progress: basados en createdDate y status
                                String created = r.getCreatedDate();
                                if (created != null) {
                                    try {
                                        long cr = Long.parseLong(created);
                                        if (cr >= start && cr <= end) {
                                            String st = r.getStatus();
                                            if (st == null) st = "";
                                            if (st.equalsIgnoreCase("Pendiente")) pending++;
                                            else if (st.equalsIgnoreCase("En Progreso")) inProgress++;
                                        }
                                    } catch (NumberFormatException ignored) {}
                                }
                            }

                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                            String dateStr = sdf.format(new Date(start));
                            stats.add(new WebhookHelper.DayStatsPayload(dateStr, completed, pending, inProgress));
                        }

                        // URL de webhook proporcionada (puedes moverla a configuración)
                        String webhookUrl = "https://primary-production-07e9f.up.railway.app/webhook/975f5866-b680-4dee-a056-0d21e09bafa6";

                        // Enviar (sin bloquear el hilo principal; estamos en executor)
                        boolean posted = WebhookHelper.postStats(webhookUrl, username, Collections.singletonList(title), stats);
                        Log.d(TAG, "Webhook enviado: " + posted);
                    } catch (Exception e) {
                        Log.e(TAG, "Error preparando o enviando webhook", e);
                    }

                }

            } catch (Exception e) {
                Log.e(TAG, "Error guardando reto", e);
            }

            // Volver al hilo principal
            final boolean finalSuccess = success;
            runOnUiThread(() -> {
                btnSaveReto.setEnabled(true);
                btnSaveReto.setText("Guardar Reto");

                if (finalSuccess) {
                    Toast.makeText(AddChallengeActivity.this, "¡Reto creado exitosamente!", Toast.LENGTH_SHORT).show();
                    finish(); // Esto activará onActivityResult en MainActivity
                } else {
                    Toast.makeText(AddChallengeActivity.this, "Error al crear el reto", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}
