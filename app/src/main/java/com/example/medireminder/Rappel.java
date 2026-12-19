package com.example.medireminder;

public class Rappel {
    private Medicament medicament; // le médicament associé
    private String heure;         // heure de cette prise (ex: "08:00")
    private boolean pris;         // état de cette prise précise

    public Rappel(Medicament medicament, String heure) {
        this.medicament = medicament;
        this.heure = heure;
        this.pris = false;
    }

    public Medicament getMedicament() { return medicament; }
    public String getHeure() { return heure; }
    public boolean isPris() { return pris; }
    public void setPris(boolean pris) { this.pris = pris; }
}