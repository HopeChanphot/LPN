package com.example.LPN

import android.app.Activity
import android.app.DatePickerDialog
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.LPN.R
import java.text.SimpleDateFormat
import java.util.*

class Setup : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        val textViewDate = findViewById<TextView>(R.id.textView_date)
        val editTextBranch = findViewById<EditText>(R.id.editText_branch)
        val editTextLocation = findViewById<EditText>(R.id.editText_location)
        val editTextUser = findViewById<EditText>(R.id.editText_user)
        val buttonNext = findViewById<Button>(R.id.button_next)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        init(textViewDate, editTextBranch, editTextLocation, editTextUser)

        textViewDate.setOnClickListener{
            onDatePick(textViewDate)
        }

        buttonNext.setOnClickListener{
            when {
                editTextBranch.text.toString().trim().isEmpty() -> {
                    Toast.makeText(this, "Please Enter Branch", Toast.LENGTH_SHORT).show()
                }

                editTextLocation.text.toString().trim().isEmpty() -> {
                    Toast.makeText(this, "Please Enter Location", Toast.LENGTH_SHORT).show()
                }

                editTextUser.text.toString().trim().isEmpty() -> {
                    Toast.makeText(this, "Please Enter User", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    record_date=textViewDate.text.toString()
                    user_branch = editTextBranch.text.toString()
                    record_location=editTextLocation.text.toString()
                    user = editTextUser.text.toString()

                    record_user = editTextUser.text.toString()

                    //save in shared pref:
                    setBranch(user_branch!!)
                    setLocation(record_location!!)
                    setUser(user)

                    setUserre(record_user!!)


                    val intent = Intent(this, Counting::class.java)
                    startActivity(intent)
                }
            }
        }
    }

    private fun init(textViewDate: TextView, editTextBranch: EditText, editTextLocation: EditText, editTextUser: EditText){
        val dateF=SimpleDateFormat("dd/MM/yy", Locale.ENGLISH)
        val date=dateF.format(Calendar.getInstance().time)
        textViewDate.text = date.toString()

        //load from shared pref:
//        editTextBranch.setText(loadBranch())
//        editTextLocation.setText(loadLocation())
//        editTextUser.setText(loadUser())
        editTextBranch.setText(loadBranch())
        editTextLocation.setText(loadLocation())
        editTextUser.setText(loadUser())
    }

    private fun onDatePick(textViewDate: TextView){
        val c=Calendar.getInstance()
        var year=c.get(Calendar.YEAR)
        var month=c.get(Calendar.MONTH)
        var day=c.get(Calendar.DAY_OF_MONTH)
        val dpd= DatePickerDialog(
            this,
            DatePickerDialog.OnDateSetListener { _, myear, mmonth, mday ->
                day = mday
                month = mmonth + 1
                year = myear

                textViewDate.text = "$day/$month/$year"
            },
            year,
            month,
            day
        )
        dpd.show()
    }

    private fun showConfirmDialog() {
        lateinit var dialog: AlertDialog
        val builder= AlertDialog.Builder(this)
        builder.setTitle("Are you sure?")
        builder.setMessage("Go back to main menu")

        val dialogClickListener= DialogInterface.OnClickListener { _, which ->
            when (which) {
                DialogInterface.BUTTON_POSITIVE -> {

                    val a=Intent(this, MainActivity::class.java)

                    a.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(a)

                }
                DialogInterface.BUTTON_NEUTRAL -> {
                    dialog.dismiss()
                }
            }
        }
        builder.setPositiveButton("YES", dialogClickListener)

        builder.setNeutralButton("CANCEL", dialogClickListener)

        dialog=builder.create()

        dialog.show()
    }

    private fun setBranch(v: String){
        val editor = getSharedPreferences("branch", Activity.MODE_PRIVATE).edit()
        editor.putString("valBranch", v)
        editor.apply()
    }

    private fun setLocation(v: String){
        val editor = getSharedPreferences("location", Activity.MODE_PRIVATE).edit()
        editor.putString("valLocation", v)
        editor.apply()
    }

    private fun setUser(v: String){
        val editor = getSharedPreferences("user", Activity.MODE_PRIVATE).edit()
        editor.putString("valUser", v)
        editor.apply()
    }

    private fun setUserre(v: String){
        val editor = getSharedPreferences("userre", Activity.MODE_PRIVATE).edit()
        editor.putString("valUserre", v)
        editor.apply()
    }



    private fun loadBranch() : String{
        val prefs = getSharedPreferences("branch", Activity.MODE_PRIVATE)
        return prefs.getString("valBranch", "").toString()
    }

    private fun loadLocation() : String{
        val prefs = getSharedPreferences("location", Activity.MODE_PRIVATE)
        return prefs.getString("valLocation", "").toString()
    }

    private fun loadUser() :String{
        val prefs = getSharedPreferences("user", Activity.MODE_PRIVATE)
        return prefs.getString("valUser", "").toString()
    }

    override fun onBackPressed() {
        //confirm user go back
        showConfirmDialog()
        return
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }



}