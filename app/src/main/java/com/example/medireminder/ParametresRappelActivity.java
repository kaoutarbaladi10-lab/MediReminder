package com.example.medireminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ParametresRappelActivity extends AppCompatActivity {

    private RadioButton radioNotification, radioAlarme;
    private LinearLayout optionNotification, optionAlarme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres_rappel);

        radioNotification = findViewById(R.id.radioNotification);
        radioAlarme = findViewById(R.id.radioAlarme);
        optionNotification = findViewById(R.id.optionNotification);
        optionAlarme = findViewById(R.id.optionAlarme);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrerMode);

        // Lire le mode actuel
        String modeActuel = ModeRappel.getMode(this);
        if (ModeRappel.MODE_ALARME.equals(modeActuel)) {
            radioAlarme.setChecked(true);
        } else {
            radioNotification.setChecked(true);
        }

        // Rendre toute la carte cliquable
        optionNotification.setOnClickListener(v -> radioNotification.setChecked(true));
        optionAlarme.setOnClickListener(v -> radioAlarme.setChecked(true));

        btnEnregistrer.setOnClickListener(v -> {
            String mode = radioAlarme.isChecked()
                    ? ModeRappel.MODE_ALARME
                    : ModeRappel.MODE_NOTIFICATION;
            ModeRappel.setMode(this, mode);
            Toast.makeText(this, "Mode de rappel enregistré", Toast.LENGTH_SHORT).show();
            finish();
        });

        // ===== BARRE DE NAVIGATION =====
        int[] onglets = {R.id.navAccueil, R.id.navMeds, R.id.navStats, R.id.navPlus};
        for (int onglet : onglets) {
            findViewById(onglet).setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("onglet", onglet);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }
    }
}