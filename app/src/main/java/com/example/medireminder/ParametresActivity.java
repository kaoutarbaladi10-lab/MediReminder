package com.example.medireminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class ParametresActivity extends AppCompatActivity {

    private EditText editSeuil;
    private RadioGroup groupeSnooze;
    private Switch switchSombre;
    private PreferencesHelper prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);

        prefs = new PreferencesHelper(this);

        editSeuil = findViewById(R.id.editSeuil);
        groupeSnooze = findViewById(R.id.groupeSnooze);
        switchSombre = findViewById(R.id.switchSombre);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrerParametres);

        // Charger les valeurs actuelles
        editSeuil.setText(String.valueOf(prefs.getSeuilAlerte()));

        int snooze = prefs.getSnoozeMinutes();
        if (snooze == 5) {
            ((RadioButton) findViewById(R.id.radioSnooze5)).setChecked(true);
        } else if (snooze == 10) {
            ((RadioButton) findViewById(R.id.radioSnooze10)).setChecked(true);
        } else if (snooze == 15) {
            ((RadioButton) findViewById(R.id.radioSnooze15)).setChecked(true);
        } else {
            ((RadioButton) findViewById(R.id.radioSnooze30)).setChecked(true);
        }

        switchSombre.setChecked(prefs.isModeSombre());

        // Enregistrer
        btnEnregistrer.setOnClickListener(v -> enregistrer());

        // ===== BARRE DE NAVIGATION =====

        // 🏠 Accueil
        LinearLayout navAccueil = findViewById(R.id.navAccueil);
        navAccueil.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // ⚙️ Paramètres : on est déjà dessus, rien à faire

        // ➕ Ajouter
        ImageView btnPlus = findViewById(R.id.btnPlus);
        btnPlus.setOnClickListener(v ->
                startActivity(new Intent(this, AjouterMedicamentActivity.class)));

        // 🔔 Rappels
        LinearLayout navRappels = findViewById(R.id.navRappels);
        navRappels.setOnClickListener(v -> {
            startActivity(new Intent(this, ParametresRappelActivity.class));
            finish();
        });
    }

    private void enregistrer() {
        // Seuil
        String seuilStr = editSeuil.getText().toString().trim();
        if (seuilStr.isEmpty()) {
            editSeuil.setError("Champ obligatoire");
            return;
        }
        int seuil = Integer.parseInt(seuilStr);
        if (seuil < 1 || seuil > 100) {
            editSeuil.setError("Entre 1 et 100");
            return;
        }
        prefs.setSeuilAlerte(seuil);

        // Snooze
        int snooze = 5;
        int checkedId = groupeSnooze.getCheckedRadioButtonId();
        if (checkedId == R.id.radioSnooze10) snooze = 10;
        else if (checkedId == R.id.radioSnooze15) snooze = 15;
        else if (checkedId == R.id.radioSnooze30) snooze = 30;
        prefs.setSnoozeMinutes(snooze);

        // Mode sombre
        boolean sombre = switchSombre.isChecked();
        prefs.setModeSombre(sombre);
        AppCompatDelegate.setDefaultNightMode(sombre
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);

        Toast.makeText(this, "Paramètres enregistrés", Toast.LENGTH_SHORT).show();
        finish();
    }
}