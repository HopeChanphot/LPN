package com.example.LPN

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.example.LPN.Database.*
import com.example.LPN.Modle.ScannedBarcodeRepository
import com.example.tscdll.TSCActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class Counting2 : AppCompatActivity() {

    private val tscDll = TSCActivity() // BT
    private lateinit var etText2: EditText


    private lateinit var dbHelper: DatabaseHelper

    val quan: Int = 1
    internal lateinit var db: DatabaseHelper
    internal lateinit var gg: MainActivity
    internal lateinit var cor: CoordinatorLayout
    internal lateinit var on: ImageView

    companion object {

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

    @SuppressLint("MissingInflatedId", "SuspiciousIndentation")
    @android.annotation.TargetApi(android.os.Build.VERSION_CODES.CUPCAKE)
     override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this) // Initialization


        // gg = MainActivity()
        setContentView(R.layout.activity_counting2)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val minusButton = findViewById<FloatingActionButton>(R.id.minus)
        val plusButton = findViewById<FloatingActionButton>(R.id.plus)
        val numberEditText = findViewById<EditText>(R.id.Additem)


        etText2 = findViewById(R.id.edt_ip2)

        val sharedPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val savedIPAddress = sharedPref.getString("IPAddress", "") // Default value is an empty string
        etText2.setText(savedIPAddress)

        val buttonp = findViewById<Button>(R.id.button_print)

        val editTextBarcode=findViewById<EditText>(R.id.edt_2)




        // Ensuring the initial number displayed is 0
        numberEditText.setText("0")

        minusButton.setOnClickListener {
            val currentValue = numberEditText.text.toString().toInt()
            if (currentValue > 0) {
                numberEditText.setText((currentValue - 1).toString())
            }
        }

        plusButton.setOnClickListener {
            val currentValue = numberEditText.text.toString().toInt()
            numberEditText.setText((currentValue + 1).toString())
        }



        buttonp.setOnClickListener {
            // Retrieve the barcode text

            val barcodeTextp = editTextBarcode.text.toString()

            val editTextBarcode=findViewById<EditText>(R.id.edt_2)


            val numberp = numberEditText.text.toString()

            var numberInt = 0
            var numberInt2 = 0.5


            numberInt = numberp.toInt()

            // Check if the barcode text is empty
            if (barcodeTextp.isEmpty()|| numberp.toIntOrNull() == null || numberp.toInt() == 0) {
                // Provide a generic error message covering all bases
                val errorMessage = when {
                    barcodeTextp.isEmpty() -> "Please fill in the barcode field before printing."
                    numberp.toIntOrNull() == null -> "Please enter a valid number."
                    else -> "The quantity must be greater than zero to print."
                }
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            } else {

                val editTextBarcode=findViewById<EditText>(R.id.edt_2)


                val numberp = numberEditText.text.toString()

                var numberInt = 0
                var numberInt2 = 0.5


                numberInt = numberp.toInt()


                val bt = editTextBarcode.text.toString()


                tscDll.openport(etText2.text.toString()) // BT

                tscDll.sendcommand("SIZE 15 mm, 5 mm\r\n")
                tscDll.sendcommand("SPEED 4\r\n")
                tscDll.sendcommand("DENSITY 20\r\n")
                tscDll.sendcommand("CODEPAGE UTF-8\r\n")
                tscDll.sendcommand("SET TEAR ON\r\n")
                tscDll.clearbuffer()

// Assuming 'BAR' command creates lines, reposition these if necessary to avoid overlap
//                tscDll.sendcommand("BAR 15,50,3,200\r\n")  // Horizontal line before "Part No"
//                tscDll.sendcommand("BAR 15,50,300,3\r\n")  // Head of part

// New barcode with increased spacing and ensuring text is printed below
  //              tscDll.barcode(2, 2, "128", 30, 1, 0, 2 ,2, "$bt") // Position adjusted and height increased
// Assuming '2' is the smallest setting that still allows for a scannable barcode.
                tscDll.barcode(2, 2, "128", 15, 1, 0, 1, 0, "$bt")



// Print the label
                tscDll.printlabel(numberInt, 1)

// Close the port
                tscDll.closeport(5000)


             //   ScannedBarcodeRepository.addBarcode(editTextBarcode.text.toString() + "," + editTexttypey.text.toString() + "," + dateTextView.text.toString())


            }
        }





    }




}



