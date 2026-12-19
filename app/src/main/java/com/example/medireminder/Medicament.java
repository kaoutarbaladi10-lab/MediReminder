package com.example.medireminder;

public class Medicament {
    private String nom;
    private String dosage;
    private String heureRappel;
    private boolean pris; // false = pas encore pris, true = prise effectuée
    private String frequence;
    private String notes;


    public Medicament(String nom, String dosage, String heureRappel) {
        this.nom = nom;
        this.dosage = dosage;
        this.heureRappel = heureRappel;
        this.pris = false;
    }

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
}
