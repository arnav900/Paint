package com.example.paint

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.sasikanth.colorsheet.ColorSheet

class MainActivity : AppCompatActivity() {
    private lateinit var drawingView: DrawingView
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
                saveDrawing()
                true
            }
            R.id.menu_item_5_open -> {
                openFile()
                true
            }
            R.id.menu_item_6_exit -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveDrawing() {

    }

    private fun openFile() {

    }

    private fun showStrokeColorDialog() {
        val colorPresets = intArrayOf(
            Color.BLACK, Color.RED, Color.GREEN, Color.BLUE,
            Color.YELLOW, Color.CYAN, Color.MAGENTA, Color.DKGRAY
        )

        val colorSheet = ColorSheet()
        colorSheet.colorPicker(colorPresets, drawingView.getStrokeColor()) {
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