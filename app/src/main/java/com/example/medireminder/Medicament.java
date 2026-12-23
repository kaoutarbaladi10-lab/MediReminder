package com.example.medireminder;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicaments")
public class Medicament {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nom;
    private String dosage;
    private String heureRappel;
    private boolean pris;
    private String frequence;
    private String notes;
    private int intervalleHeures;
    private String photoUri;
    private String dateFin;

    // 👇 NOUVEAUX CHAMPS
    private int stock;
    private int seuilAlerte;

    public Medicament() {
        this.nom = "";
        this.dosage = "";
        this.heureRappel = "";
        this.pris = false;
        this.frequence = "1 fois/jour";
        this.notes = "";
        this.intervalleHeures = 0;
        this.photoUri = null;
        this.dateFin = null;
        this.stock = 20;
        this.seuilAlerte = 5;
    }

    public Medicament(String nom, String dosage, String heureRappel) {
        this.nom = nom;
        this.dosage = dosage;
        this.heureRappel = heureRappel;
        this.pris = false;
        this.intervalleHeures = 0;
        this.photoUri = null;
        this.dateFin = null;
        this.stock = 20;
        this.seuilAlerte = 5;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getHeureRappel() { return heureRappel; }
    public void setHeureRappel(String heureRappel) { this.heureRappel = heureRappel; }

    public boolean isPris() { return pris; }
    public void setPris(boolean pris) { this.pris = pris; }

    public String getFrequence() { return frequence; }
    public void setFrequence(String frequence) { this.frequence = frequence; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getIntervalleHeures() { return intervalleHeures; }
    public void setIntervalleHeures(int intervalleHeures) { this.intervalleHeures = intervalleHeures; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
}