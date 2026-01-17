package com.example.LPN



import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.LPN.Database.DatabaseHelper
import com.example.LPN.Database.UserCredentials
import com.example.LPN.Modle.ScannedBarcodeRepository
import com.example.tscdll.TSCActivity
import com.opencsv.CSVReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.database.sqlite.SQLiteDatabase



//var noti: String?="Select Master File"
var master_date: String?="Master File not selected"
var master_path: String?=null
var user_branch: String? = ""
var extension:String? = ""
var user:String = ""
//test
//var user:String? = null

var uri:Uri? = null
var branchList = ArrayList<String>()


class MainActivity : AppCompatActivity() {


    private val tscDll = TSCActivity() // BT


    private lateinit var etText1: EditText


    companion object {


        private const val REQUEST_LOCATION_PERMISSION = 1

        private const val REQUEST_CODE_SELECT_FILE = 1
        private const val REQUEST_ENABLE_BT = 2

        private const val PDFName = "test_2inch.pdf"
        private val file =
            File(Environment.getExternalStorageDirectory().path + "/Download/$PDFName")

        private const val paperWidth = 50
        private const val paperHeight = 100
        private const val speed = 4
        private const val density = 15
        private const val sensor = 0
        private const val sensorDistance = 0
        private const val sensorOffset = 0

        var databaseServer = ""
        var databaseName = ""
        var databaseUser = ""
        var databasePassword = ""


    }

    //    private val tscDll = TSCActivity()
    private lateinit var scanButton: Button


    private val REQUEST_CODE_SELECT_FILE = 1
    private var selectedFileUri: Uri? = null
    private lateinit var lblFilePath: TextView
    private var importDialog: AlertDialog? = null


    private lateinit var dbHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase

//    private lateinit var db: AppDatabase // Room database instance

    private lateinit var lbl: TextView
    private lateinit var btnimport: TextView
    private lateinit var scan: Button
    private lateinit var mTopToolbar: Toolbar
    private lateinit var exit: Button
    private lateinit var cond: TextView
    private var progressBar: ProgressBar? = null
    private val DB_PATH = "/data/data/com.example.TSC_sp/databases"
    private val REAL_DATABASE = "database.db"
    private var MASTER: String? = null
    private var Tran: String? = null
    private var All: String? = null
    internal lateinit var dialog: AlertDialog
    private var progressBar1: ProgressBar? = null
    internal lateinit var export1: Button
    internal lateinit var export2: Button
    val requestcode = 1
    var selectedItems = -1
    var STORAGE_PERMISSION_CODE = 1


    private lateinit var mToggle: ActionBarDrawerToggle
    private lateinit var userCredentialsList: List<UserCredentials>

    private var dialogView: View? = null

    val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    private val REQUEST_PERMISSION_CODE = 100


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        if (bluetoothAdapter?.isEnabled == false) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
        }


        checkBluetoothPermissions()


//        loadLoacle()
//        loadvalue()

        dbHelper = DatabaseHelper(this)
        db = dbHelper.writableDatabase

        setContentView(R.layout.activity_main)

//        db=DataBaseHelper(this)
//        db.openDatabase()
//        db.getTransactionSummery()
//        db.getMasterSummery()
//        summery()

        mTopToolbar = findViewById(R.id.my_toolbar)
        setSupportActionBar(mTopToolbar)

        val scanButton = findViewById<Button>(R.id.button_scan)
        val connectb = findViewById<Button>(R.id.button)

        val buttonNew = findViewById<ImageView>(R.id.btn_new)

        val buttonNew2 = findViewById<ImageView>(R.id.btn_new2)

        val buttonSearch = findViewById<ImageView>(R.id.search)
        val buttonClear = findViewById<ImageView>(R.id.clear)
        //       val buttonImport = findViewById<ImageView>(R.id.imp)
        val buttonExport = findViewById<ImageView>(R.id.export)

        val buttonShowImportDialog = findViewById<ImageView>(R.id.imp)


// Usage
        val apkPath = "/Download/app-debug.apk" // Replace with the actual file path

        /*Drawer for menu setting*/
