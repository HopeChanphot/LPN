package com.example.LPN

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.example.LPN.Database.*
import com.example.LPN.Modle.ScannedBarcodeRepository
import com.example.tscdll.TSCActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import android.app.DatePickerDialog
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


var record_location: String?=""



var record_date: String?=""
var record_code: String?=null
var master_record: Int?=0
var tran_qty: Int?=0
var record_id: String?=null
var up_tran_qty: Int?=0
var quantity_in:Int = 0
var currentTime = ""

var record_user: String?=""

var item_code1: String?=""



class Counting : AppCompatActivity() {

    private val tscDll = TSCActivity() // BT
    private lateinit var etText1: EditText


    private lateinit var db: SQLiteDatabase

    private lateinit var dbHelper: DatabaseHelper

    val quan: Int=1
    internal lateinit var gg:MainActivity
    internal lateinit var cor:CoordinatorLayout
    internal lateinit var on:ImageView

    companion object {

        private const val PDFName = "test_2inch.pdf"
        private val file = File(Environment.getExternalStorageDirectory().path + "/Download/$PDFName")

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

    @SuppressLint("MissingInflatedId", "SuspiciousIndentation")
    @android.annotation.TargetApi(android.os.Build.VERSION_CODES.CUPCAKE)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this) // Initialization of dbHelper


        gg = MainActivity()
        setContentView(R.layout.activity_counting)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
       // db=DatabaseHelper(this)//Initiate the database
        cor = findViewById(R.id.gg)
        on = findViewById(R.id.On)
        cor.visibility = View.GONE


        val dateTextView = findViewById<EditText>(R.id.datetoday)
        dateTextView.setOnClickListener { showDatePickerDialog(dateTextView) }



        val currentDate = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        val formattedDate = currentDate.format(formatter)
        //// dateTextView.text = formattedDate



        var a = 1

        val editTextBarcode=findViewById<EditText>(R.id.edt_id)
        val editTexttype=findViewById<EditText>(R.id.edt_type)
/////yard
        val editTexttypey=findViewById<EditText>(R.id.edt_y)




        val buttonEdittype = findViewById<Button>(R.id.button_type)


        val buttonScan = findViewById<Button>(R.id.button_scan)
        val searchButton = findViewById<Button>(R.id.buttonsh)



        val textpart = findViewById<TextView>(R.id.partno)
        val textwork = findViewById<TextView>(R.id.workoder)
        val textno = findViewById<TextView>(R.id.pcs)


/// slqcolor
        val sqlc = findViewById<TextView>(R.id.sqlcolor)
        val buttonc = findViewById<Button>(R.id.connectsql)




        editTextBarcode.requestFocus()
        editTextBarcode.nextFocusDownId = editTextBarcode.id


        val usernameEditText = findViewById<EditText>(R.id.edt_add)
        val passwordEditText = findViewById<EditText>(R.id.edt_pass)
        val buttonlog = findViewById<Button>(R.id.log)


        val lay1 = findViewById<LinearLayout>(R.id.lay1)
        val lay2 = findViewById<LinearLayout>(R.id.linearlayoutinfo)
        val lay3 = findViewById<LinearLayout>(R.id.linearlayoutup)

        etText1 = findViewById(R.id.edt_ip)
        val buttonp = findViewById<Button>(R.id.button_print)

        val sharedPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val savedIPAddress = sharedPref.getString("IPAddress", "") // Default value is an empty string
        etText1.setText(savedIPAddress)


        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(editTextBarcode.getWindowToken(), 0)

        val searchResultText = findViewById<TextView>(R.id.edt_2)
        val searchTextA = findViewById<TextView>(R.id.edt_1)


//        // Initialize Room database
//        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "my-database").build()

