package com.example.movieapplication.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movieapplication.model.Movie

@Dao
interface MovieDao {
    @Insert(onConflict =OnConflictStrategy.REPLACE)
    suspend fun insertData(movie : Movie)

    @Query("SELECT * FROM movies")
    fun selectData(): LiveData<List<Movie>>

    @Delete
    suspend fun deleteData(movie: Movie)
}