//        val mDrawerLayout=findViewById<DrawerLayout>(R.id.drawlayout)
//        mToggle=ActionBarDrawerToggle(this, mDrawerLayout, R.string.open, R.string.close)
//
//        mDrawerLayout.addDrawerListener(mToggle)
//
//        supportActionBar?.setDisplayHomeAsUpEnabled(true)
//        supportActionBar?.setHomeButtonEnabled(true)

        etText1 = findViewById(R.id.iptext)

//        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "my-database").build()


        scanButton.setOnClickListener {

        }
        connectb.setOnClickListener {

            try {
                tscDll.openport(etText1.text.toString()) // BT
                // tscDll.openport(etText1.text.toString(), 9100) // NET

                tscDll.sendcommand("SIZE 75 mm, 50 mm\r\n")
                tscDll.sendcommand("SPEED 4\r\n")
                tscDll.sendcommand("DENSITY 12\r\n")
                tscDll.sendcommand("CODEPAGE UTF-8\r\n")
                tscDll.sendcommand("SET TEAR ON\r\n")
                tscDll.sendcommand("SET COUNTER @1 1\r\n")
                tscDll.sendcommand("@1 = \"0001\"\r\n")

                tscDll.clearbuffer()
                tscDll.sendcommand("TEXT 100,300,\"ROMAN.TTF\",0,12,12,@1\r\n")
                tscDll.sendcommand("TEXT 100,400,\"ROMAN.TTF\",0,12,12,\"TEST FONT\"\r\n")
                tscDll.barcode(100, 100, "128", 100, 1, 0, 3, 3, "123456789")
                tscDll.printerfont(100, 250, "3", 0, 1, 1, "987654321")
                tscDll.printlabel(2, 1)

                tscDll.closeport(5000)

            } catch (ex: Exception) {
                // Handle exception
            }
        }


        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                REQUEST_PERMISSION_CODE
            )
        }



        buttonNew.setOnClickListener {
//            showDialogAnimation(R.style.DialogSlide, this)
            val intent = Intent(this, Counting::class.java)
            ///    deleteApk(apkPath)

            startActivity(intent)
        }

        buttonNew2.setOnClickListener {
//            showDialogAnimation(R.style.DialogSlide, this)
            val intent = Intent(this, Counting2::class.java)
            ///    deleteApk(apkPath)

            startActivity(intent)
        }


        buttonClear.setOnClickListener {
            clearDialog(this)
        }


        buttonShowImportDialog.setOnClickListener {
            showImportDialog()
        }

        buttonExport.setOnClickListener {

            exportScannedDataToFile(this)

//            branchList = db.getBranch()
//            if(branchList.isEmpty()){
//                Toast.makeText(this, "Da is empty", Toast.LENGTH_SHORT).show()
//            }else{
//                exportDialog(R.style.DialogSlide, this)
//            }
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
//            Toast.makeText(
//                this, "Storage Permission is Granted",
//                Toast.LENGTH_SHORT
//            ).show();
        } else {
            requestStoragePermission();
        }

    }

    /*show summery data on main page*/
    private fun summery() {


    }

    private fun requestStoragePermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE
            )
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), STORAGE_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission GRANTED", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission GRANTED", Toast.LENGTH_SHORT).show()
            }
        }

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission GRANTED", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission GRANTED", Toast.LENGTH_SHORT).show()
            }
        }
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // Permission granted
            } else {
                // Permission denied
                Toast.makeText(this, "Permission denied to read your External storage", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /*dialog page for user record*/
    private fun showDialogAnimation(type: Int, context: Context) {
        val builder = AlertDialog.Builder(this)
        val inflater = this.layoutInflater
        val view = inflater.inflate(R.layout.layout_dialog, null)
        builder.setView(view)
        val dialog: AlertDialog = builder.create()
        dialog.window?.attributes?.windowAnimations = type
        dialog.setMessage(context.getString(R.string.info))
        dialog.show()

        val editTextDate = view.findViewById<EditText>(R.id.edit_date)
        val editTextLocation = view.findViewById<EditText>(R.id.edit_location)
        val editTextBranch = view.findViewById<EditText>(R.id.edit_branch)
        val editTextUser = view.findViewById<EditText>(R.id.edit_user)
        val dateF = SimpleDateFormat("dd/MM/yy", Locale.ENGLISH)
        val date = dateF.format(Calendar.getInstance().time)
        editTextDate.setText(date.toString())
        val c = Calendar.getInstance()
        var year = c.get(Calendar.YEAR)
        var month = c.get(Calendar.MONTH)
        var day = c.get(Calendar.DAY_OF_MONTH)

        editTextDate.setOnClickListener {
            val dpd = DatePickerDialog(
                this,
                DatePickerDialog.OnDateSetListener { _, myear, mmonth, mday ->
                    day = mday
                    month = mmonth + 1
                    year = myear

                    editTextDate.setText("$day/$month/$year")

                    record_date = editTextDate.text.toString()
                },
                year,
                month,
                day
            )
            dpd.show()
        }


        val buttonNext = view.findViewById<Button>(R.id.btn_next)
        buttonNext.setOnClickListener {
            if (editTextDate.text.toString() == "" || editTextBranch.text.toString() == "" || editTextLocation.text.toString() == "") {
                Toast.makeText(this, "Please fill the fields", Toast.LENGTH_SHORT).show()
            } else {
                record_location = editTextLocation.text.toString()
                record_date = editTextDate.text.toString()
                user_branch = editTextBranch.text.toString()
                user = editTextUser.text.toString()
                record_user = editTextUser.text.toString()



                dialog.dismiss()
                val intent = Intent(this, Counting::class.java)
                startActivity(intent)
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            }
        }
    }


//    private fun importDialog(type: Int, context: Context) {
//        val builder= AlertDialog.Builder(this)
//        val inflater=this.layoutInflater
//        val view=inflater.inflate(R.layout.import__dialog, null)
//        builder.setView(view)
//        val dialog: AlertDialog=builder.create()
//        dialog.window?.attributes?.windowAnimations=type
//        dialog.setMessage(context.getString(R.string.open_master))
//        lbl=EditText(this)
//        lbl=view.findViewById(R.id.edit_master)
//        lbl.hint= " Select Master File"
//        progressBar = view.findViewById(R.id.progress_bar)
//        progressBar!!.visibility = View.GONE
//        cond = view.findViewById(R.id.in_cond)
//        cond.setText("Importing ...")
//        cond.visibility = View.GONE
//        dialog.show()
//
//        db=DatabaseHelper(this)
//        //val async = AsyncTaskRunner(this)
//
//
//        btnimport=view.findViewById(R.id.edit_master)
//
//        btnimport.setOnClickListener {
//            cond!!.visibility = View.GONE
//            val fileintent=Intent(Intent.ACTION_GET_CONTENT)
//            fileintent.type="*/*"
//            fileintent.addCategory(Intent.CATEGORY_OPENABLE)
//            fileintent.putExtra("android.content.extra.SHOW_ADVANCED", true)
//            try {
//                startActivityForResult(fileintent, requestcode)
//                dialog.show()
//            } catch (e: ActivityNotFoundException) {
//                lbl.text="No activity can handle picking a file. Showing alternatives."
//            }
//        }
//
//        scan=view.findViewById<Button>(R.id.btn_scan)
//        scan.setOnClickListener {
//            cond.text = "Importing ..."
//            cond!!.visibility = View.VISIBLE
//            scan.isEnabled = false
//            exit.isEnabled = false
//            if(btnimport.text.toString().isEmpty()){
//                Toast.makeText(this, "Please select master file", Toast.LENGTH_SHORT).show()
//            }
//            else{
//                asyncPG()
//
//            }
//
//            dialog.dismiss()
//
//        }
//
//        exit = view.findViewById<Button>(R.id.btn_cancle)
//        exit.setOnClickListener {
//            dialog.dismiss()
//            uri = null
//        }
//
//
//    }


    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("ddMMyyyy_HHmmss")
        return sdf.format(Date())
    }

    fun generateNoteOnSD(context: Context, sFileName: String) {
        try {
            val root = File("/storage/emulated/0/Download/")
            if (!root.exists()) {
                root.mkdirs()
            }
            val gpxfile = File(root, sFileName)
            val writer = FileWriter(gpxfile)
        } catch (e: IOException) {
            e.printStackTrace()
        }

    }


    private fun getFileName(uri: Uri): String {
        var fileName = ""
        uri.let { returnUri ->
            contentResolver.query(returnUri, null, null, null, null)
        }?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            cursor.moveToFirst()
            fileName = cursor.getString(nameIndex)
        }
        return fileName
    }


    private fun showDialog() {
        // Late initialize an alert dialog object
        lateinit var dialog: androidx.appcompat.app.AlertDialog


        // Initialize a new instance of alert dialog builder object
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)

        // Set a title for alert dialog