        searchButton.setOnClickListener {
            val assetId = editTextBarcode.text.toString()
            if (assetId.isEmpty()) {
                Toast.makeText(this, "Please enter an Asset ID", Toast.LENGTH_LONG).show()
            } else {
                CoroutineScope(Dispatchers.IO).launch {
                    val master = dbHelper.findByAssetId(assetId)
                    withContext(Dispatchers.Main) {
                        if (master != null) {
                            searchTextA.text = "${master.assetId}"

                            searchResultText.text = "${master.description}"
                        } else {
                            searchResultText.text = "No item found for Asset ID: $assetId"
                        }
                    }
                }
            }
        }

//
//        CoroutineScope(Dispatchers.IO).launch {
//            importCsvToDatabase(this@Counting)
//        }


///old code
//        buttonp.setOnClickListener {
//            // Retrieve the barcode text
//
//            val barcodeTextp = editTextBarcode.text.toString()
//
//            // Check if the barcode text is empty
//            if (barcodeTextp.isEmpty()) {
//                // Show a message to the user indicating that barcode must be filled
//                Toast.makeText(
//                    this,
//                    "Please fill in the barcode field before printing.",
//                    Toast.LENGTH_LONG
//                ).show()
//            } else {
//
//                val hyphenCount = barcodeTextp.count { it == '-' }
//
//                if (hyphenCount == 2) {
//
////// 2 mm 2 mm
//
//                    try {
//                        val partNo =
//                            textpart.text.toString() // Retrieve the part number from textpart TextView
//                        val orderNo =
//                            textwork.text.toString() // Retrieve the part number from textpart TextView
//                        val No =
//                            textno.text.toString() // Retrieve the part number from textpart TextView
//                        val yard =
//                            editTexttypey.text.toString() // Retrieve the part number from textpart TextView
//
//                        val conbt =
//                            editTextBarcode.text.toString() + "," + editTexttypey.text.toString() + "," + dateTextView.text.toString()
//                        val con = dateTextView.text.toString()
//
//                        val bt = editTextBarcode.text.toString()
//
//
//                        tscDll.openport(etText1.text.toString()) // BT
//
//                        tscDll.sendcommand("SIZE 75 mm, 50 mm\r\n")
//                        tscDll.sendcommand("SPEED 4\r\n")
//                        tscDll.sendcommand("DENSITY 15\r\n")
//                        tscDll.sendcommand("CODEPAGE UTF-8\r\n")
//                        tscDll.sendcommand("SET TEAR ON\r\n")
//                        tscDll.clearbuffer()
//
//                        tscDll.sendcommand("BAR 20,90,5,230\r\n") // Horizontal line before "Part No"
//
//
//                        tscDll.sendcommand("BAR 20,90,530,5\r\n") // --- head of part
//
//
//// Part No Label and Barcode
//                        tscDll.sendcommand("TEXT 30,100,\"ROMAN.TTF\",0,7,7,\"Date: $con\"\r\n")
//
//                        tscDll.sendcommand("TEXT 30,130,\"ROMAN.TTF\",0,7,7,\"Barcode: $bt\"\r\n")
//
//                        ///yard
//
//                        tscDll.sendcommand("TEXT 30,160,\"ROMAN.TTF\",0,7,7,\"ํYard: $yard\"\r\n")
//
//
//                        //  tscDll.barcode(253, 100, "128", 100, 1, 0, 2, 1.5.toInt(), partNo)
/////test//// work  qr
//                        ///    tscDll.sendcommand("QRCODE 253,100,H,4,A,0,M2,S7,\"$partNo\"\r\n")
//
//                        ////New qr witth combine date and barcode
//                        tscDll.sendcommand("QRCODE 350,140,H,4,A,0,M2,S7,\"$conbt\"\r\n")
//
//
//                        tscDll.sendcommand("TEXT 300,280,\"ROMAN.TTF\",0,7,7,\" $conbt\"\r\n")
//
//
//
//                        // tscDll.sendcommand("BAR 300,5,5,380\r\n") // | line between word and barcode
//
//                        //     tscDll.sendcommand("BAR 240,90,3,295\r\n") // | line between word and barcode
//
//
//// Order Label and Barcode
//                        //  tscDll.sendcommand("TEXT 30,250,\"ROMAN.TTF\",0,7,7,\"Order: $orderNo\"\r\n")
//                        //    tscDll.barcode(253, 250, "128", 100, 1, 0, 2, 1.5.toInt(), orderNo)
///// test///work qr
//                        //    tscDll.sendcommand("QRCODE 253,250,H,4,A,0,M2,S7,\"$orderNo\"\r\n")
//
//
//                        /////////no/////////////////
//                        //  tscDll.sendcommand("TEXT 30,300,\"ROMAN.TTF\",0,7,7,\"No: $No\"\r\n")
//
//
//                        // tscDll.sendcommand("BAR 20,230,582,5\r\n") //line head of order
//
//                        tscDll.sendcommand("BAR 20,320,535,5\r\n") // line bottom of order
//
//                        tscDll.sendcommand("BAR 550 ,90,5,230\r\n") // Horizontal line after "Part No"
//
//
/////for $1
//
////                tscDll.openport(etText1.text.toString()) // BT
////
////                tscDll.sendcommand("SIZE 75 mm, 50 mm\r\n")
////                tscDll.sendcommand("SPEED 4\r\n")
////                tscDll.sendcommand("DENSITY 15\r\n")
////                tscDll.sendcommand("CODEPAGE UTF-8\r\n")
////                tscDll.sendcommand("SET TEAR ON\r\n")
////                tscDll.clearbuffer()
////
////                tscDll.sendcommand("BAR 20,90,3,295\r\n") // Horizontal line before "Part No"
////
////
////                tscDll.sendcommand("BAR 20,90,582,5\r\n") // --- head of part
////
////
////// Part No Label and Barcode
////                tscDll.sendcommand("TEXT 30,100,\"ROMAN.TTF\",0,9,9,\"Part No: $partNo\"\r\n")
////                tscDll.barcode(261, 100, "128", 100, 1, 0, 2, 1.5.toInt(), partNo)
////
////
////                // tscDll.sendcommand("BAR 300,5,5,380\r\n") // | line between word and barcode
////
////                tscDll.sendcommand("BAR 255,90,3,295\r\n") // | line between word and barcode
////
////
////// Order Label and Barcode
////                tscDll.sendcommand("TEXT 30,250,\"ROMAN.TTF\",0,9,9,\"Order: $orderNo\"\r\n")
////                tscDll.barcode(261, 250, "128", 100, 1, 0, 2, 1.5.toInt(), orderNo)
////
////                tscDll.sendcommand("BAR 20,230,582,5\r\n") //line head of order
////
////                tscDll.sendcommand("BAR 20,380,582,5\r\n") // line bottom of order
////
////                tscDll.sendcommand("BAR 599 ,90,3,295\r\n") // Horizontal line after "Part No"
//
//
//// Print the label
//                        tscDll.printlabel(1, 1)
//
//// Close the port
//                        tscDll.closeport(5000)
//
//
//                        ScannedBarcodeRepository.addBarcode(editTextBarcode.text.toString() + "," + editTexttypey.text.toString() + "," + dateTextView.text.toString())
//
//
//
//                    } catch (ex: Exception) {
//                        // Handle exception
//                        Toast.makeText(this, "Printing failed: ${ex.message}", Toast.LENGTH_SHORT)
//                            .show()
//                    }
//                } else {
//                    // Show a message to the user indicating the requirement of exactly two hyphens
//                    Toast.makeText(
//                        this,
//                        "The barcode must contain exactly two hyphens.",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//
//            }
//        }




