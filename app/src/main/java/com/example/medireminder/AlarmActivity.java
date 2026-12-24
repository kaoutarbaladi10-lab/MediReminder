package com.example.medireminder;

import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class AlarmActivity extends AppCompatActivity {

    private int medId;
    private String nom, dosage, heure;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null) km.requestDismissKeyguard(this, null);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        setContentView(R.layout.activity_alarm);

        medId = getIntent().getIntExtra("medId", -1);
        nom = getIntent().getStringExtra("nom");
        dosage = getIntent().getStringExtra("dosage");
        heure = getIntent().getStringExtra("heure");

        ((TextView) findViewById(R.id.tvAlarmNom)).setText("" + (nom != null ? nom : ""));
        ((TextView) findViewById(R.id.tvAlarmDosage)).setText(
                (dosage != null ? dosage : "") + " • " + (heure != null ? heure : ""));

        Button btnPris = findViewById(R.id.btnAlarmPris);
        Button btnReporter = findViewById(R.id.btnAlarmReporter);

        btnPris.setOnClickListener(v -> {
            AlarmService.arreter(this);
            annulerNotification();
            marquerCommePris();
            finish();
        });

        btnReporter.setOnClickListener(v -> {
            AlarmService.arreter(this);
            annulerNotification();
            if (medId == -1) {
                Toast.makeText(this, "Impossible de reporter", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            ReminderScheduler.reporter(this, medId, nom, dosage, heure, new PreferencesHelper(this).getSnoozeMinutes());
            Toast.makeText(this, "Rappel reporté plus tard", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void annulerNotification() {
        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.cancel(medId);
    }

    private void marquerCommePris() {
        new Thread(() -> {
            try {
                MedicamentRepository repo = new MedicamentRepository(getApplicationContext());
                Medicament med = repo.getById(medId);
                if (med != null && !med.isPris()) {
                    int nouveauStock = Math.max(0, med.getStock() - 1);
                    med.setPris(true);
                    med.setStock(nouveauStock);
                    repo.update(med);

                    // Mettre à jour le stock sur toutes les lignes du même médicament
                    repo.updateStockParGroupe(med.getNom(), med.getDosage(), med.getFrequence(), nouveauStock);
                }
            } catch (Exception e) {
                Log.e("TEST_ROOM", "Erreur update alarme", e);
            }
        }).start();

        Intent refresh = new Intent("com.example.medireminder.REFRESH_UI");
        refresh.setPackage(getPackageName());
        sendBroadcast(refresh);
    }
}