package com.example.medireminder;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerRappels;
    private TextView statTotal, statPris, statRestants;
    private List<Rappel> rappels = new ArrayList<>(); // liste des rappels (1 par prise)

    private final ActivityResultLauncher<Intent> launcherAjout =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    Medicament med = new Medicament(
                            data.getStringExtra("nom"),
                            data.getStringExtra("dosage"),
                            data.getStringExtra("heure"));
                    med.setFrequence(data.getStringExtra("frequence"));
                    med.setNotes(data.getStringExtra("notes"));
                    med.setIntervalleHeures(data.getIntExtra("intervalle", 0));

                    String uriPhoto = data.getStringExtra("photoUri");
                    if (uriPhoto != null) {
                        med.setPhotoUri(uriPhoto);
                    }

                    // Générer les rappels selon la fréquence et l'intervalle
                    List<String> heures = calculerHeures(med.getHeureRappel(), med.getFrequence(), med.getIntervalleHeures());
                    for (String h : heures) {
                        Rappel r = new Rappel(med, h);
                        rappels.add(r);
                        afficherRappel(r);
                    }
                    majStats();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        containerRappels = findViewById(R.id.containerRappels);
        statTotal = findViewById(R.id.statTotal);
        statPris = findViewById(R.id.statPris);
        statRestants = findViewById(R.id.statRestants);

        ImageView btnPlus = findViewById(R.id.btnPlus);
        btnPlus.setOnClickListener(v -> launcherAjout.launch(new Intent(this, AjouterMedicamentActivity.class)));
    }

    // Calcule les heures de prise en fonction de l'heure de départ, la fréquence et l'intervalle
    private List<String> calculerHeures(String heureDepart, String frequence, int intervalle) {
        List<String> heures = new ArrayList<>();
        heures.add(heureDepart);

        int nbPrises = 1;
        if (frequence.startsWith("2")) nbPrises = 2;
        else if (frequence.startsWith("3")) nbPrises = 3;

        if (nbPrises > 1 && intervalle > 0) {
            // Parse HH:mm
            String[] parts = heureDepart.split(":");
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);

            for (int i = 1; i < nbPrises; i++) {
                int totalMinutes = h * 60 + m + i * intervalle * 60;
                int newH = (totalMinutes / 60) % 24;
                int newM = totalMinutes % 60;
                heures.add(String.format("%02d:%02d", newH, newM));
            }
        }
        return heures;
    }

    private void majStats() {
        int total = rappels.size();
        int pris = 0;
        for (Rappel r : rappels) if (r.isPris()) pris++;
        statTotal.setText(String.valueOf(total));
        statPris.setText(String.valueOf(pris));
        statRestants.setText(String.valueOf(total - pris));
    }

    private void afficherRappel(Rappel rappel) {
        Medicament med = rappel.getMedicament();

        CardView card = new CardView(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cp);
        card.setRadius(18f);
        card.setCardElevation(4f);
        card.setCardBackgroundColor(rappel.isPris()
                ? Color.parseColor("#F0FDF4") : Color.WHITE);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(32, 28, 32, 28);

        LinearLayout ligneHaut = new LinearLayout(this);
        ligneHaut.setOrientation(LinearLayout.HORIZONTAL);
        ligneHaut.setGravity(Gravity.CENTER_VERTICAL);

        if (med.getPhotoUri() != null && !med.getPhotoUri().isEmpty()) {
            ImageView imageMed = new ImageView(this);
            int size = (int) (48 * getResources().getDisplayMetrics().density); // 48dp
            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(size, size);
            imgParams.setMargins(0, 0, 16, 0); // marge à droite
            imageMed.setLayoutParams(imgParams);
            imageMed.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageMed.setImageURI(android.net.Uri.parse(med.getPhotoUri()));
            ligneHaut.addView(imageMed);
        }

        TextView tvNom = new TextView(this);
        tvNom.setText("💊 " + med.getNom() + " • " + med.getDosage());
        tvNom.setTextSize(16f);
        tvNom.setTypeface(null, Typeface.BOLD);
        tvNom.setTextColor(Color.parseColor("#0F172A"));
        LinearLayout.LayoutParams nomParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvNom.setLayoutParams(nomParams);

        if (rappel.isPris()) {
            tvNom.setPaintFlags(tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        Button btnPris = new Button(this);
        btnPris.setText(rappel.isPris() ? "✓ Pris" : "Marquer pris");
        btnPris.setTextSize(12f);
        btnPris.setAllCaps(false);
        btnPris.setPadding(24, 0, 24, 0);
        btnPris.setBackgroundColor(rappel.isPris()
                ? Color.parseColor("#22C55E")
                : Color.parseColor("#2563EB"));
        btnPris.setTextColor(Color.WHITE);
        btnPris.setEnabled(!rappel.isPris());
        btnPris.setMinHeight(0);
        btnPris.setMinimumHeight(0);
        btnPris.setMinWidth(0);
        btnPris.setMinimumWidth(0);

        btnPris.setOnClickListener(v -> {
            rappel.setPris(true);
            btnPris.setText("✓ Pris");
            btnPris.setBackgroundColor(Color.parseColor("#22C55E"));
            btnPris.setEnabled(false);
            card.setCardBackgroundColor(Color.parseColor("#F0FDF4"));
            tvNom.setPaintFlags(tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            majStats();
        });

        ligneHaut.addView(tvNom);
        ligneHaut.addView(btnPris);

        TextView tvHeure = new TextView(this);
        String texteHeure = "⏰ " + rappel.getHeure() + "   |   " + med.getFrequence();
        if (med.getIntervalleHeures() > 0) {
            texteHeure += " (toutes les " + med.getIntervalleHeures() + "h)";
        }
        tvHeure.setText(texteHeure);
        tvHeure.setTextSize(13f);
        tvHeure.setTextColor(Color.parseColor("#64748B"));
        tvHeure.setPadding(0, 6, 0, 0);

        inner.addView(ligneHaut);
        inner.addView(tvHeure);
        card.addView(inner);
        containerRappels.addView(card);
    }
}