        dateTextView.setOnLongClickListener {
            dateTextView.isFocusableInTouchMode = true
            dateTextView.requestFocus()
            true  // Indicate that the callback consumed the long press
        }

        //// new code for LPN

        buttonp.setOnClickListener {
            // Retrieve the barcode text

            val barcodeTextp = editTextBarcode.text.toString()

            // Check if the barcode text is empty
            if (barcodeTextp.isEmpty()) {
                // Show a message to the user indicating that barcode must be filled
                Toast.makeText(
                    this,
                    "Please fill in the barcode field before printing.",
                    Toast.LENGTH_LONG
                ).show()
            } else {


                        val partNo =
                            textpart.text.toString() // Retrieve the part number from textpart TextView
                        val orderNo =
                            textwork.text.toString() // Retrieve the part number from textpart TextView
                        val No =
                            textno.text.toString() // Retrieve the part number from textpart TextView
                        val yard =
                            editTexttypey.text.toString() // Retrieve the part number from textpart TextView

                        val conbt =
                            editTextBarcode.text.toString() + "," + editTexttypey.text.toString() + "," + dateTextView.text.toString()
                        val con = dateTextView.text.toString()

                        val bt = editTextBarcode.text.toString()

                val at = searchTextA.text.toString()
                val dt = searchResultText.text.toString()



                tscDll.openport(etText1.text.toString()) // BT

                        tscDll.sendcommand("SIZE 60 mm, 30 mm\r\n")
                        tscDll.sendcommand("SPEED 4\r\n")
                        tscDll.sendcommand("DENSITY 15\r\n")
                        tscDll.sendcommand("CODEPAGE UTF-8\r\n")
                        tscDll.sendcommand("SET TEAR ON\r\n")
                        tscDll.clearbuffer()

//                        tscDll.sendcommand("BAR 20,90,5,220\r\n") // Horizontal line before "Part No" [[[[[[[
//
//
//                        tscDll.sendcommand("BAR 20,90,460,5\r\n") // --- head of part ------
//

                // Horizontal line before "Part No"
                tscDll.sendcommand("BAR 20,90,5,220\r\n")

// Head of part
                tscDll.sendcommand("BAR 20,90,460,5\r\n")

// Adding a vertical line on the left
                tscDll.sendcommand("BAR 475,90,5,220\r\n")

// Adding a horizontal line at the bottom
                tscDll.sendcommand("BAR 20,234,460,5\r\n")







                tscDll.sendcommand("TEXT 90,100,\"ROMAN.TTF\",0,8,8,\"L.PN.Development PCL.\"\r\n")


                tscDll.sendcommand("TEXT 90,125,\"ROMAN.TTF\",0,8,8,\"Buy Date $con\"\r\n")



// Part No Label and Barcode
                      //  tscDll.sendcommand("TEXT 30,100,\"ROMAN.TTF\",0,7,7,\"Date: $con\"\r\n")

                        tscDll.sendcommand("TEXT 30,185,\"ROMAN.TTF\",0,7,7,\"Product Code\"\r\n")

                tscDll.sendcommand("TEXT 30,215,\"ROMAN.TTF\",0,6,6,\"$dt\"\r\n")


                ///yard

//                        tscDll.sendcommand("TEXT 80,160,\"ROMAN.TTF\",0,7,7,\"ํYard: $yard\"\r\n")


                        //  tscDll.barcode(253, 100, "128", 100, 1, 0, 2, 1.5.toInt(), partNo)
///test//// work  qr
                        ///    tscDll.sendcommand("QRCODE 253,100,H,4,A,0,M2,S7,\"$partNo\"\r\n")

                        ////New qr witth combine date and barcode
                        tscDll.barcode(160, 155, "128", 30, 1, 0, 2, 0, "$at")



//                        tscDll.sendcommand("TEXT 300,280,\"ROMAN.TTF\",0,7,7,\" $conbt\"\r\n")



                        // tscDll.sendcommand("BAR 300,5,5,380\r\n") // | line between word and barcode

                        //     tscDll.sendcommand("BAR 240,90,3,295\r\n") // | line between word and barcode


// Order Label and Barcode
                        //  tscDll.sendcommand("TEXT 30,250,\"ROMAN.TTF\",0,7,7,\"Order: $orderNo\"\r\n")
                        //    tscDll.barcode(253, 250, "128", 100, 1, 0, 2, 1.5.toInt(), orderNo)
/// test///work qr
                        //    tscDll.sendcommand("QRCODE 253,250,H,4,A,0,M2,S7,\"$orderNo\"\r\n")


                        /////////no/////////////////
                        //  tscDll.sendcommand("TEXT 30,300,\"ROMAN.TTF\",0,7,7,\"No: $No\"\r\n")


                        // tscDll.sendcommand("BAR 20,230,582,5\r\n") //line head of order

            //    tscDll.sendcommand("BAR 200,90,5,220\r\n") // Horizontal line bottom


               // tscDll.sendcommand("BAR 200, 300,400,5\r\n") // --- back



            //    tscDll.sendcommand("BAR 300,20,5,460\r\n") // --- b of part ------

///for $1

//                tscDll.openport(etText1.text.toString()) // BT
//
//                tscDll.sendcommand("SIZE 75 mm, 50 mm\r\n")
//                tscDll.sendcommand("SPEED 4\r\n")
//                tscDll.sendcommand("DENSITY 15\r\n")
//                tscDll.sendcommand("CODEPAGE UTF-8\r\n")
//                tscDll.sendcommand("SET TEAR ON\r\n")
//                tscDll.clearbuffer()
//
//                tscDll.sendcommand("BAR 20,90,3,295\r\n") // Horizontal line before "Part No"
//
//
//                tscDll.sendcommand("BAR 20,90,582,5\r\n") // --- head of part
//
//
//// Part No Label and Barcode
//                tscDll.sendcommand("TEXT 30,100,\"ROMAN.TTF\",0,9,9,\"Part No: $partNo\"\r\n")
//                tscDll.barcode(261, 100, "128", 100, 1, 0, 2, 1.5.toInt(), partNo)
//
//
//                // tscDll.sendcommand("BAR 300,5,5,380\r\n") // | line between word and barcode
//
//                tscDll.sendcommand("BAR 255,90,3,295\r\n") // | line between word and barcode
//
//
//// Order Label and Barcode
//                tscDll.sendcommand("TEXT 30,250,\"ROMAN.TTF\",0,9,9,\"Order: $orderNo\"\r\n")
//                tscDll.barcode(261, 250, "128", 100, 1, 0, 2, 1.5.toInt(), orderNo)
//
//                tscDll.sendcommand("BAR 20,230,582,5\r\n") //line head of order
//
//                tscDll.sendcommand("BAR 20,380,582,5\r\n") // line bottom of order
//
//                tscDll.sendcommand("BAR 599 ,90,3,295\r\n") // Horizontal line after "Part No"


// Print the label
                        tscDll.printlabel(1, 1)

// Close the port
                        tscDll.closeport(5000)


                        ScannedBarcodeRepository.addBarcode(editTextBarcode.text.toString() + "," + editTexttypey.text.toString() + "," + dateTextView.text.toString())


            }
        }