//        builder.setTitle("Wanna Quit?")

        // Set a message for alert dialog
        builder.setMessage(R.string.sure)


        // On click listener for dialog buttons
        val dialogClickListener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                DialogInterface.BUTTON_POSITIVE -> {
                    val db = this.openOrCreateDatabase(REAL_DATABASE, Context.MODE_PRIVATE, null)
                    val tableName = "Transaction_table"
                    db.execSQL("delete from $tableName")
                    dialog.dismiss()
                    val a = Intent(this, MainActivity::class.java)
                    a.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(a)
                    Toast.makeText(this, "Database Cleared", Toast.LENGTH_SHORT).show()
                }

                DialogInterface.BUTTON_NEUTRAL -> {
                    dialog.dismiss()
                }
            }

        }
        // Set the alert dialog positive/yes button
        builder.setPositiveButton("YES", dialogClickListener)

        // Set the alert dialog neutral/cancel button
        builder.setNeutralButton("CANCEL", dialogClickListener)


        // Initialize the AlertDialog using builder object
        dialog = builder.create()

        // Finally, display the alert dialog
        dialog.show()
    }


    private fun clearDialog(context: Context) {
        lateinit var dialog: AlertDialog
        val listItems = arrayOf(
            context.getString(R.string.master1), "Scanned Data", context.getString(
                R.string.all
            )
        )
        val builder = AlertDialog.Builder(this)

        val checkvalue = booleanArrayOf(
            false,
            false
        )
        builder.setTitle("Choose Database to Delete")
        builder.setSingleChoiceItems(
            listItems,
            -1,
            DialogInterface.OnClickListener() { dialoginterface, i ->

                if (i == 0) {
                    MASTER = "Master"
                    Tran = null
                    All = null
                    println(MASTER)
                    println(Tran)
                    println(All)
                }

                if (i == 1) {
                    Tran = "Transaction_table"
                    MASTER = null
                    All = null
                    println(MASTER)
                    println(Tran)
                    println(All)
                }

                if (i == 2) {
                    All = "Transaction_table"
                    Tran = null
                    MASTER = "Master"
                    println(MASTER)
                    println(Tran)
                    println(All)
                }

                if (i != 0 && i != 1 && i != 2) {
                    MASTER = null
                    Tran = null
                    All = null
                    println(MASTER)
                    println(Tran)
                    println(All)
                }
            })
//        builder.setMultiChoiceItems(listItems,checkvalue,DialogInterface.OnMultiChoiceClickListener() {dialogInterface,i,_->
//
//
//            if (i == 0) {
//                MASTER = "Master"
//                println(MASTER)
//            }
//
//            if (i == 1) {
//                Tran = "Transaction_table"
//                println(Tran)
//            }
//
//        })

        builder.setPositiveButton("Clear", DialogInterface.OnClickListener() { _, _ ->

            val db = this.openOrCreateDatabase(REAL_DATABASE, Context.MODE_PRIVATE, null)



            if (MASTER == null) {
                println("Master is null")
            } else {
                db.execSQL("delete from $MASTER")
            }


            if (Tran == null) {
                println("Tran is null")
            } else {
                db.execSQL("delete from $Tran")
            }

            if (All == null) {
                println("ALL is null")
            } else {
                db.execSQL("delete from $All")
                db.execSQL("delete from $MASTER")
            }

            if (MASTER == null && Tran == null && All == null) {
                Toast.makeText(this, "Select one option", Toast.LENGTH_SHORT).show()
            }

            MASTER = null
            Tran = null
            All = null

            println(MASTER + Tran + All)

            dialog.dismiss()
            summery()
        })

        dialog = builder.create()
        dialog.show()
    }

