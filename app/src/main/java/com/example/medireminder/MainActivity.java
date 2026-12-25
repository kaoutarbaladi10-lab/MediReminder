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

        repo = new MedicamentRepository(getApplicationContext());

        ImageView btnPlus = findViewById(R.id.btnPlus);
        btnPlus.setOnClickListener(v ->
                launcherAjout.launch(new Intent(this, AjouterMedicamentActivity.class)));

        demanderPermissions();

        // ⚙️ Paramètres

        int[] pages = {R.id.pageHome, R.id.pageMeds, R.id.pageStats, R.id.pagePlus};
        int[] onglets = {R.id.navAccueil, R.id.navMeds, R.id.navStats, R.id.navPlus};
        for (int i = 0; i < 4; i++) {
            final int k = i;
            findViewById(onglets[i]).setOnClickListener(v -> {
                for (int j = 0; j < 4; j++) {
                    findViewById(pages[j]).setVisibility(j == k ? View.VISIBLE : View.GONE);
                    LinearLayout item = findViewById(onglets[j]);
                    int couleur = getColor(j == k ? R.color.bluePrimary : R.color.textGray);
                    ((ImageView) item.getChildAt(0)).setColorFilter(couleur);
                    ((TextView) item.getChildAt(1)).setTextColor(couleur);
                }
            });
        }
        findViewById(getIntent().getIntExtra("onglet", R.id.navAccueil)).performClick();
        findViewById(R.id.btnPlus2).setOnClickListener(v -> btnPlus.performClick());
        findViewById(R.id.btnCloche).setOnClickListener(v -> startActivity(new Intent(this, ParametresRappelActivity.class)));
        findViewById(R.id.btnModeRappel).setOnClickListener(v -> startActivity(new Intent(this, ParametresRappelActivity.class)));
        findViewById(R.id.btnReglages).setOnClickListener(v -> startActivity(new Intent(this, ParametresActivity.class)));
        ((TextView) findViewById(R.id.tvDate)).setText(new java.text.SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRANCE).format(new java.util.Date()));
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
            android.content.SharedPreferences h = getSharedPreferences("histo", MODE_PRIVATE);
            String jour = cle(java.util.Calendar.getInstance());
            List<Medicament> tous = repo.getAll();
            if (!jour.equals(h.getString("jour", jour))) {
                for (Medicament x : tous) { x.setPris(false); repo.update(x); }
            }
            h.edit().putString("jour", jour).apply();
            tous.sort((x, y) -> x.getHeureRappel().compareTo(y.getHeureRappel()));
            runOnUiThread(() -> {
                rappels.clear();
                containerRappels.removeAllViews();
                LinearLayout liste = findViewById(R.id.listeJour);
                liste.removeAllViews();
                Medicament suivant = null;
                for (Medicament x : tous) {
                    Rappel r = new Rappel(x, x.getHeureRappel());
                    r.setPris(x.isPris());
                    rappels.add(r);
                    afficherRappel(r);
                    TextView t = new TextView(this);
                    t.setText(x.getHeureRappel() + "    " + x.getNom());
                    t.setTextSize(15);
                    t.setPadding(0, 12, 0, 12);
                    t.setTextColor(getColor(R.color.textDark));
                    t.setCompoundDrawablesWithIntrinsicBounds(0, 0, x.isPris() ? R.drawable.ic_check : R.drawable.ic_clock, 0);
                    liste.addView(t);
                    if (suivant == null && !x.isPris()) suivant = x;
                }
                Medicament s = suivant;
                ((TextView) findViewById(R.id.tvProchain)).setText(s == null ? "--:--" : s.getHeureRappel());
                ((TextView) findViewById(R.id.tvNext)).setText(s == null ? "Aucune prise en attente" : s.getNom() + "\n" + s.getDosage());
                findViewById(R.id.btnPrendre).setEnabled(s != null);
                findViewById(R.id.btnPrendre).setOnClickListener(v -> prendre(s));
                majStats();
            });
        }).start();
    }

    private void prendre(Medicament med) {
        if (med.getStock() <= 0) {
            android.widget.Toast.makeText(this, "Plus de comprimés", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        int stock = med.getStock() - 1;
        med.setPris(true);
        med.setStock(stock);
        new Thread(() -> {
            repo.update(med);
            repo.updateStockParGroupe(med.getNom(), med.getDosage(), med.getFrequence(), stock);
            chargerRappelsDansUi();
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

    private String cle(java.util.Calendar c) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    private void anneau(int barre, int texte, int pct) {
        ((android.widget.ProgressBar) findViewById(barre)).setProgress(pct);
        ((TextView) findViewById(texte)).setText(pct + "%");
    }

    private void majStats() {
        int pris = 0;
        for (Rappel r : rappels) if (r.isPris()) pris++;
        int pct = rappels.isEmpty() ? 0 : pris * 100 / rappels.size();
        anneau(R.id.progressJour, R.id.tvPourcent, pct);
        android.content.SharedPreferences h = getSharedPreferences("histo", MODE_PRIVATE);
        java.util.Calendar c = java.util.Calendar.getInstance();
        if (!rappels.isEmpty()) h.edit().putInt(cle(c), pct).apply();
        c.add(java.util.Calendar.DAY_OF_YEAR, -((c.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7));
        int[] barres = {R.id.bar0, R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4, R.id.bar5, R.id.bar6};
        int somme = 0, n = 0;
        for (int id : barres) {
            int v = h.getInt(cle(c), -1);
            if (v >= 0) { somme += v; n++; }
            View b = findViewById(id);
            b.getLayoutParams().height = (int) ((4 + Math.max(v, 0) * 0.8f) * getResources().getDisplayMetrics().density);
            b.requestLayout();
            c.add(java.util.Calendar.DAY_OF_YEAR, 1);
        }
        anneau(R.id.progressSemaine, R.id.tvSemaine, n == 0 ? 0 : somme / n);
        java.util.Calendar d = java.util.Calendar.getInstance();
        if (pct < 100) d.add(java.util.Calendar.DAY_OF_YEAR, -1);
        int serie = 0;
        while (h.getInt(cle(d), 0) == 100) { serie++; d.add(java.util.Calendar.DAY_OF_YEAR, -1); }
        ((TextView) findViewById(R.id.tvSerie)).setText("Série actuelle : " + serie + " j");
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
    private int couleurCarte() {
        boolean sombre = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        return sombre ? 0xFF1E293B : 0xFFFFFFFF;
    }

    private void afficherRappel(Rappel rappel) {
        Medicament med = rappel.getMedicament();
        View v = getLayoutInflater().inflate(R.layout.item_rappel, containerRappels, false);
        v.setBackgroundColor(couleurCarte());
        ((TextView) v.findViewById(R.id.tvNom)).setText(med.getNom());
        String type = getSharedPreferences("types", MODE_PRIVATE).getString(med.getNom(), "Comprimé");
        ((TextView) v.findViewById(R.id.tvDetail)).setText(type + ", " + med.getDosage());
        ((TextView) v.findViewById(R.id.tvHeure)).setText(med.getHeureRappel());
        ((TextView) v.findViewById(R.id.tvStock)).setText(med.getStock() <= new PreferencesHelper(this).getSeuilAlerte()
                ? "Stock faible : " + med.getStock() : "Actif");
        ImageView photo = v.findViewById(R.id.ivPhoto);
        int[] pilules = {R.drawable.ic_pill_y, R.drawable.ic_pill, R.drawable.ic_pill_b};
        photo.setImageResource(pilules[containerRappels.getChildCount() % 3]);
        if (med.getPhotoUri() != null && !med.getPhotoUri().isEmpty())
            photo.setImageURI(Uri.fromFile(new java.io.File(med.getPhotoUri())));
        Button b = v.findViewById(R.id.btnPris);
        if (med.isPris()) { b.setText("Pris"); b.setEnabled(false); b.setBackgroundResource(R.drawable.bg_button_green); }
        b.setOnClickListener(x -> prendre(med));
        v.findViewById(R.id.btnModifier).setOnClickListener(x -> ouvrirEdition(med));
        v.findViewById(R.id.btnSuppr).setOnClickListener(x -> new android.app.AlertDialog.Builder(this)
                .setMessage("Supprimer " + med.getNom() + " ?")
                .setNegativeButton("Non", null)
                .setPositiveButton("Oui", (d, w) -> new Thread(() -> {
                    for (Medicament o : repo.getAll())
                        if (o.getNom().equals(med.getNom()) && o.getDosage().equals(med.getDosage())
                                && o.getFrequence().equals(med.getFrequence()))
                            ReminderScheduler.cancel(this, o.getId());
                    repo.deleteByGroupe(med.getNom(), med.getDosage(), med.getFrequence());
                    chargerRappelsDansUi();
                }).start())
                .show());
        containerRappels.addView(v);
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