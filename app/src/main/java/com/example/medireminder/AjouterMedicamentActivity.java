package com.example.medireminder;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AjouterMedicamentActivity extends AppCompatActivity {

    private EditText editNom, editDosage, editHeure, editIntervalle, editDureeValeur, editNotes, editStock;
    private Spinner spinnerFrequence, spinnerDuree;
    private LinearLayout zonePhoto, zoneIntervalle;
    private ImageView imageMedicament;
    private TextView txtAjouterPhoto;
    private Button btnAjouter;

    private String heureSelectionnee = "";
    private String photoUri = null;
    private boolean modeEdition = false;
    private int medId = -1;
    private int stockExistant = 20;

    private String ancienNom, ancienDosage, ancienneFrequence, ancienneHeure, ancienneDateFin, anciennePhoto, anciennesNotes;
    private int ancienIntervalle;
    private boolean ancienPris = false;


    private final ActivityResultLauncher<Intent> launcherGalerie =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    photoUri = uri.toString();
                    imageMedicament.setImageURI(uri);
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
        editIntervalle = findViewById(R.id.editIntervalle);
        editDureeValeur = findViewById(R.id.editDureeValeur);
        editNotes = findViewById(R.id.editNotes);
        editStock = findViewById(R.id.editStock);   // NOUVEAU
        spinnerFrequence = findViewById(R.id.spinnerFrequence);
        spinnerDuree = findViewById(R.id.spinnerDuree);
        zonePhoto = findViewById(R.id.zonePhoto);
        zoneIntervalle = findViewById(R.id.zoneIntervalle);
        imageMedicament = findViewById(R.id.imageMedicament);
        txtAjouterPhoto = findViewById(R.id.txtAjouterPhoto);
        btnAjouter = findViewById(R.id.btnAjouter);

        String[] frequences = {"1 fois/jour", "2 fois/jour", "3 fois/jour"};
        spinnerFrequence.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, frequences));

        String[] durees = {"Sans fin", "Jours", "Semaines", "Mois"};
        spinnerDuree.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, durees));

        spinnerFrequence.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    zoneIntervalle.setVisibility(View.GONE);
                    editIntervalle.setText("");
                } else {
                    zoneIntervalle.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        zonePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK,
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            launcherGalerie.launch(intent);
        });

        editHeure.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int h = c.get(Calendar.HOUR_OF_DAY);
            int m = c.get(Calendar.MINUTE);
            if (!heureSelectionnee.isEmpty()) {
                String[] parts = heureSelectionnee.split(":");
                h = Integer.parseInt(parts[0]);
                m = Integer.parseInt(parts[1]);
            }
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                heureSelectionnee = String.format(Locale.FRANCE, "%02d:%02d", hourOfDay, minute);
                editHeure.setText(heureSelectionnee);
            }, h, m, true).show();
        });

        Intent intent = getIntent();
        modeEdition = intent.getBooleanExtra("modeEdition", false);
        if (modeEdition) {
            medId = intent.getIntExtra("medId", -1);
            ancienNom = intent.getStringExtra("nom");
            ancienDosage = intent.getStringExtra("dosage");
            ancienneFrequence = intent.getStringExtra("frequence");
            ancienneHeure = intent.getStringExtra("heure");
            ancienIntervalle = intent.getIntExtra("intervalle", 0);
            ancienneDateFin = intent.getStringExtra("dateFin");
            anciennePhoto = intent.getStringExtra("photoUri");
            anciennesNotes = intent.getStringExtra("notes");
            stockExistant = intent.getIntExtra("stock", 20);   // NOUVEAU
            boolean ancienPris = intent.getBooleanExtra("pris", false);

            ((TextView) findViewById(R.id.tvTitreAjout)).setText("Modifier un médicament");
            btnAjouter.setText("Enregistrer les modifications");

            editNom.setText(ancienNom);
            editDosage.setText(ancienDosage);
            heureSelectionnee = ancienneHeure;
            editHeure.setText(ancienneHeure);
            editNotes.setText(anciennesNotes);
            editStock.setText(String.valueOf(stockExistant));   // NOUVEAU

            for (int i = 0; i < frequences.length; i++) {
                if (frequences[i].equals(ancienneFrequence)) {
                    spinnerFrequence.setSelection(i);
                    break;
                }
            }
            if (ancienIntervalle > 0) {
                zoneIntervalle.setVisibility(View.VISIBLE);
                editIntervalle.setText(String.valueOf(ancienIntervalle));
            }

            if (ancienneDateFin != null && !ancienneDateFin.isEmpty()) {
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    java.util.Date dateFin = sdf.parse(ancienneDateFin);
                    java.util.Date aujourdhui = sdf.parse(sdf.format(new java.util.Date()));

                    if (dateFin != null && aujourdhui != null) {
                        long diffMs = dateFin.getTime() - aujourdhui.getTime();
                        long joursRestants = diffMs / (1000 * 60 * 60 * 24);

                        // Si c'est déjà expiré (date passée), on met 0
                        if (joursRestants < 0) joursRestants = 0;

                        spinnerDuree.setSelection(1); // "Jours"
                        editDureeValeur.setText(String.valueOf(joursRestants));
                    }
                } catch (Exception e) {
                    Log.e("TEST_ROOM", "Erreur calcul dateFin", e);
                }
            }

            if (anciennePhoto != null && !anciennePhoto.isEmpty()) {
                photoUri = anciennePhoto;
                imageMedicament.setImageURI(Uri.fromFile(new java.io.File(anciennePhoto)));
                imageMedicament.setVisibility(View.VISIBLE);
                txtAjouterPhoto.setVisibility(View.GONE);
            }
        } else {
            editStock.setText("20");   // valeur par défaut
        }

        btnAjouter.setOnClickListener(v -> valider());
        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
        Spinner type = findViewById(R.id.spinnerType);
        String[] types = {"Comprimé", "Gélule", "Sirop", "Injection"};
        type.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        String actuel = getSharedPreferences("types", MODE_PRIVATE).getString(editNom.getText().toString(), "Comprimé");
        type.setSelection(java.util.Arrays.asList(types).indexOf(actuel));
    }

    private void valider() {
        String nom = editNom.getText().toString().trim();
        String dosage = editDosage.getText().toString().trim();

        if (nom.isEmpty()) { editNom.setError("Nom obligatoire"); return; }
        if (dosage.isEmpty()) { editDosage.setError("Dosage obligatoire"); return; }
        if (heureSelectionnee.isEmpty()) {
            Toast.makeText(this, "Choisir une heure", Toast.LENGTH_SHORT).show();
            return;
        }

        String stockStr = editStock.getText().toString().trim();
        int stock = stockStr.isEmpty() ? 20 : Integer.parseInt(stockStr);
        if (stock < 0) {
            editStock.setError("Stock invalide");
            return;
        }

        String frequence = spinnerFrequence.getSelectedItem().toString();
        int intervalle = 0;
        if (!frequence.equals("1 fois/jour")) {
            String interStr = editIntervalle.getText().toString().trim();
            if (interStr.isEmpty()) {
                editIntervalle.setError("Intervalle obligatoire");
                return;
            }
            intervalle = Integer.parseInt(interStr);
            if (intervalle <= 0 || intervalle > 24) {
                editIntervalle.setError("Entre 1 et 24 heures");
                return;
            }
        }

        String dateFin = null;
        int dureePos = spinnerDuree.getSelectedItemPosition();
        if (dureePos > 0) {
            String val = editDureeValeur.getText().toString().trim();
            if (!val.isEmpty()) {
                int nb = Integer.parseInt(val);
                Calendar cal = Calendar.getInstance();
                if (dureePos == 1) cal.add(Calendar.DAY_OF_YEAR, nb);
                else if (dureePos == 2) cal.add(Calendar.WEEK_OF_YEAR, nb);
                else cal.add(Calendar.MONTH, nb);
                dateFin = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(cal.getTime());
            }
        }

        Intent data = new Intent();
        data.putExtra("nom", nom);
        data.putExtra("dosage", dosage);
        data.putExtra("heure", heureSelectionnee);
        data.putExtra("frequence", frequence);
        data.putExtra("intervalle", intervalle);
        data.putExtra("notes", editNotes.getText().toString());
        data.putExtra("photoUri", photoUri);
        data.putExtra("dateFin", dateFin);
        data.putExtra("stock", stock);   // NOUVEAU

        if (modeEdition) {
            data.putExtra("modeEdition", true);
            data.putExtra("medId", medId);
            data.putExtra("ancienNom", ancienNom);
            data.putExtra("ancienDosage", ancienDosage);
            data.putExtra("ancienneFrequence", ancienneFrequence);
            data.putExtra("ancienIntervalle", ancienIntervalle);
            data.putExtra("pris", ancienPris);
        }

        getSharedPreferences("types", MODE_PRIVATE).edit()
                .putString(nom, ((Spinner) findViewById(R.id.spinnerType)).getSelectedItem().toString()).apply();
        setResult(RESULT_OK, data);
        finish();
    }
}