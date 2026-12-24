package com.example.medireminder;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface MedicamentDao {

    @Query("SELECT * FROM medicaments")
    List<Medicament> getAll();

    @Insert
    long insert(Medicament med);

    @Update
    void update(Medicament med);

    @Delete
    void delete(Medicament med);

    @Query("SELECT * FROM medicaments WHERE id = :id")
    Medicament getById(int id);

    @Query("DELETE FROM medicaments WHERE nom = :nom AND dosage = :dosage AND frequence = :frequence")
    void deleteByGroupe(String nom, String dosage, String frequence);

    @Query("DELETE FROM medicaments WHERE dateFin IS NOT NULL AND dateFin != '' AND dateFin < :aujourdhui")
    void supprimerExpires(String aujourdhui);

    @Query("UPDATE medicaments SET stock = :nouveauStock WHERE id = :id")
    void updateStock(int id, int nouveauStock);

    @Query("UPDATE medicaments SET stock = :nouveauStock WHERE nom = :nom AND dosage = :dosage AND frequence = :frequence")
    void updateStockParGroupe(String nom, String dosage, String frequence, int nouveauStock);
}