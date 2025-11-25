package com.example.movieapplication.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.movieapplication.dao.MovieDao
import com.example.movieapplication.model.Movie

@Database(entities = [Movie::class], version = 1, exportSchema = false)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun getMovieDao() : MovieDao
    companion object{
        @Volatile
        var INSTANCE : MovieDatabase ?=null
        fun getDatabase(context: Context) : MovieDatabase?{
            if(INSTANCE==null){
                synchronized(MovieDatabase::class){
                    INSTANCE= Room.databaseBuilder(context.applicationContext,
                        MovieDatabase::class.java,
                        "news_database")
                        .build()
                }

            }
            return INSTANCE
        }

    }

}