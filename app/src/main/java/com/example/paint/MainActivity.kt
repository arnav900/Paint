package com.example.paint

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.paint.utils.Constants
import dev.sasikanth.colorsheet.ColorSheet

class MainActivity : AppCompatActivity() {
    private lateinit var drawingView: DrawingView
    private var saveFileName = ""
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val requestReadStorageLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted ->
        if (permissionGranted) {
            openFile()
        }
        else {
            Toast.makeText(this@MainActivity, "Read permission required to open drawings!", Toast.LENGTH_SHORT).show()
        }
    }
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        uri ->
        uri?.let {
            drawingView.loadImage(it)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        drawingView = findViewById(R.id.drawingView)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_item_1_stroke_width -> {
                showStrokeWidthDialog()
                true
            }
            R.id.menu_item_2_stroke_color -> {
                showStrokeColorDialog()
                true
            }
            R.id.menu_item_3_undo -> {
                drawingView.undoLastPath()
                true
            }
            R.id.menu_item_4_save -> {
                showSaveFilenameDialog()
                true
            }
            R.id.menu_item_5_open -> {
                val permissionGranted = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
                if (permissionGranted) {
                    openFile()
                }
                else {
                    requestReadStorageLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                }
                true
            }
            R.id.menu_item_6_exit -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun openFile() {
        imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun showSaveFilenameDialog() {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.save_file_dialog_box, null, false)

        builder.setView(dialogView)
        val filenameEditText = dialogView.findViewById<EditText>(R.id.filenameEditText)

        builder.setPositiveButton("Save") {
            dialog, _ ->
            saveFileName = filenameEditText.text.toString()
            if (saveFileName.isEmpty()) {
                Toast.makeText(this@MainActivity, "File name cannot be empty!", Toast.LENGTH_SHORT).show()
            }
            else {
                drawingView.saveDrawing(saveFileName)
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel") {
            dialog, _ ->
            dialog.cancel()
        }

        builder.create().show()
    }
    private fun showStrokeColorDialog() {
        val colorSheet = ColorSheet()
        colorSheet.colorPicker(Constants.colorPresets, drawingView.getStrokeColor()) {
            drawingView.setStrokeColor(it)
        }
        colorSheet.show(supportFragmentManager)
    }

    private fun showStrokeWidthDialog() {
        val dialogBuilder = AlertDialog.Builder(this)

        val dialogView = layoutInflater.inflate(R.layout.stroke_width_dialog_box, null, false)
        dialogBuilder.setView(dialogView)

        val seekBar = dialogView.findViewById<SeekBar>(R.id.stroke_width_seek_bar)
        val seekBarProgress = dialogView.findViewById<TextView>(R.id.stroke_width_seek_bar_progress)
        seekBar.progress = drawingView.getStrokeWidth().toInt()
        seekBarProgress.text = seekBar.progress.toString()
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(p0: SeekBar?, progress: Int, p2: Boolean) {
                seekBarProgress.text = p0?.progress.toString()
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {}
            override fun onStopTrackingTouch(p0: SeekBar?) {}
        })

        dialogBuilder.setPositiveButton("OK") { dialog, _ ->
            val selectedWidth = seekBar.progress.toFloat()
            drawingView.setStrokeWidth(selectedWidth)
            dialog.dismiss()
        }

        dialogBuilder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        dialogBuilder.create().show()
    }
}