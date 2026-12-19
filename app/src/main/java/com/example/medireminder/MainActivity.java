package com.example.medireminder;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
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
    private List<Medicament> liste = new ArrayList<>();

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
                    liste.add(med);
                    afficherRappel(med);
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

    private void majStats() {
        int total = liste.size();
        int pris = 0;
        for (Medicament m : liste) if (m.isPris()) pris++;
        statTotal.setText(String.valueOf(total));
        statPris.setText(String.valueOf(pris));
        statRestants.setText(String.valueOf(total - pris));
    }

    private void afficherRappel(Medicament med) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cp);
        card.setRadius(18f);
        card.setCardElevation(4f);
        card.setCardBackgroundColor(Color.WHITE);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(32, 28, 32, 28);

        TextView tvNom = new TextView(this);
        tvNom.setText("💊 " + med.getNom() + " • " + med.getDosage());
        tvNom.setTextSize(16f);
        tvNom.setTypeface(null, Typeface.BOLD);
        tvNom.setTextColor(Color.parseColor("#0F172A"));

        TextView tvHeure = new TextView(this);
        tvHeure.setText("⏰ " + med.getHeureRappel() + "   |   " + med.getFrequence());
        tvHeure.setTextSize(13f);
        tvHeure.setTextColor(Color.parseColor("#64748B"));
        tvHeure.setPadding(0, 6, 0, 0);

        inner.addView(tvNom);
        inner.addView(tvHeure);
        card.addView(inner);
        containerRappels.addView(card);
    }
}