        buttonEdittype.setOnClickListener{

            lay1.visibility = View.GONE
            lay2.visibility = View.GONE
            lay3.visibility = View.VISIBLE

            usernameEditText.requestFocus()


//            val username = usernameEditText.text.toString()
//            val password = passwordEditText.text.toString()
//
//
//            if (checkCredentials(username, password)) {
//                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
//
//
//            } else {
//
//                Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show()
//            }
//
//
//            editTexttype.visibility = View.VISIBLE
//            editTextBarcode.visibility = View.GONE
//
//            buttonEdittype.visibility = View.GONE
//            buttonScan.visibility = View.VISIBLE
//
//
//            editTexttype.requestFocus()

        }

//        buttonlog.setOnClickListener{
//
//
//
//            val username = usernameEditText.text.toString()
//            val password = passwordEditText.text.toString()
//
//
//            if (validateCredentials(username, password)) {
//
//                if (dbHelper.checkUser(username, password)) {
//                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
//                    lay1.visibility = View.VISIBLE
//                    lay2.visibility = View.VISIBLE
//                    lay3.visibility = View.GONE
//                    editTexttype.visibility = View.VISIBLE
//                    buttonScan.visibility = View.VISIBLE
//                    editTextBarcode.visibility = View.GONE
//                    buttonEdittype.visibility = View.GONE
//
//
//                    usernameEditText.setText("")
//
//                    passwordEditText.setText("")
//
//                } else {
////                    buttonEdittype.visibility = View.GONE
////                    buttonScan.visibility = View.VISIBLE
//                    Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show()
//                }
//
//            } else {
//                // Validation failed
//                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
//            }
//
//
//            editTexttype.requestFocus()
//
//        }






