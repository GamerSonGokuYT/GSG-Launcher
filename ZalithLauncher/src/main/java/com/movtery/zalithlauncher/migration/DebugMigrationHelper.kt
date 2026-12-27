/*
 * Zalith Launcher 2
 * Migration helper from old package builds to current package.
 */

package com.movtery.zalithlauncher.migration

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.movtery.zalithlauncher.path.PathManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "DebugMigrationHelper"
private val CANDIDATE_OLD_PACKAGES = listOf(
    "gsg.real.gsglauncher.debug",
    "com.movtery.zalithlauncher.debug",
    "com.movtery.zalithlauncher"
)
private const val PREFS_NAME = "gsg_migration_prefs"
private const val KEY_MIGRATED = "debug_package_migrated_v26_0_3"

object DebugMigrationHelper {

    suspend fun checkAndMigrate(context: Context) = withContext(Dispatchers.IO) {
        val currentPkg = context.packageName
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        try {
            var migrationPerformed = false

            for (oldPkg in CANDIDATE_OLD_PACKAGES) {
                if (oldPkg == currentPkg) continue

                // 1. External files migration (/sdcard/Android/data/<oldPkg>/files -> current)
                val oldExternalDir = File(Environment.getExternalStorageDirectory(), "Android/data/$oldPkg/files")
                val newExternalDir = context.getExternalFilesDir(null)

                if (oldExternalDir.exists() && oldExternalDir.isDirectory && newExternalDir != null) {
                    Log.i(TAG, "Migrating external files from ${oldExternalDir.absolutePath} to ${newExternalDir.absolutePath}")
                    val copiedAny = copyDirectoryContents(oldExternalDir, newExternalDir, overwrite = true)
                    if (copiedAny) migrationPerformed = true
                }

                // 2. Internal app data migration (/data/data/<oldPkg> -> /data/data/currentPkg)
                val currentInternalDir = context.filesDir.parentFile
                if (currentInternalDir != null) {
                    val oldInternalDir = File(currentInternalDir.parentFile, oldPkg)
                    if (oldInternalDir.exists() && oldInternalDir.isDirectory) {
                        Log.i(TAG, "Migrating internal files from ${oldInternalDir.absolutePath} to ${currentInternalDir.absolutePath}")

                        val oldFiles = File(oldInternalDir, "files")
                        val newFiles = context.filesDir
                        if (oldFiles.exists()) {
                            if (copyDirectoryContents(oldFiles, newFiles, overwrite = true)) migrationPerformed = true
                        }

                        val oldDatabases = File(oldInternalDir, "databases")
                        val newDatabases = File(currentInternalDir, "databases")
                        if (oldDatabases.exists()) {
                            if (copyDirectoryContents(oldDatabases, newDatabases, overwrite = true)) migrationPerformed = true
                        }

                        val oldSharedPrefs = File(oldInternalDir, "shared_prefs")
                        val newSharedPrefs = File(currentInternalDir, "shared_prefs")
                        if (oldSharedPrefs.exists()) {
                            if (copyDirectoryContents(oldSharedPrefs, newSharedPrefs, overwrite = true)) migrationPerformed = true
                        }
                    }
                }

                // 3. Uninstall old package if installed
                if (isPackageInstalled(context, oldPkg)) {
                    Log.i(TAG, "Old package $oldPkg is installed. Launching uninstall intent...")
                    promptUninstallPackage(context, oldPkg)
                }
            }

            if (migrationPerformed) {
                try {
                    PathManager.refreshPaths(context)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Eski sürüm verileri ve ayarlar başarıyla aktarıldı!", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to refresh PathManager after migration", e)
                }
            }

            prefs.edit().putBoolean(KEY_MIGRATED, true).apply()

        } catch (e: Exception) {
            Log.e(TAG, "Error during package data migration", e)
        }
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun promptUninstallPackage(context: Context, packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to prompt uninstall for $packageName", e)
        }
    }

    private fun copyDirectoryContents(sourceDir: File, targetDir: File, overwrite: Boolean = true): Boolean {
        if (!sourceDir.exists() || !sourceDir.isDirectory) return false
        if (!targetDir.exists()) targetDir.mkdirs()

        var copied = false
        val files = sourceDir.listFiles() ?: return false
        for (file in files) {
            val targetFile = File(targetDir, file.name)
            if (file.isDirectory) {
                if (copyDirectoryContents(file, targetFile, overwrite)) {
                    copied = true
                }
            } else {
                try {
                    file.copyTo(targetFile, overwrite = overwrite)
                    copied = true
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to copy file ${file.absolutePath} to ${targetFile.absolutePath}", e)
                }
            }
        }
        return copied
    }
}
