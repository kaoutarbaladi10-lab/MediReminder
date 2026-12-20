package com.example.medireminder;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerRappels;
    private TextView statTotal, statPris, statRestants;
    private List<Rappel> rappels = new ArrayList<>();
    private MedicamentRepository repo;

    private final ActivityResultLauncher<Intent> launcherAjout =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();

                    String nom = data.getStringExtra("nom");
                    String dosage = data.getStringExtra("dosage");
                    String heure = data.getStringExtra("heure");
                    String frequence = data.getStringExtra("frequence");
                    String notes = data.getStringExtra("notes");
                    int intervalle = data.getIntExtra("intervalle", 0);
                    String uriPhoto = data.getStringExtra("photoUri");
                    String photoLocale = copierImageDansApp(uriPhoto);

                    final List<String> heures = calculerHeures(heure, frequence, intervalle);

                    new Thread(() -> {
                        try {
                            for (String h : heures) {
                                Medicament m = new Medicament(nom, dosage, h);
                                m.setFrequence(frequence);
                                m.setNotes(notes);
                                m.setIntervalleHeures(intervalle);
                                m.setPhotoUri(photoLocale);
                                m.setPris(false);
                                long id = repo.insert(m);
                                ReminderScheduler.schedule(MainActivity.this, (int) id, nom, dosage, h);
                                Log.d("TEST_ROOM", "Insert id=" + id + " pour " + h);
                            }

                            chargerRappelsDansUi();
                        } catch (Exception e) {
                            Log.e("TEST_ROOM", "Erreur sauvegarde", e);
                        }
                    }).start();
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

        repo = new MedicamentRepository(getApplicationContext());

        ImageView btnPlus = findViewById(R.id.btnPlus);
        btnPlus.setOnClickListener(v ->
                launcherAjout.launch(new Intent(this, AjouterMedicamentActivity.class)));
        demanderPermissions();

        // Charger les médicaments sauvegardés au démarrage
        chargerRappelsDepuisRoom();
    }

    private void chargerRappelsDepuisRoom() {
        new Thread(() -> {
            try {
                chargerRappelsDansUi();
            } catch (Exception e) {
                Log.e("TEST_ROOM", "Erreur chargement", e);
            }
        }).start();

    }
    private void demanderPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                android.content.Intent intent = new android.content.Intent(
                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }
    }

    private void chargerRappelsDansUi() {
        List<Medicament> tous = repo.getAll();
        Log.d("TEST_ROOM", "Chargement : total=" + tous.size());

        runOnUiThread(() -> {
            rappels.clear();
            containerRappels.removeAllViews();

            for (Medicament m : tous) {
                Rappel r = new Rappel(m, m.getHeureRappel());
                r.setPris(m.isPris());
                rappels.add(r);
                afficherRappel(r);
            }
            majStats();
        });
    }

    // Calcule les heures de prise en fonction de l'heure de départ, la fréquence et l'intervalle
    private List<String> calculerHeures(String heureDepart, String frequence, int intervalle) {
        List<String> heures = new ArrayList<>();
        if (heureDepart == null || heureDepart.isEmpty()) {
            return heures;
        }
        heures.add(heureDepart);

        int nbPrises = 1;
        if (frequence != null) {
            if (frequence.startsWith("2")) nbPrises = 2;
            else if (frequence.startsWith("3")) nbPrises = 3;
        }

        if (nbPrises > 1 && intervalle > 0) {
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
        for (Rappel r : rappels) {
            if (r.isPris()) pris++;
        }
        statTotal.setText(String.valueOf(total));
        statPris.setText(String.valueOf(pris));
        statRestants.setText(String.valueOf(total - pris));
    }
    private String copierImageDansApp(String uriString) {
        try {
            if (uriString == null || uriString.isEmpty()) return null;

            android.net.Uri uri = android.net.Uri.parse(uriString);
            java.io.InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) return null;

            java.io.File dossier = new java.io.File(getFilesDir(), "photos");
            if (!dossier.exists()) dossier.mkdirs();

            java.io.File fichier = new java.io.File(dossier, "img_" + System.currentTimeMillis() + ".jpg");
            java.io.OutputStream output = new java.io.FileOutputStream(fichier);

            byte[] buffer = new byte[4096];
            int len;
            while ((len = input.read(buffer)) > 0) {
                output.write(buffer, 0, len);
            }
            output.close();
            input.close();

            return fichier.getAbsolutePath();
        } catch (Exception e) {
            Log.e("TEST_ROOM", "Erreur copie image", e);
            return null;
        }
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
            try {
                ImageView imageMed = new ImageView(this);
                int size = (int) (48 * getResources().getDisplayMetrics().density);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(size, size);
                imgParams.setMargins(0, 0, 16, 0);
                imageMed.setLayoutParams(imgParams);
                imageMed.setScaleType(ImageView.ScaleType.CENTER_CROP);
                try {
                    imageMed.setImageURI(android.net.Uri.fromFile(new java.io.File(med.getPhotoUri())));
                } catch (Exception e) {
                    Log.e("TEST_ROOM", "Image introuvable", e);
                }
                ligneHaut.addView(imageMed);
            } catch (Exception e) {
                Log.e("TEST_ROOM", "Image non accessible, ignorée", e);
            }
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
            med.setPris(true);

            btnPris.setText("✓ Pris");
            btnPris.setBackgroundColor(Color.parseColor("#22C55E"));
            btnPris.setEnabled(false);
            card.setCardBackgroundColor(Color.parseColor("#F0FDF4"));
            tvNom.setPaintFlags(tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            majStats();

            new Thread(() -> {
                try {
                    repo.update(med);
                    Log.d("TEST_ROOM", "Update id=" + med.getId() + " pris=true");
                } catch (Exception e) {
                    Log.e("TEST_ROOM", "Erreur update", e);
                }
            }).start();
        });

        // Bouton supprimer
        Button btnSuppr = new Button(this);
        btnSuppr.setText("✕");
        btnSuppr.setTextSize(12f);
        btnSuppr.setAllCaps(false);
        btnSuppr.setPadding(16, 0, 16, 0);
        btnSuppr.setBackgroundColor(Color.parseColor("#EF4444"));
        btnSuppr.setTextColor(Color.WHITE);
        btnSuppr.setMinHeight(0);
        btnSuppr.setMinimumHeight(0);
        btnSuppr.setMinWidth(0);
        btnSuppr.setMinimumWidth(0);

        btnSuppr.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer " + med.getNom() + " ?")
                    .setPositiveButton("Oui", (d, w) -> {
                        new Thread(() -> {
                            try {
                                repo.delete(med);
                                ReminderScheduler.cancel(MainActivity.this, med.getId());
                                runOnUiThread(() -> {
                                    containerRappels.removeView(card);
                                    rappels.remove(rappel);
                                    majStats();
                                });
                            } catch (Exception e) {
                                Log.e("TEST_ROOM", "Erreur suppression", e);
                            }
                        }).start();
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        ligneHaut.addView(tvNom);
        ligneHaut.addView(btnPris);
        ligneHaut.addView(btnSuppr);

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