        buttonScan.setOnClickListener{

            editTexttype.visibility = View.GONE
            editTextBarcode.visibility = View.VISIBLE
            buttonScan.visibility = View.GONE
            buttonEdittype.visibility = View.VISIBLE


            editTextBarcode.requestFocus()

        }

//
////use for barcode ///// for type
//        editTexttype.setOnEditorActionListener(TextView.OnEditorActionListener { _, actionId, _ ->
//        editTexttype.setOnEditorActionListener (TextView.OnEditorActionListener { _, actionId, event ->
//
//
//        val scannedText = editTexttype.text.toString()
//            editTexttype.requestFocus()
//         ///   editTextBarcode.selectAll()
//
////            if (actionId == EditorInfo.IME_ACTION_DONE) {
//
//            if ((event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) ||
//                actionId == EditorInfo.IME_ACTION_DONE) {
//
//
//
//                if (editTexttype.text.toString() == "") {
//                    Toast.makeText(this, "Add The Barcode Please!!", Toast.LENGTH_SHORT).show()
//                    println("1")
//                    editTexttype.requestFocus()
//                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//                    imm.hideSoftInputFromWindow(editTexttype.getWindowToken(), 0)
//                    ///
////                    editTextBarcode.requestFocus()
////                    editTextBarcode.selectAll()
//                } else {
//
//    //                 Splitting the scanned text by '$' symbol
//                    val parts = scannedText.split("$")
//
//                    val partsn = scannedText.split("/")
//
//
//
//                    // Assigning the split parts to variables
//                    val partNo = parts.getOrNull(0) ?: ""  // Part number
//                    val pcs = parts.getOrNull(1) ?: ""     // Pieces
//                     val order = parts.getOrNull(2) ?: ""   // Order
//                    val numo = parts.getOrNull(3) ?: ""   // Order
//
//                 //   val order = parts.getOrNull(2)?.split("/")?.first() ?: "" // Order
//
//
//                      val numo1 = parts.getOrNull(3)?.split("/")?.first() ?: ""
//
//
//                    // Setting the extracted text to the TextViews
//                    textpart.text = partNo
//                     textwork.text = order + "$" + numo1
////                    textwork.text = order
//                    textno.text = pcs
//
//
//                    ScannedBarcodeRepository.addBarcode(editTexttype.text.toString())
//
//
//                    editTexttype.text.clear()
//
//                }
//
//            }
//            false
//
//        })
////try problem with action done
//        editTexttype.setOnEditorActionListener { _, actionId, event ->
//            val scannedText = editTexttype.text.toString()
//            editTexttype.requestFocus()
//
//            if (event != null && event.action == KeyEvent.ACTION_UP) {
//                // Perform actions specifically for KeyEvent.ACTION_UP
//                editTexttype.visibility = View.GONE
//                buttonScan.visibility = View.GONE
//                editTextBarcode.visibility = View.VISIBLE
//                buttonEdittype.visibility = View.VISIBLE
//                editTextBarcode.requestFocus()
//
//                true // Indicate that the event was handled
//            } else if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER)) {
//                // Perform actions for IME_ACTION_DONE or KeyEvent.KEYCODE_ENTER
//                if (scannedText.isEmpty()) {
//                    Toast.makeText(this, "Add The Barcode Please!!", Toast.LENGTH_SHORT).show()
//                    println("1")
//                    editTexttype.requestFocus()
//                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//                    imm.hideSoftInputFromWindow(editTexttype.windowToken, 0)
//                } else {
//                    // Handle the scanned text (not shown here for brevity)
//                    // Splitting the scanned text by '$' symbol
//                    val parts = scannedText.split("$")
//
//                    val partsn = scannedText.split("/")
//
//
//
//                    // Assigning the split parts to variables
//                    val partNo = parts.getOrNull(0) ?: ""  // Part number
//                    val pcs = parts.getOrNull(1) ?: ""     // Pieces
//                    val order = parts.getOrNull(2) ?: ""   // Order
//                    val numo = parts.getOrNull(3) ?: ""   // Order
//
//                    //   val order = parts.getOrNull(2)?.split("/")?.first() ?: "" // Order
//
//
//                    val numo1 = parts.getOrNull(3)?.split("/")?.first() ?: ""
//
//
//                    // Setting the extracted text to the TextViews
//                    textpart.text = partNo
//                    textwork.text = order + "$" + numo1
////                    textwork.text = order
//                    textno.text = pcs
//                    ScannedBarcodeRepository.addBarcode(scannedText)
//                    editTexttype.text.clear()
//                }
//                true // Indicate that the event was handled
//            } else {
//                false // Indicate that the event was not handled
//            }
//        }







//        editTextBarcode.setOnTouchListener { v, event ->
//            val inType = editTextBarcode.inputType // Backup the input type
//            editTextBarcode.inputType = InputType.TYPE_NULL // Disable soft input
//            editTextBarcode.onTouchEvent(event) // Call native handler
//            editTextBarcode.inputType = inType // Restore input type
//            true // Consume touch event
//
//        }


//        editTexttype.setOnTouchListener { v, event ->
//            if (event.action == MotionEvent.ACTION_DOWN) {
//                // Switch to the profile with scanning disabled
//                switchDataWedgeProfile("ProfileNameWithScanDisabled")
//                // Show the keyboard, if necessary
//                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//                imm.showSoftInput(editTexttype, InputMethodManager.SHOW_IMPLICIT)
//            }
//            false
//        }






