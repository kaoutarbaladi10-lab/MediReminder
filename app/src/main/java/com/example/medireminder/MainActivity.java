package com.example.medireminder;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.annotation.SuppressLint;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerRappels;
    private TextView statTotal, statPris, statRestants;
    private final List<Rappel> rappels = new ArrayList<>();
    private MedicamentRepository repo;

    private final ActivityResultLauncher<Intent> launcherAjout =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    boolean modeEdition = data.getBooleanExtra("modeEdition", false);

                    String nom = data.getStringExtra("nom");
                    String dosage = data.getStringExtra("dosage");
                    String heure = data.getStringExtra("heure");
                    String frequence = data.getStringExtra("frequence");
                    String notes = data.getStringExtra("notes");
                    int intervalle = data.getIntExtra("intervalle", 0);
                    String uriPhoto = data.getStringExtra("photoUri");
                    String dateFin = data.getStringExtra("dateFin");
                    int stock = data.getIntExtra("stock", 20);

                    if (modeEdition) {
                        String ancienNom = data.getStringExtra("ancienNom");
                        String ancienDosage = data.getStringExtra("ancienDosage");
                        String ancienneFrequence = data.getStringExtra("ancienneFrequence");
                        int ancienIntervalle = data.getIntExtra("ancienIntervalle", 0);
                        String photoLocale = uriPhoto != null && !uriPhoto.startsWith("/")
                                ? copierImageDansApp(uriPhoto) : uriPhoto;

                        final List<String> heures = calculerHeures(heure, frequence, intervalle);

                        new Thread(() -> {
                            try {
                                List<Medicament> tous = repo.getAll();
                                java.util.Map<String, Boolean> etatsPris = new java.util.HashMap<>();

                                // 1. Annuler les alarmes et mémoriser l'état "pris" par heure
                                for (Medicament m : tous) {
                                    if (m.getNom().equals(ancienNom)
                                            && m.getDosage().equals(ancienDosage)
                                            && m.getFrequence().equals(ancienneFrequence)) {
                                        ReminderScheduler.cancel(MainActivity.this, m.getId());
                                        etatsPris.put(m.getHeureRappel(), m.isPris());
                                        Log.d("TEST_ROOM", "Annulée alarme id=" + m.getId());
                                    }
                                }

                                // 2. Supprimer l'ancien groupe
                                repo.deleteByGroupe(ancienNom, ancienDosage, ancienneFrequence);

                                // 3. Réinsérer les nouvelles lignes en conservant l'état "pris" par heure
                                for (String h : heures) {
                                    Medicament m = new Medicament(nom, dosage, h);
                                    m.setFrequence(frequence);
                                    m.setNotes(notes);
                                    m.setIntervalleHeures(intervalle);
                                    m.setPhotoUri(photoLocale);
                                    m.setDateFin(dateFin);
                                    m.setStock(stock);
                                    m.setPris(etatsPris.getOrDefault(h, false));
                                    long id = repo.insert(m);
                                    ReminderScheduler.schedule(MainActivity.this, (int) id, nom, dosage, h);
                                    Log.d("TEST_ROOM", "Nouvelle id=" + id + " pour " + h);
                                }

                                chargerRappelsDansUi();
                            } catch (Exception e) {
                                Log.e("TEST_ROOM", "Erreur modification", e);
                            }
                        }).start();

                    } else {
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
                                    m.setDateFin(dateFin);
                                    m.setStock(stock);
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

        // ⚙️ Paramètres

        LinearLayout navParametres = findViewById(R.id.navParametres);
        navParametres.setOnClickListener(v ->
                startActivity(new Intent(this, ParametresActivity.class)));

// 🔔 Rappels
        LinearLayout navRappels = findViewById(R.id.navRappels);
        navRappels.setOnClickListener(v ->
                startActivity(new Intent(this, ParametresRappelActivity.class)));

        chargerRappelsDepuisRoom();

        // 🏠 Accueil
        LinearLayout navAccueil = findViewById(R.id.navAccueil);
        navAccueil.setOnClickListener(v -> {
            // On est déjà sur MainActivity : remonter en haut de la page
            ScrollView scroll = findViewById(R.id.scrollContenu);
            if (scroll != null) scroll.smoothScrollTo(0, 0);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerRappelsDepuisRoom();
    }

    private void chargerRappelsDepuisRoom() {
        new Thread(() -> {
            try {
                String aujourdhui = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(new java.util.Date());
                repo.supprimerExpires(aujourdhui);
                chargerRappelsDansUi();
            } catch (Exception e) {
                Log.e("TEST_ROOM", "Erreur chargement", e);
            }
        }).start();
    }

    private void demanderPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
            }
        }
        if (Build.VERSION.SDK_INT >= 34) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && !nm.canUseFullScreenIntent()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    private void chargerRappelsDansUi() {
        new Thread(() -> {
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
                TextView tvEmpty = findViewById(R.id.tvEmptyState);
                if (tvEmpty != null) {
                    tvEmpty.setVisibility(tous.isEmpty() ? View.VISIBLE : View.GONE);
                }
                majStats();
            });
        }).start();
    }

    private List<String> calculerHeures(String heureDepart, String frequence, int intervalle) {
        List<String> heures = new ArrayList<>();
        if (heureDepart == null || heureDepart.isEmpty()) return heures;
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
                heures.add(String.format(Locale.getDefault(), "%02d:%02d", newH, newM));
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

    private String copierImageDansApp(String uriString) {
        try {
            if (uriString == null || uriString.isEmpty()) return null;
            Uri uri = Uri.parse(uriString);
            java.io.InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) return null;

            java.io.File dossier = new java.io.File(getFilesDir(), "photos");
            if (!dossier.exists() && !dossier.mkdirs()) {
                Log.e("TEST_ROOM", "Impossible de créer le dossier photos");
            }
            java.io.File fichier = new java.io.File(dossier, "img_" + System.currentTimeMillis() + ".jpg");
            java.io.FileOutputStream output = new java.io.FileOutputStream(fichier);
            byte[] buffer = new byte[4096];
            int len;
            while ((len = input.read(buffer)) > 0) output.write(buffer, 0, len);
            output.close();
            input.close();
            return fichier.getAbsolutePath();
        } catch (Exception e) {
            Log.e("TEST_ROOM", "Erreur copie image", e);
            return null;
        }
    }

    private final BroadcastReceiver refreshReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            chargerRappelsDepuisRoom();
        }
    };

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter("com.example.medireminder.REFRESH_UI");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(refreshReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(refreshReceiver, filter);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(refreshReceiver);
    }

    private void afficherRappel(Rappel rappel) {
        Medicament med = rappel.getMedicament();

        CardView card = new CardView(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cp);
        card.setRadius(18f);
        card.setCardElevation(3f);
        card.setCardBackgroundColor(rappel.isPris()
                ? Color.parseColor("#F0FDF4") : Color.WHITE);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(20, 18, 20, 18);

        // Ligne du haut : photo + nom + boutons
        LinearLayout ligneHaut = new LinearLayout(this);
        ligneHaut.setOrientation(LinearLayout.HORIZONTAL);
        ligneHaut.setGravity(Gravity.CENTER_VERTICAL);

        if (med.getPhotoUri() != null && !med.getPhotoUri().isEmpty()) {
            try {
                ImageView imageMed = new ImageView(this);
                int size = (int) (56 * getResources().getDisplayMetrics().density);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(size, size);
                imgParams.setMargins(0, 0, 14, 0);
                imageMed.setLayoutParams(imgParams);
                imageMed.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageMed.setImageURI(Uri.fromFile(new java.io.File(med.getPhotoUri())));
                ligneHaut.addView(imageMed);
            } catch (Exception e) {
                Log.e("TEST_ROOM", "Image non accessible", e);
            }
        }

        TextView tvNom = new TextView(this);
        tvNom.setText(med.getNom() + "\n" + med.getDosage());
        tvNom.setTextSize(15f);
        tvNom.setTypeface(null, Typeface.BOLD);
        tvNom.setTextColor(Color.parseColor("#0F172A"));
        LinearLayout.LayoutParams nomParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvNom.setLayoutParams(nomParams);
        if (rappel.isPris()) {
            tvNom.setPaintFlags(tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // === TAILLE COMMUNE POUR LES 3 BOUTONS ===
        int hauteurBtn = (int) (40 * getResources().getDisplayMetrics().density);
        int largeurCarre = (int) (40 * getResources().getDisplayMetrics().density);
        int largeurPris = (int) (95 * getResources().getDisplayMetrics().density);

        LinearLayout.LayoutParams paramsCarre = new LinearLayout.LayoutParams(largeurCarre, hauteurBtn);
        paramsCarre.setMargins(4, 0, 0, 0);

        LinearLayout.LayoutParams paramsPris = new LinearLayout.LayoutParams(largeurPris, hauteurBtn);
        paramsPris.setMargins(4, 0, 0, 0);

        // ✎ Modifier
        Button btnModifier = new Button(this);
        btnModifier.setText("✎");
        btnModifier.setTextSize(14f);
        btnModifier.setAllCaps(false);
        btnModifier.setPadding(0, 0, 0, 0);
        btnModifier.setBackgroundColor(Color.parseColor("#F59E0B"));
        btnModifier.setTextColor(Color.WHITE);
        btnModifier.setLayoutParams(paramsCarre);
        btnModifier.setGravity(Gravity.CENTER);
        btnModifier.setMinHeight(0);
        btnModifier.setMinimumHeight(0);
        btnModifier.setMinWidth(0);
        btnModifier.setMinimumWidth(0);
        btnModifier.setOnClickListener(v -> ouvrirEdition(med));

        // ✓ Marquer pris / Pris
        Button btnPris = new Button(this);
        btnPris.setText(rappel.isPris() ? "✓ Pris" : "Marquer pris");
        btnPris.setTextSize(11f);
        btnPris.setAllCaps(false);
        btnPris.setPadding(0, 0, 0, 0);
        btnPris.setBackgroundColor(rappel.isPris()
                ? Color.parseColor("#22C55E") : Color.parseColor("#2563EB"));
        btnPris.setTextColor(Color.WHITE);
        btnPris.setEnabled(!rappel.isPris());
        btnPris.setLayoutParams(paramsPris);
        btnPris.setGravity(Gravity.CENTER);
        btnPris.setMinHeight(0);
        btnPris.setMinimumHeight(0);
        btnPris.setMinWidth(0);
        btnPris.setMinimumWidth(0);

        btnPris.setOnClickListener(v -> {
            if (med.getStock() <= 0) {
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Plus de comprimés")
                        .setMessage("Il n'y a plus de " + med.getNom() + ".")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }
            int nouveauStock = Math.max(0, med.getStock() - 1);
            rappel.setPris(true);
            med.setPris(true);
            med.setStock(nouveauStock);

            btnPris.setText("✓ Pris");
            btnPris.setBackgroundColor(Color.parseColor("#22C55E"));
            btnPris.setEnabled(false);
            card.setCardBackgroundColor(Color.parseColor("#F0FDF4"));
            tvNom.setPaintFlags(tvNom.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            majStats();

            new Thread(() -> {
                try {
                    repo.update(med);
                    repo.updateStockParGroupe(med.getNom(), med.getDosage(), med.getFrequence(), nouveauStock);
                } catch (Exception e) {
                    Log.e("TEST_ROOM", "Erreur update", e);
                }
            }).start();
        });

        // ✕ Supprimer
        Button btnSuppr = new Button(this);
        btnSuppr.setText("✕");
        btnSuppr.setTextSize(14f);
        btnSuppr.setAllCaps(false);
        btnSuppr.setPadding(0, 0, 0, 0);
        btnSuppr.setBackgroundColor(Color.parseColor("#EF4444"));
        btnSuppr.setTextColor(Color.WHITE);
        btnSuppr.setLayoutParams(paramsCarre);
        btnSuppr.setGravity(Gravity.CENTER);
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
                                for (Rappel r : rappels) {
                                    Medicament m = r.getMedicament();
                                    if (m.getNom().equals(med.getNom())
                                            && m.getDosage().equals(med.getDosage())
                                            && m.getFrequence().equals(med.getFrequence())) {
                                        ReminderScheduler.cancel(MainActivity.this, m.getId());
                                    }
                                }
                                repo.deleteByGroupe(med.getNom(), med.getDosage(), med.getFrequence());
                                runOnUiThread(this::chargerRappelsDansUi);
                            } catch (Exception e) {
                                Log.e("TEST_ROOM", "Erreur suppression", e);
                            }
                        }).start();
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        ligneHaut.addView(tvNom);
        ligneHaut.addView(btnModifier);
        ligneHaut.addView(btnPris);
        ligneHaut.addView(btnSuppr);

        // Heure + fréquence
        TextView tvHeure = new TextView(this);
        String texteHeure = rappel.getHeure() + " • " + med.getFrequence();
        if (med.getIntervalleHeures() > 0) {
            texteHeure += " (toutes les " + med.getIntervalleHeures() + "h)";
        }
        tvHeure.setText(texteHeure);
        tvHeure.setTextSize(13f);
        tvHeure.setTextColor(Color.parseColor("#2563EB"));
        tvHeure.setPadding(0, 8, 0, 0);

        // Badge stock
        TextView tvStock = new TextView(this);
        int stock = med.getStock();
        int seuil = new PreferencesHelper(this).getSeuilAlerte();
        if (stock <= 0) {
            tvStock.setText("🔴 Plus de comprimés");
            tvStock.setTextColor(Color.parseColor("#DC2626"));
        } else if (stock <= seuil) {
            tvStock.setText("⚠️ Plus que " + stock + " comprimés");
            tvStock.setTextColor(Color.parseColor("#B45309"));
        } else {
            tvStock.setText(stock + " comprimés");
            tvStock.setTextColor(Color.parseColor("#16A34A"));
        }
        tvStock.setTextSize(12f);
        tvStock.setTypeface(null, Typeface.BOLD);
        tvStock.setPadding(0, 6, 0, 0);

        inner.addView(ligneHaut);
        inner.addView(tvHeure);
        inner.addView(tvStock);

        if (med.getDateFin() != null && !med.getDateFin().isEmpty()) {
            TextView tvFin = new TextView(this);
            tvFin.setText("Jusqu'au " + med.getDateFin());
            tvFin.setTextSize(12f);
            tvFin.setTextColor(Color.parseColor("#94A3B8"));
            tvFin.setPadding(0, 4, 0, 0);
            inner.addView(tvFin);
        }

        card.addView(inner);
        containerRappels.addView(card);
    }

    private void ouvrirEdition(Medicament med) {
        Intent intent = new Intent(this, AjouterMedicamentActivity.class);
        intent.putExtra("modeEdition", true);
        intent.putExtra("medId", med.getId());
        intent.putExtra("nom", med.getNom());
        intent.putExtra("dosage", med.getDosage());
        intent.putExtra("frequence", med.getFrequence());
        intent.putExtra("heure", med.getHeureRappel());
        intent.putExtra("intervalle", med.getIntervalleHeures());
        intent.putExtra("dateFin", med.getDateFin());
        intent.putExtra("photoUri", med.getPhotoUri());
        intent.putExtra("notes", med.getNotes());
        intent.putExtra("stock", med.getStock());
        intent.putExtra("pris", med.isPris());
        launcherAjout.launch(intent);
    }
}