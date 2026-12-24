package com.example.medireminder;

import android.content.Context;
import java.util.List;

public class MedicamentRepository {

    private final MedicamentDao dao;

    public MedicamentRepository(Context context) {
        dao = AppDatabase.getInstance(context).medicamentDao();
    }

    public List<Medicament> getAll() {
        return dao.getAll();
    }

    public long insert(Medicament med) {
        return dao.insert(med);
    }

    public void update(Medicament med) {
        dao.update(med);
    }

    public void delete(Medicament med) {
        dao.delete(med);
    }

    public Medicament getById(int id) {
        return dao.getById(id);
    }

    public void deleteByGroupe(String nom, String dosage, String frequence) {
        dao.deleteByGroupe(nom, dosage, frequence);
    }

    public void supprimerExpires(String aujourdhui) {
        dao.supprimerExpires(aujourdhui);
    }

    public void updateStockParGroupe(String nom, String dosage, String frequence, int nouveauStock) {
        dao.updateStockParGroupe(nom, dosage, frequence, nouveauStock);
    }
}