        /*Add data to database by onKeyListener*/// for scan barcode and shoot
//        editTextBarcode.setOnKeyListener(View.OnKeyListener { _, keyCode, event ->
/////
//            editTextBarcode.requestFocus()
//        ///    editTextBarcode.selectAll()
////            if (event.keyCode == KeyEvent.KEYCODE_SPACE && event.action == KeyEvent.ACTION_UP) {
//
//            if (event.keyCode == KeyEvent.KEYCODE_SPACE && event.action == KeyEvent.ACTION_UP || event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {

        editTextBarcode.setOnKeyListener { _, _, event ->
            editTextBarcode.requestFocus()
            // Check for any key release action
            if (event.action == KeyEvent.ACTION_UP) {


                val scannedText = editTextBarcode.text.toString()


                if (editTextBarcode.text.toString() == "") {

                  //  Toast.makeText(this, "Please scan the barcode or enter the text", Toast.LENGTH_SHORT).show()

                    //test
                    editTextBarcode.requestFocus()
                    editTextBarcode.selectAll()
                ///    editTextBarcode.requestFocus()
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(editTextBarcode.getWindowToken(), 0)
                } else {
/////delay yard text
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        editTexttypey.requestFocus()
//                    }, 1200)  // 2000 milliseconds equals 2 seconds


//                    // Splitting the scanned text by '$' symbol
//                    val parts = scannedText.split("$")
//
//                    val partsn = scannedText.split("/")
//
//
//
//                    // Assigning the split parts to variables
//                    val partNo = parts.getOrNull(0) ?: ""  // Part number
//                    val pcs = parts.getOrNull(1) ?: ""     // Pieces
//                    val order = parts.getOrNull(2) ?: ""   // Order
//                    val numo = parts.getOrNull(3) ?: ""   // Order
//
//
//                    //for no $
//
//                   // val order = parts.getOrNull(2)?.split("/")?.first() ?: "" // Order
//
//
//                      val numo1 = parts.getOrNull(3)?.split("/")?.first() ?: ""
//
//
//                    // Setting the extracted text to the TextViews
//                    textpart.text = partNo
//                    textwork.text = order + "$" + numo1
//                    //textwork.text = order
//                    textno.text = pcs

//// for focus yard
                    ///editTexttypey.requestFocus()

                    ScannedBarcodeRepository.addBarcode(editTextBarcode.text.toString())


                  ///  editTextBarcode.text.clear()




                }
                return@setOnKeyListener true

            }
            false

        }


/// test type gone
//        editTexttype.setOnKeyListener { _, _, event ->
//            editTexttype.requestFocus()
//            // Check for any key release action
//            if (event.action == KeyEvent.ACTION_UP) {
//
//
//                    editTexttype.visibility = View.GONE
//                    buttonScan.visibility = View.VISIBLE
//                    editTextBarcode.visibility = View.VISIBLE
//                    buttonEdittype.visibility = View.GONE
//
//
//            }
//            false
//
//        }


