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

    public long insert(Medicament med) {   // <-- modifié : void devient long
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
}