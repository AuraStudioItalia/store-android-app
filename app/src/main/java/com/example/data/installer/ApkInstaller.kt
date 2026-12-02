package com.example.data.installer

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.data.model.AuraAppItem
import java.io.File

object ApkInstaller {

    fun isInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun getInstalledVersionName(context: Context, packageName: String): String? {
        return try {
            val pInfo = context.packageManager.getPackageInfo(packageName, 0)
            pInfo.versionName
        } catch (e: Exception) {
            null
        }
    }

    fun getInstalledVersionCode(context: Context, packageName: String): Long {
        return try {
            val pInfo = context.packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun canInstallApk(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false

        if (!canInstallApk(context)) {
            openInstallPermissionSettings(context)
            return false
        }

        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun checkAndEnrichApps(context: Context, apps: List<AuraAppItem>): List<AuraAppItem> {
        return apps.map { app ->
            val pkg = app.appData.apk.packageName
            val installed = isInstalled(context, pkg)
            val instVerName = getInstalledVersionName(context, pkg)
            val instVerCode = getInstalledVersionCode(context, pkg)
            
            val repoVer = app.appData.version
            var hasUpd = false
            if (installed && instVerName != null) {
                hasUpd = isVersionNewer(repoVersion = repoVer, installedVersion = instVerName)
            }

            app.copy(
                isInstalled = installed,
                installedVersionName = instVerName,
                installedVersionCode = instVerCode,
                hasUpdate = hasUpd
            )
        }
    }

    internal fun isVersionNewer(repoVersion: String, installedVersion: String): Boolean {
        val cleanRepo = repoVersion.trim().removePrefix("v").removePrefix("V")
        val cleanInst = installedVersion.trim().removePrefix("v").removePrefix("V")
        if (cleanRepo.equals(cleanInst, ignoreCase = true)) return false

        val (repoBase, repoSuffix) = splitVersionAndSuffix(cleanRepo)
        val (instBase, instSuffix) = splitVersionAndSuffix(cleanInst)

        val repoParts = repoBase.split(".").mapNotNull { it.takeWhile { ch -> ch.isDigit() }.toIntOrNull() }
        val instParts = instBase.split(".").mapNotNull { it.takeWhile { ch -> ch.isDigit() }.toIntOrNull() }

        if (repoParts.isNotEmpty() && instParts.isNotEmpty()) {
            val maxLength = maxOf(repoParts.size, instParts.size)
            for (i in 0 until maxLength) {
                val repoVal = repoParts.getOrElse(i) { 0 }
                val instVal = instParts.getOrElse(i) { 0 }
                if (repoVal > instVal) return true
                if (repoVal < instVal) return false
            }
            return suffixRank(repoSuffix) > suffixRank(instSuffix)
        }

        return cleanRepo.compareTo(cleanInst, ignoreCase = true) > 0
    }

    private fun splitVersionAndSuffix(version: String): Pair<String, String> {
        val dashIdx = version.indexOf('-')
        return if (dashIdx >= 0) {
            version.substring(0, dashIdx) to version.substring(dashIdx + 1).lowercase()
        } else {
            version to ""
        }
    }

    private fun suffixRank(suffix: String): Int = when {
        suffix.contains("alpha") -> 1
        suffix.contains("beta") -> 2
        suffix.contains("rc") -> 3
        suffix.isEmpty() || suffix == "stable" -> 4
        else -> 3
    }
}
