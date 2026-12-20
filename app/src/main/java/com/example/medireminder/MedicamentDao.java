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
}