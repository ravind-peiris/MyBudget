package com.example.mybudget

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupRestoreActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoBackups: TextView
    private val STORAGE_PERMISSION_CODE = 101
    
    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("user_profile", MODE_PRIVATE)
        val darkThemeEnabled = sharedPref.getBoolean("dark_theme", false)
        if (darkThemeEnabled) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_backup_restore)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerBackups)
        tvNoBackups = findViewById(R.id.tvNoBackups)
        
        // Set up RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        // Create backup button
        findViewById<Button>(R.id.btnCreateBackup).setOnClickListener {
            if (checkPermission()) {
                createBackup()
            } else {
                requestPermission()
            }
        }
        
        // Load backups if permission is granted
        if (checkPermission()) {
            loadBackups()
        }
    }
    
    override fun onResume() {
        super.onResume()
        if (checkPermission()) {
            loadBackups()
        }
    }
    
    private fun loadBackups() {
        val backups = DataUtils.getBackupFiles()
        
        if (backups.isEmpty()) {
            tvNoBackups.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvNoBackups.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            recyclerView.adapter = BackupAdapter(backups) { backupFile ->
                showRestoreConfirmationDialog(backupFile)
            }
        }
    }
    
    private fun createBackup() {
        val backupPath = DataUtils.createBackup(this)
        if (backupPath != null) {
            Toast.makeText(this, "Backup created successfully", Toast.LENGTH_SHORT).show()
            loadBackups()
        } else {
            Toast.makeText(this, "Failed to create backup", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun restoreFromBackup(backupFile: File) {
        if (DataUtils.restoreFromBackup(this, backupFile)) {
            Toast.makeText(this, "Restore completed successfully", Toast.LENGTH_SHORT).show()
            // Restart the app to apply restored settings
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finishAffinity()
        } else {
            Toast.makeText(this, "Failed to restore from backup", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showRestoreConfirmationDialog(backupFile: File) {
        AlertDialog.Builder(this)
            .setTitle("Restore Backup")
            .setMessage("This will replace all your current data with data from the selected backup. Are you sure you want to continue?")
            .setPositiveButton("Restore") { _, _ ->
                restoreFromBackup(backupFile)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun checkPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            true // For Android 11+ we use scoped storage
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    private fun requestPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_CODE
            )
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadBackups()
            } else {
                Toast.makeText(this, "Storage permission is required to manage backups", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    inner class BackupAdapter(
        private val backups: List<File>,
        private val onRestoreClick: (File) -> Unit
    ) : RecyclerView.Adapter<BackupAdapter.BackupViewHolder>() {
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BackupViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_backup, parent, false)
            return BackupViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: BackupViewHolder, position: Int) {
            holder.bind(backups[position])
        }
        
        override fun getItemCount() = backups.size
        
        inner class BackupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvBackupName: TextView = itemView.findViewById(R.id.tvBackupName)
            private val tvBackupDate: TextView = itemView.findViewById(R.id.tvBackupDate)
            private val tvBackupSize: TextView = itemView.findViewById(R.id.tvBackupSize)
            private val btnRestore: Button = itemView.findViewById(R.id.btnRestore)
            
            fun bind(backupFile: File) {
                // Extract date from filename (format: mybudget_backup_yyyyMMdd_HHmmss.zip)
                val fileName = backupFile.name
                val datePattern = "yyyyMMdd_HHmmss"
                
                try {
                    val dateStr = fileName.substring(
                        fileName.indexOf("_", fileName.indexOf("_") + 1) + 1,
                        fileName.lastIndexOf(".")
                    )
                    
                    val date = SimpleDateFormat(datePattern, Locale.getDefault()).parse(dateStr)
                    val formattedDate = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault()).format(date ?: Date())
                    
                    tvBackupName.text = "Backup"
                    tvBackupDate.text = formattedDate
                    tvBackupSize.text = "Size: ${formatFileSize(backupFile.length())}"
                    
                    btnRestore.setOnClickListener {
                        onRestoreClick(backupFile)
                    }
                } catch (e: Exception) {
                    tvBackupName.text = fileName
                    tvBackupDate.text = "Unknown date"
                    tvBackupSize.text = "Size: ${formatFileSize(backupFile.length())}"
                }
            }
            
            private fun formatFileSize(size: Long): String {
                return when {
                    size < 1024 -> "$size B"
                    size < 1024 * 1024 -> "${size / 1024} KB"
                    else -> "${size / (1024 * 1024)} MB"
                }
            }
        }
    }
}
