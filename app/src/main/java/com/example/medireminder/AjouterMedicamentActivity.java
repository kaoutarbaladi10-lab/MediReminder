package com.example.medireminder;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class AjouterMedicamentActivity extends AppCompatActivity {

    private EditText editNom, editDosage, editHeure, editNotes, editIntervalle;
    private Spinner spinnerFrequence;
    private LinearLayout zoneIntervalle;
    private ImageView imageMedicament;
    private TextView txtAjouterPhoto;
    private LinearLayout zonePhoto;
    private String heureSelectionnee = "";
    private Uri photoUriSelectionnee = null;
    private Spinner spinnerDuree;
    private EditText editDureeValeur;

    private final ActivityResultLauncher<Intent> launcherGalerie =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    photoUriSelectionnee = result.getData().getData();
                    imageMedicament.setImageURI(photoUriSelectionnee);
                    imageMedicament.setVisibility(View.VISIBLE);
                    txtAjouterPhoto.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_medicament);

        editNom = findViewById(R.id.editNom);
        editDosage = findViewById(R.id.editDosage);
        editHeure = findViewById(R.id.editHeure);
        editNotes = findViewById(R.id.editNotes);
        spinnerFrequence = findViewById(R.id.spinnerFrequence);
        imageMedicament = findViewById(R.id.imageMedicament);
        txtAjouterPhoto = findViewById(R.id.txtAjouterPhoto);
        zonePhoto = findViewById(R.id.zonePhoto);
        Button btnAjouter = findViewById(R.id.btnAjouter);
        spinnerDuree = findViewById(R.id.spinnerDuree);
        editDureeValeur = findViewById(R.id.editDureeValeur);

        // Spinner durée du traitement
        String[] durees = {"Sans fin", "Jours", "Semaines", "Mois"};
        spinnerDuree.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, durees));

        spinnerDuree.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    editDureeValeur.setVisibility(View.GONE);
                    editDureeValeur.setText("");
                } else {
                    editDureeValeur.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Zone intervalle
        zoneIntervalle = findViewById(R.id.zoneIntervalle);
        editIntervalle = findViewById(R.id.editIntervalle);

        // Spinner fréquences
        String[] frequences = {"1 fois / jour", "2 fois / jour", "3 fois / jour", "Si besoin"};
        spinnerFrequence.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, frequences));

        spinnerFrequence.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String choix = frequences[position];
                if (choix.startsWith("2") || choix.startsWith("3")) {
                    zoneIntervalle.setVisibility(View.VISIBLE);
                } else {
                    zoneIntervalle.setVisibility(View.GONE);
                    editIntervalle.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Choix photo
        zonePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            launcherGalerie.launch(intent);
        });

        // Choix heure
        editHeure.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(this, (view, h, m) -> {
                heureSelectionnee = String.format(Locale.FRANCE, "%02d:%02d", h, m);
                editHeure.setText(heureSelectionnee);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
            dialog.show();
        });

        // Ajouter
        btnAjouter.setOnClickListener(v -> validerEtRetourner());
    }

    private void validerEtRetourner() {
        String nom = editNom.getText().toString().trim();
        String dosage = editDosage.getText().toString().trim();
        String frequence = spinnerFrequence.getSelectedItem().toString();

        if (nom.isEmpty()) { editNom.setError("Nom obligatoire"); return; }
        if (dosage.isEmpty()) { editDosage.setError("Dosage obligatoire"); return; }
        if (heureSelectionnee.isEmpty()) {
            Toast.makeText(this, "Choisir une heure de rappel", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation de l'intervalle si fréquence > 1
        int intervalle = 0;
        if (frequence.startsWith("2") || frequence.startsWith("3")) {
            String val = editIntervalle.getText().toString().trim();
            if (val.isEmpty()) {
                editIntervalle.setError("Intervalle obligatoire");
                return;
            }
            intervalle = Integer.parseInt(val);
            if (intervalle < 1 || intervalle > 24) {
                editIntervalle.setError("Entre 1 et 24 heures");
                return;
            }
        }

        // Calcul de la date de fin
        String dateFin = null;
        int positionDuree = spinnerDuree.getSelectedItemPosition();
        if (positionDuree > 0) {
            String val = editDureeValeur.getText().toString().trim();
            if (val.isEmpty()) {
                editDureeValeur.setError("Durée obligatoire");
                return;
            }
            int valeur = Integer.parseInt(val);
            if (valeur <= 0) {
                editDureeValeur.setError("Valeur positive");
                return;
            }

            Calendar cal = Calendar.getInstance();
            switch (positionDuree) {
                case 1: cal.add(Calendar.DAY_OF_YEAR, valeur - 1); break;
                case 2: cal.add(Calendar.DAY_OF_YEAR, (valeur - 1) * 7); break;
                case 3: cal.add(Calendar.MONTH, valeur); break;
                default: break;
            }
            dateFin = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(cal.getTime());
        }

        Intent data = new Intent();
        data.putExtra("nom", nom);
        data.putExtra("dosage", dosage);
        data.putExtra("heure", heureSelectionnee);
        data.putExtra("frequence", frequence);
        data.putExtra("notes", editNotes.getText().toString());
        data.putExtra("intervalle", intervalle);
        if (photoUriSelectionnee != null) {
            data.putExtra("photoUri", photoUriSelectionnee.toString());
        }
        if (dateFin != null) {
            data.putExtra("dateFin", dateFin);
        }
        setResult(RESULT_OK, data);
        finish();
    }
}