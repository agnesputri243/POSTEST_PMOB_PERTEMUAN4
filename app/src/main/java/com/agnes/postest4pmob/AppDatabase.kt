    package com.agnes.postest4pmob.data

    import android.content.Context
    import androidx.room.Database
    import androidx.room.Room
    import androidx.room.RoomDatabase

    @Database(entities = [Warga::class], version = 1)
    abstract class AppDatabase : RoomDatabase() {
        abstract fun wargaDao(): WargaDao

        companion object {
            private var INSTANCE: AppDatabase? = null
            fun getDatabase(context: Context): AppDatabase {
                return INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "warga_db"
                ).build().also { INSTANCE = it }
            }
        }
    }