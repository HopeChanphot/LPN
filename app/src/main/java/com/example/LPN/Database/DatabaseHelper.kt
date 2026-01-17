package com.example.LPN.Database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "my_database.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "master_table"
//        const val COLUMN_ID = "id"
        const val COLUMN_ASSET_ID = "assetId"
        const val COLUMN_DESCRIPTION = "description"

        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE $TABLE_NAME (" +
//                    "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "$COLUMN_ASSET_ID TEXT," +
                    "$COLUMN_DESCRIPTION TEXT)"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertData(assetId: String, description: String) {
        val db = this.writableDatabase
        val sql = "INSERT INTO $TABLE_NAME ($COLUMN_ASSET_ID, $COLUMN_DESCRIPTION) VALUES (?, ?)"
        db.execSQL(sql, arrayOf(assetId, description))
    }

    fun findByAssetId(assetId: String): Master? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_NAME, arrayOf(COLUMN_ASSET_ID, COLUMN_DESCRIPTION),
            "$COLUMN_ASSET_ID=?", arrayOf(assetId),
            null, null, null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val foundAssetId = it.getString(it.getColumnIndexOrThrow(COLUMN_ASSET_ID))
                val description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                return Master( foundAssetId, description)
            }
        }
        return null
    }
}

data class Master(val assetId: String, val description: String)