        buttonc.setOnClickListener{

            val sqlconnect = sqlc.text.toString()

        }







    }

    private fun getTime(){
        val sdf = SimpleDateFormat("hh:mm:ss")
        currentTime = sdf.format(Date())
    }

    private fun alarm(){
        Handler(Looper.getMainLooper()).post {
            val afd: AssetFileDescriptor = this.assets.openFd("buzz.wav")
            val player = MediaPlayer()
            player.setDataSource(
                afd.fileDescriptor,
                afd.startOffset,
                afd.length
            )
            player.prepare()
            player.start()
            val handler = Handler()
            handler.postDelayed({ player.stop() }, 1 * 1000.toLong())
            afd.close()
        }
    }

    /*override title bar back key*/
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }


    private fun validateCredentials(username: String, password: String): Boolean {
        return username.isNotEmpty() && password.isNotEmpty()
    }

    ///Save IP
    private fun saveIPAddress() {
        val sharedPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("IPAddress", etText1.text.toString())
            apply()
        }
    }

    override fun onPause() {
        super.onPause()
        saveIPAddress() // Save the IP address when activity pauses
    }


    fun switchDataWedgeProfile(profileName: String) {
        val dwIntent = Intent().apply {
            action = "com.symbol.datawedge.api.ACTION"
            putExtra("com.symbol.datawedge.api.SWITCH_TO_PROFILE", profileName)
        }
        sendBroadcast(dwIntent)
    }