//    private fun clearDialog() {
//        // Late initialize an alert dialog object
//        lateinit var dialog: androidx.appcompat.app.AlertDialog
//
//
//        // Initialize a new instance of alert dialog builder object
//        val builder=androidx.appcompat.app.AlertDialog.Builder(this)
//
//        // Set a message for alert dialog
//        builder.setMessage("Are you sure??")
//
//
//        // On click listener for dialog buttons
//        val dialogClickListener=DialogInterface.OnClickListener { _, which ->
//            when (which) {
//                DialogInterface.BUTTON_POSITIVE -> {
//                    val db=this.openOrCreateDatabase(REAL_DATABASE, Context.MODE_PRIVATE, null)
//                    val tableName="Transaction_table"
//                    db.execSQL("delete from $tableName")
//                    dialog.dismiss()
//                    summery()
//                    startActivity(Intent(applicationContext, MainActivity::class.java))
//                    Toast.makeText(this,"Database Cleared",Toast.LENGTH_SHORT).show()
//                }
//                DialogInterface.BUTTON_NEUTRAL -> {
//                    dialog.dismiss()
//                    summery()
//                }
//            }
//        }
//        // Set the alert dialog positive/yes button
//        builder.setPositiveButton("YES", dialogClickListener)
//
//        // Set the alert dialog neutral/cancel button
//        builder.setNeutralButton("CANCEL", dialogClickListener)
//
//
//        // Initialize the AlertDialog using builder object
//        dialog=builder.create()
//
//        // Finally, display the alert dialog
//        dialog.show()
//    }

    private fun changeLanguage(context: Context) {
        lateinit var dialog: AlertDialog
        val listItems = arrayOf(
            context.getString(R.string.english),
            context.getString(R.string.thai),
            context.getString(
                R.string.myanmar
            )
        )
        val builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.c_language)
        builder.setSingleChoiceItems(
            listItems,
            selectedItems,
            DialogInterface.OnClickListener() { dialogInterface, i ->
                if (i == 0) {
                    setLocale("en")
                    recreate()
                }

                if (i == 1) {
                    setLocale("th")
                    recreate()
                }

                if (i == 2) {
                    setLocale("my")
                    recreate()
                }
                setvalue(i)
                dialogInterface.dismiss()

            })
        dialog = builder.create()
        dialog.show()

    }

    private fun setLocale(lang: String) {

        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)

        var editor = getSharedPreferences("Settings", MODE_PRIVATE).edit()
        editor.putString("My_Lang", lang)
        editor.apply()

    }

    private fun loadLoacle() {
        var prefs = getSharedPreferences("Settings", Activity.MODE_PRIVATE)
        val language: String? = prefs.getString("My_Lang", "")
        println("RESULT" + language)
        setLocale(language!!)
    }

    private fun setvalue(v: Int) {

        var editor = getSharedPreferences("Settings", MODE_PRIVATE).edit()
        editor.putInt("value", v)
        editor.apply()

    }

    private fun loadvalue() {
        var prefs = getSharedPreferences("Settings", Activity.MODE_PRIVATE)
        val language: Int? = prefs.getInt("value", 0)
        selectedItems = prefs.getInt("value", 0)
        println("RESULT" + language)
        setvalue(language!!)

    }

