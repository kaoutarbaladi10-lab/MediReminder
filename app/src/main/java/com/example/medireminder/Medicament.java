package com.example.medireminder;

public class Medicament {
    private String nom;
    private String dosage;
    private String heureRappel;
    private boolean pris;
    private String frequence;
    private String notes;
    private int intervalleHeures; // AJOUT : 0 si pas d'intervalle (1 fois/jour)
    private String photoUri;

    public Medicament(String nom, String dosage, String heureRappel) {
        this.nom = nom;
        this.dosage = dosage;
        this.heureRappel = heureRappel;
        this.pris = false;
        this.intervalleHeures = 0;
        this.photoUri = null;
    }

    // Getters / Setters existants...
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

    // AJOUT
    public int getIntervalleHeures() { return intervalleHeures; }
    public void setIntervalleHeures(int intervalleHeures) { this.intervalleHeures = intervalleHeures; }
    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }
}