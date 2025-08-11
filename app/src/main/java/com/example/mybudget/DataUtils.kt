package com.example.mybudget

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object DataUtils {
    private const val FILENAME = "user_data.txt"
    private const val BACKUP_FOLDER = "MyBudget/Backups"

    fun readAllRecords(context: Context): List<String> {
        return try {
            context.openFileInput(FILENAME).bufferedReader().useLines { lines ->
                lines.toList().filter { it.isNotBlank() }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteAllRecords(context: Context) {
        context.deleteFile(FILENAME)
    }

    fun createBackup(context: Context): String? {
        try {
            val file = File(context.filesDir, FILENAME)
            if (!file.exists()) return null

            // Create backup directory if it doesn't exist
            val backupDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), BACKUP_FOLDER)
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            // Create a timestamped backup file
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFile = File(backupDir, "mybudget_backup_$timestamp.zip")

            // Create zip file containing user data
            ZipOutputStream(FileOutputStream(backupFile)).use { zipOut ->
                // Add user_data.txt to zip
                val fileToZip = File(context.filesDir, FILENAME)
                FileInputStream(fileToZip).use { fis ->
                    val zipEntry = ZipEntry(FILENAME)
                    zipOut.putNextEntry(zipEntry)
                    val bytes = ByteArray(1024)
                    var length: Int
                    while (fis.read(bytes).also { length = it } >= 0) {
                        zipOut.write(bytes, 0, length)
                    }
                }

                // Add shared preferences if needed
                val sharedPrefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
                val userProfilePrefs = File(sharedPrefsDir, "user_profile.xml")
                if (userProfilePrefs.exists()) {
                    FileInputStream(userProfilePrefs).use { fis ->
                        val zipEntry = ZipEntry("user_profile.xml")
                        zipOut.putNextEntry(zipEntry)
                        val bytes = ByteArray(1024)
                        var length: Int
                        while (fis.read(bytes).also { length = it } >= 0) {
                            zipOut.write(bytes, 0, length)
                        }
                    }
                }

                val budgetPrefs = File(sharedPrefsDir, "budget_prefs.xml")
                if (budgetPrefs.exists()) {
                    FileInputStream(budgetPrefs).use { fis ->
                        val zipEntry = ZipEntry("budget_prefs.xml")
                        zipOut.putNextEntry(zipEntry)
                        val bytes = ByteArray(1024)
                        var length: Int
                        while (fis.read(bytes).also { length = it } >= 0) {
                            zipOut.write(bytes, 0, length)
                        }
                    }
                }
            }

            return backupFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun getBackupFiles(): List<File> {
        val backupDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), BACKUP_FOLDER)
        if (!backupDir.exists()) return emptyList()
        
        return backupDir.listFiles { file -> 
            file.isFile && file.name.startsWith("mybudget_backup_") && file.name.endsWith(".zip") 
        }?.toList() ?: emptyList()
    }

    fun restoreFromBackup(context: Context, backupFile: File): Boolean {
        try {
            ZipInputStream(FileInputStream(backupFile)).use { zipIn ->
                var zipEntry = zipIn.nextEntry
                while (zipEntry != null) {
                    when (zipEntry.name) {
                        FILENAME -> {
                            // Restore user data
                            FileOutputStream(File(context.filesDir, FILENAME)).use { fos ->
                                val buffer = ByteArray(1024)
                                var len: Int
                                while (zipIn.read(buffer).also { len = it } > 0) {
                                    fos.write(buffer, 0, len)
                                }
                            }
                        }
                        "user_profile.xml" -> {
                            // Restore user profile preferences
                            val sharedPrefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
                            if (!sharedPrefsDir.exists()) sharedPrefsDir.mkdirs()
                            
                            FileOutputStream(File(sharedPrefsDir, "user_profile.xml")).use { fos ->
                                val buffer = ByteArray(1024)
                                var len: Int
                                while (zipIn.read(buffer).also { len = it } > 0) {
                                    fos.write(buffer, 0, len)
                                }
                            }
                        }
                        "budget_prefs.xml" -> {
                            // Restore budget preferences
                            val sharedPrefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
                            if (!sharedPrefsDir.exists()) sharedPrefsDir.mkdirs()
                            
                            FileOutputStream(File(sharedPrefsDir, "budget_prefs.xml")).use { fos ->
                                val buffer = ByteArray(1024)
                                var len: Int
                                while (zipIn.read(buffer).also { len = it } > 0) {
                                    fos.write(buffer, 0, len)
                                }
                            }
                        }
                    }
                    zipIn.closeEntry()
                    zipEntry = zipIn.nextEntry
                }
            }
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