//    private fun exportDialog(type: Int, context: Context) {
//
//        val builder = AlertDialog.Builder(this)
//        val inflater = this.layoutInflater
//        val view = inflater.inflate(R.layout.activity_export, null)
//        builder.setView(view)
//        dialog = builder.create()
//        dialog.window?.attributes?.windowAnimations = type
//        dialog.setMessage("Data will be exported to InternalStorage/Download/")
//        progressBar1 = view.findViewById(R.id.progress_bar)
//        progressBar1!!.visibility = View.GONE
//        dialog.show()
//
//        val spinnerBranch = view.findViewById<Spinner>(R.id.spinner_branch)
//        val arrayAdapter: ArrayAdapter<String> =
//            ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, branchList)
//        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        spinnerBranch.adapter = arrayAdapter
//
//
//        export1 = view.findViewById(R.id.btn_export)
//        export1.setOnClickListener {
//            progressBar1!!.visibility = View.VISIBLE
//
//            Handler().postDelayed({
//
//                val filepath = "/storage/emulated/0/Download/Stock.txt"
//                val file = File(filepath)
//                if (file.exists()) {
//                    export_txt()
////                Toast.makeText(this, "FILE EXPORT SUCCESSFUL", Toast.LENGTH_LONG).show()
//
//                } else {
//                    generateNoteOnSD(this, "/Stock.txt/")
//                    if (file.exists()) {
//                        export_txt()
////                    Toast.makeText(this, "FILE EXPORT SUCCESSFUL", Toast.LENGTH_LONG).show()
//                    } else {
//                        Toast.makeText(
//                            this,
//                            "EXPORT UNSUCCESSFUL. MAKE SURE TO GIVE STORAGE ACCESS",
//                            Toast.LENGTH_LONG
//                        ).show()
//                    }
//
//                }
//            }, 1000)
//
//
//        }
//
//        export2 = view.findViewById(R.id.btn_export_csv)
//        export2.setOnClickListener {
//            progressBar1!!.visibility = View.VISIBLE
//            export(spinnerBranch.selectedItem.toString())
//        }
//    }


