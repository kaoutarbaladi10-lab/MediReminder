package com.example.medireminder;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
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

    private EditText editNom, editDosage, editHeure, editNotes;
    private Spinner spinnerFrequence;
    private ImageView imageMedicament;
    private TextView txtAjouterPhoto;
    private LinearLayout zonePhoto;
    private String heureSelectionnee = "";
    private Bitmap photoSelectionnee = null;

    private final ActivityResultLauncher<Intent> launcherGalerie =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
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
        editNotes = findViewById(R.id.editNotes);
        spinnerFrequence = findViewById(R.id.spinnerFrequence);
        imageMedicament = findViewById(R.id.imageMedicament);
        txtAjouterPhoto = findViewById(R.id.txtAjouterPhoto);
        zonePhoto = findViewById(R.id.zonePhoto);
        Button btnAjouter = findViewById(R.id.btnAjouter);

        // Spinner fréquences
        String[] frequences = {"1 fois / jour", "2 fois / jour", "3 fois / jour", "Si besoin"};
        spinnerFrequence.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, frequences));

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

        if (nom.isEmpty()) { editNom.setError("Nom obligatoire"); return; }
        if (dosage.isEmpty()) { editDosage.setError("Dosage obligatoire"); return; }
        if (heureSelectionnee.isEmpty()) {
            Toast.makeText(this, "Choisir une heure de rappel", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent data = new Intent();
        data.putExtra("nom", nom);
        data.putExtra("dosage", dosage);
        data.putExtra("heure", heureSelectionnee);
        data.putExtra("frequence", spinnerFrequence.getSelectedItem().toString());
        data.putExtra("notes", editNotes.getText().toString());
        setResult(RESULT_OK, data);
        finish();
    }
}