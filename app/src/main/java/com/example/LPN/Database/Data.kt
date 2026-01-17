//package com.example.LPN.Database
//
//import android.content.ContentValues
//import android.content.Context
//import android.database.sqlite.SQLiteDatabase
//import android.database.sqlite.SQLiteOpenHelper
//import java.io.File
//import java.io.FileOutputStream
//
//
//var name: String?=null
//var quantity2: Int?=0
//var quantity1: Int?=0
//var item_code: String?=""
//var master_name: String?=""
//var master_price:String? = ""
//
//
//var bar_code: String?=""
//
//
//var item_tran: Int?=0
//var qty_tran: Int?=0
//var new_item: Int?=0
//var date: String?=""
//
//var item_master: Int?=0
//var qty_master: Int?=0
//
//var view_ic:String? = ""
//var view_name:String? = ""
//var view_price:String? = ""
//var view_bc:String? = ""
//
//
//class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
//
//    companion object {
//        private const val DATABASE_NAME = "UserDatabase.db"
//        private const val DATABASE_VERSION = 1
//        private const val TABLE_NAME = "UserCredentials"
//        private const val COLUMN_USERNAME = "username"
//        private const val COLUMN_PASSWORD = "password"
//    }
//
//    override fun onCreate(db: SQLiteDatabase) {
//        val createTableStatement = """
//            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
//                $COLUMN_USERNAME TEXT PRIMARY KEY,
//                $COLUMN_PASSWORD TEXT
//            )
//        """.trimIndent()
//        db.execSQL(createTableStatement)
//    }
//
//    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
//        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
//        onCreate(db)
//    }
//
//    fun addUser(username: String, password: String) {
//        val values = ContentValues().apply {
//            put(COLUMN_USERNAME, username)
//            put(COLUMN_PASSWORD, password)
//        }
//        val db = this.writableDatabase
//        db.insert(TABLE_NAME, null, values)
//        db.close()
//    }
//
//    fun checkUser(username: String, password: String): Boolean {
//        val db = this.readableDatabase
//        val selection = "$COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?"
//        val selectionArgs = arrayOf(username, password)
//        val cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null)
//        val userExists = cursor.count > 0
//        cursor.close()
//        db.close()
//        return userExists
//    }
//}

