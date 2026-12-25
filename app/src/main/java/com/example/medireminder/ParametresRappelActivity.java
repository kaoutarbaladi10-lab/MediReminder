package com.example.medireminder;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ParametresRappelActivity extends AppCompatActivity {

    private TextView checkNotification, checkAlarme;
    private LinearLayout optionNotification, optionAlarme;
    private String modeSelectionne = ModeRappel.MODE_NOTIFICATION;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres_rappel);

        optionNotification = findViewById(R.id.optionNotification);
        optionAlarme = findViewById(R.id.optionAlarme);
        checkNotification = findViewById(R.id.checkNotification);
        checkAlarme = findViewById(R.id.checkAlarme);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrerMode);

        modeSelectionne = ModeRappel.getMode(this);

        afficherSelection();

        optionNotification.setOnClickListener(v -> {
            modeSelectionne = ModeRappel.MODE_NOTIFICATION;
            afficherSelection();
        });

        optionAlarme.setOnClickListener(v -> {
            modeSelectionne = ModeRappel.MODE_ALARME;
            afficherSelection();
        });

        btnEnregistrer.setOnClickListener(v -> {
            ModeRappel.setMode(this, modeSelectionne);
            Toast.makeText(this, "Mode de rappel enregistré", Toast.LENGTH_SHORT).show();
            finish();
        });

        int[] onglets = {R.id.navAccueil, R.id.navMeds, R.id.navStats, R.id.navPlus};
        for (int onglet : onglets) {
            findViewById(onglet).setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
                intent.putExtra("onglet", onglet);
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    private void afficherSelection() {
        if (ModeRappel.MODE_ALARME.equals(modeSelectionne)) {
            checkAlarme.setText("●");
            checkAlarme.setTextColor(getColor(R.color.bluePrimary));
            checkNotification.setText("○");
            checkNotification.setTextColor(getColor(R.color.textGray));
        } else {
            checkNotification.setText("●");
            checkNotification.setTextColor(getColor(R.color.bluePrimary));
            checkAlarme.setText("○");
            checkAlarme.setTextColor(getColor(R.color.textGray));
        }
    }
}