//    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
//        val editTextBarcode=findViewById<EditText>(R.id.edt_id)
//
//        // Assuming editTextBarcode is the EditText you want to protect from physical keyboard input
//        if (editTextBarcode.isFocused) {
//            if (event.device?.keyboardType != InputDevice.KEYBOARD_TYPE_NONE) {
//                // Consume the event for physical keyboard input when editTextBarcode is focused
//                return true
//            }
//        }
//        // Let the system handle all other key events
//        return super.dispatchKeyEvent(event)
//    }

//    fun login(username:String, userpassword:String):Boolean {
//
//
//
//        val sqlc = findViewById<TextView>(R.id.sqlcolor)
//        val buttonc = findViewById<Button>(R.id.connectsql)
//        val sqlconnect = sqlc.text.toString()
//
//
//        val classs = "net.sourceforge.jtds.jdbc.Driver"
//        var conn: Connection? = null
//        var result: ResultSet? = null
//        var name = ""
//        val policy =
//            StrictMode.ThreadPolicy.Builder().permitAll().build()
//        StrictMode.setThreadPolicy(policy)
//        try {
//            Class.forName(classs)
//            val ConnURL =
//                ("jdbc:jtds:sqlserver://$databaseServer:1433/$databaseName;encrypt=false;user=$databaseUser;password=$databasePassword;")
//            DriverManager.setLoginTimeout(3)
//            conn = DriverManager.getConnection(ConnURL)
//
//            val sql =
//                "SELECT * FROM tbl_Users WHERE username = '$username' AND passwd = '$userpassword'"
//            val statement = conn.createStatement()
//            result = statement.executeQuery(sql)
//
//            while (result.next()) {
//                name = result.getString("employee_name")
//            }
//
//
//        }catch (e: Exception){
//            e.printStackTrace()
//            Toast.makeText(this,"Cannot connect to database",Toast.LENGTH_SHORT).show()
//            return false
//        }
//        return TODO("Provide the return value")
//    }


    private fun showDatePickerDialog(dateEditText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            // Format the date and set it as the text of EditText using dd/MM/yyyy format
            val formattedDate = String.format(Locale.US, "%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
            dateEditText.setText(formattedDate)
        }, year, month, day)

        dpd.show()
    }


}