//    private fun export_txt() {
//
//        progressBar1!!.visibility = View.GONE
//        export1.isEnabled = false
//        export2.isEnabled = false
//
//        try {
//           // db = DatabaseHelper(this)
//            val db = this.openOrCreateDatabase("database.db", Context.MODE_PRIVATE, null)
//            val selectQuery =
//                " SELECT * FROM Transaction_table"
//            val cursor = db.rawQuery(selectQuery, null)
//            var rowcount: Int
//            var colcount: Int
//
////                val saveFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Stock.txt")
//
//            //   val saveFile=File("/sdcard/Download/Stock.txt")
//
////                val saveFile = File(filesDir, "Stock.txt")
//
////                val saveFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Stock.txt")
//
//            val saveFile = "/sdcard/Download/Export/_${date}_Stock.txt"
//
//
//            val fw = FileWriter(saveFile)
//
//
//            val bw = BufferedWriter(fw)
//            rowcount = cursor.getCount()
//            colcount = cursor.getColumnCount()
//
//
//            if (rowcount > 0) {
//
//                for (i in 0 until rowcount) {
//                    cursor!!.moveToPosition(i)
//
//                    for (j in 0 until colcount) {
//                        if (j == 0) {
//
//                            bw.write(java.lang.String.format("%-18s", cursor!!.getString(j)))
//                            println(java.lang.String.format("%-18s", cursor!!.getString(j)))
//
//                        }
//                        if (j == 1) {
//
//                            bw.write(java.lang.String.format("%-18s", cursor!!.getString(j)))
//
//                        }
//                        if (j == 2) {
//
//                            bw.write(java.lang.String.format("%-6s", cursor!!.getString(j)))
//
//                        }
//                        if (j == 3) {
//
//                            bw.write(java.lang.String.format("%-10s", cursor!!.getString(j)))
//
//                        }
//                        if (j == 4) {
//
//                            bw.write(java.lang.String.format("%-8s", cursor!!.getString(j)))
//
//                        }
//                        if (j == 5) {
//
//                            bw.write(java.lang.String.format("%-8s", cursor!!.getString(j)))
//
//                        }
//
//
//                    }
//                    bw.newLine()
//                }
//                bw.flush()
//
//            }
//
//            Toast.makeText(this, "EXPORT SUCCESSFUL", Toast.LENGTH_LONG).show()
//            dialog.dismiss()
//
//        } catch (ex: Exception) {
//            ex.printStackTrace()
//
//        }
//
//    }

    override fun onBackPressed() {
        finish()
        super.onBackPressed()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
//        if (mToggle.onOptionsItemSelected(item)) {
//
//            return true
//        }


        if (id == R.id.action_favorite) {
            val intent = Intent(this, About::class.java)
            startActivity(intent)
//            Toast.makeText(this, "Action clicked", Toast.LENGTH_LONG).show()
            return true
        }

        if (id == R.id.action_hint) {
            val intent = Intent(this, Hint::class.java)
            startActivity(intent)
//            Toast.makeText(this, "Action clicked", Toast.LENGTH_LONG).show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

//    override fun onPostCreate(savedInstanceState: Bundle?) {
//        super.onPostCreate(savedInstanceState)
//        mToggle.syncState()
//    }
//
//    override fun onConfigurationChanged(newConfig: Configuration) {
//        super.onConfigurationChanged(newConfig)
//        mToggle.onConfigurationChanged(newConfig)
//    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }


    private fun asyncPG() {
        lifecycleScope.launch(Dispatchers.Main) {
            var status = ""
            val view = layoutInflater.inflate(R.layout.progress_dialog, null)
            val dialog = AlertDialog.Builder(this@MainActivity).setView(view).create()
            val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
            val textViewPg = view.findViewById<TextView>(R.id.textview_pg)
            val textViewStatus = view.findViewById<TextView>(R.id.textview_status)
            val buttonOk = view.findViewById<Button>(R.id.button_ok)


            // Set initial UI states
            textViewStatus.text = "Importing ..."
            progressBar.visibility = View.VISIBLE
            buttonOk.visibility = View.GONE
            dialog.setCancelable(false)
            dialog.show()

            buttonOk.setOnClickListener {
                dialog.dismiss()
                restartActivity()
            }

            val dbHelper = DatabaseHelper(this@MainActivity)

            withContext(Dispatchers.IO) {
                if (extension == "csv") {
                    try {
                        contentResolver.openInputStream(uri!!).use { inputStream ->
                            CSVReader(InputStreamReader(inputStream)).use { reader ->
                                var line: Array<String>?
                                var totalLines = 0

                                // Skipping the first line if it's a header
                                reader.readNext()

                                while (reader.readNext().also { line = it } != null) {
                                    totalLines++
                                    val username = line!![0]
                                    val password = line!![1]

                                    // Create UserCredentials instance and insert into database
                                    val userCredentials = UserCredentials(username, password)
                                    //  dbHelper.addUser(userCredentials)

                                    updateProgress(totalLines, progressBar, textViewPg)
                                }
                            }
                        }
                        status = "complete"
                    } catch (e: Exception) {
                        status = "error"
                        e.printStackTrace()
                    }
                } else {
                    status = "invalid_extension"
                }
            }

            handleImportResult(status, textViewStatus, buttonOk, dialog)
        }
    }

    private fun updateProgress(totalLines: Int, progressBar: ProgressBar, textViewPg: TextView) {
        lifecycleScope.launch(Dispatchers.Main) {
            progressBar.progress = (totalLines * 100) / totalLines
            textViewPg.text = "${(totalLines * 100) / totalLines}%"
        }
    }

    private fun handleImportResult(
        status: String,
        textViewStatus: TextView,
        buttonOk: Button,
        dialog: AlertDialog
    ) {
        when (status) {
            "complete" -> {
                textViewStatus.text = "Import Complete"
                textViewStatus.setTextColor(resources.getColor(R.color.md_green_600))
            }

            "error" -> {
                textViewStatus.text = "Import Error!"
                textViewStatus.setTextColor(resources.getColor(R.color.md_red_700))
            }

            "invalid_extension" -> {
                textViewStatus.text = "Invalid File Extension"
                textViewStatus.setTextColor(resources.getColor(R.color.md_red_700))
            }

            else -> {
                textViewStatus.text = "Unexpected Error"
                textViewStatus.setTextColor(resources.getColor(R.color.md_red_700))
            }
        }
        buttonOk.visibility = View.VISIBLE
        if (status != "complete") {
            dialog.dismiss()
            Toast.makeText(this@MainActivity, textViewStatus.text, Toast.LENGTH_SHORT).show()
        }
    }

    private fun restartActivity() {
        val intent = Intent(this@MainActivity, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
        uri = null
    }


    fun importOpenCSV() {
    }

    private fun getDateTime() {
        val c = Calendar.getInstance()
        val day = c[Calendar.DAY_OF_MONTH]
        val month = c[Calendar.MONTH] + 1
        val year = c[Calendar.YEAR]
        val sdf = SimpleDateFormat("hhmmss")
        val dateformat = SimpleDateFormat("YYYYMMdd")
        val d = dateformat.format((Date()))
        val t = sdf.format(Date())
//        date = "$d$t"
//        println(date)
    }


    fun deleteApk(filePath: String) {
        val file = File(filePath)
        if (file.exists()) {
            file.delete()
        }
    }


    fun exportScannedDataToFile(context: Context) {
        // Check for permission
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is not granted. Request the permission.
            return
        }

        // Get current date for the file name
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val date = dateFormat.format(Date())

        // Define the file path
        val filePath = "/sdcard/Download/Export/${date}_scanned_data.txt"

        try {
            val file = File(filePath)
            file.parentFile?.mkdirs() // Ensure the directory exists

            // Write data to file
            FileOutputStream(file).use { fos ->
                OutputStreamWriter(fos).use { writer ->
                    ScannedBarcodeRepository.getBarcodes().forEach { barcode ->
                        writer.write("$barcode\n")
                        Toast.makeText(this, "Finish Export Data", Toast.LENGTH_SHORT).show()

                    }
                }
            }

            // Optionally, you can clear the repository after exporting
            // ScannedBarcodeRepository.scannedBarcodes.clear()
        } catch (e: Exception) {
            e.printStackTrace()
            // Handle exceptions
        }
    }


    private fun checkBluetoothPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        }


    }
    private fun showImportDialog() {
        val builder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.import__dialog, null)

        lblFilePath = view.findViewById(R.id.lblFilePath)

        val btnSelectFile = view.findViewById<Button>(R.id.btnSelectFile)
        btnSelectFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            startActivityForResult(intent, REQUEST_CODE_SELECT_FILE)
        }

        val btnImport = view.findViewById<Button>(R.id.btnImport)

        builder.setView(view)
        val dialog = builder.create()
        dialog.show()
        importDialog = dialog

        btnImport.setOnClickListener {
            importCsvData(dialog)
        }
    }

    private fun getFilePath(uri: Uri): String {
        var filePath = "unknown"
        uri.let { returnUri ->
            contentResolver.query(returnUri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                filePath = cursor.getString(nameIndex)
            }
        }
        return filePath
    }

    private fun importCsvData(dialog: AlertDialog) {
        selectedFileUri?.let { uri ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    contentResolver.openInputStream(uri).use { inputStream ->
                        BufferedReader(InputStreamReader(inputStream)).use { reader ->
                            var line: String?
                            reader.readLine() // Skip header if necessary
                            while (reader.readLine().also { line = it } != null) {
                                if (line!!.isNotEmpty() && line!!.contains(",")) {
                                    val tokens = line!!.split(",")
                                    if (tokens.size >= 2) {
                                        val assetId = tokens[0].trim()
                                        val description = tokens[1].trim()
                                        insertData(assetId, description)
                                    }
                                }
                            }
                        }
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Import Complete", Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Import Error: ${e.message}", Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                    }
                }
            }
        }
    }

    private fun insertData(assetId: String, description: String) {
        val sql = "INSERT INTO ${DatabaseHelper.TABLE_NAME} (${DatabaseHelper.COLUMN_ASSET_ID}, ${DatabaseHelper.COLUMN_DESCRIPTION}) VALUES (?, ?)"
        db.execSQL(sql, arrayOf(assetId, description))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_SELECT_FILE && resultCode == RESULT_OK) {
            selectedFileUri = data?.data
            lblFilePath.text = selectedFileUri?.let { getFilePath(it) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        importDialog?.dismiss()
    }
}


