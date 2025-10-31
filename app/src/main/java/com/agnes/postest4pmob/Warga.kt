    package com.agnes.postest4pmob.data

    import androidx.room.Entity
    import androidx.room.PrimaryKey

    @Entity(tableName = "warga")
    data class Warga(
        val name: String,
        val nik: String,
        val kabupaten: String,
        val kecamatan: String,
        val desa: String,
        val rt: String,
        val rw: String,
        val gender: String,
        val status: String,
        @PrimaryKey(autoGenerate = true) val id: Int = 0
    )