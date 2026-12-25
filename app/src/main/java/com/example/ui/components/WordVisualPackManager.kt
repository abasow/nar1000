package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipInputStream

/**
 * Automatically unpacks `assets/word_visuals_pack.zip` into app-internal storage on startup
 * so dozens (or hundreds) of compact WebP word illustrations stay neatly bundled in a single
 * tiny archive (~0.6 MB for 77 crisp 448×448 illustrations) and load instantaneously via Coil.
 */
object WordVisualPackManager {
    private const val ASSET_ZIP_NAME = "word_visuals_pack.zip"
    private const val EXTRACT_DIR_NAME = "word_visuals_pack"
    private const val MARKER_FILE_NAME = ".pack_meta"
    private const val PACK_SIGNATURE = "v1:77"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val extracting = AtomicBoolean(false)
    private val lock = Any()

    private val _packRevision = MutableStateFlow(0)
    val packRevision: StateFlow<Int> = _packRevision.asStateFlow()

    @Volatile
    private var isVerifiedReady: Boolean = false

    fun getPackDir(context: Context): File = File(context.applicationContext.filesDir, EXTRACT_DIR_NAME)

    /**
     * Triggers non-blocking extraction of the bundled zip pack on app startup.
     * Subsequent launches verify the marker file in < 1 ms and skip unpacking.
     */
    fun ensureExtractedAsync(context: Context) {
        val appContext = context.applicationContext
        if (isVerifiedReady) return
        if (!extracting.compareAndSet(false, true)) return
        scope.launch {
            try {
                ensureExtractedBlocking(appContext)
            } finally {
                extracting.set(false)
            }
        }
    }

    /**
     * Returns the extracted `.webp` file for [imageKey] if available locally.
     * Triggers background extraction automatically if the pack hasn't unpacked yet.
     */
    fun resolveFile(context: Context, imageKey: String?): File? {
        if (imageKey.isNullOrBlank()) return null
        val sanitizedKey = imageKey.trim().lowercase()
        if (!sanitizedKey.matches(KEY_REGEX)) return null
        val target = File(getPackDir(context), "$sanitizedKey.webp")
        if (target.exists() && target.length() > 0L) {
            return target
        }
        ensureExtractedAsync(context)
        return null
    }

    private fun ensureExtractedBlocking(appContext: Context) {
        synchronized(lock) {
            val dir = getPackDir(appContext)
            val marker = File(dir, MARKER_FILE_NAME)
            if (marker.exists() && marker.readText().trim() == PACK_SIGNATURE) {
                isVerifiedReady = true
                if (_packRevision.value == 0) _packRevision.value = 1
                return
            }

            if (!dir.exists() && !dir.mkdirs()) {
                return
            }

            val canonicalDir = dir.canonicalFile
            val buffer = ByteArray(16 * 1024)
            var extractedCount = 0

            appContext.assets.open(ASSET_ZIP_NAME).use { assetStream ->
                ZipInputStream(assetStream.buffered()).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory && (name.endsWith(".webp") || name == "manifest.txt")) {
                            val outFile = File(canonicalDir, name).canonicalFile
                            // Guard against Zip Slip path traversal
                            if (outFile.path.startsWith(canonicalDir.path + File.separator)) {
                                outFile.parentFile?.mkdirs()
                                val tmpFile = File(outFile.parentFile, "${outFile.name}.tmp")
                                FileOutputStream(tmpFile).use { fos ->
                                    var read = zip.read(buffer)
                                    while (read != -1) {
                                        fos.write(buffer, 0, read)
                                        read = zip.read(buffer)
                                    }
                                    fos.flush()
                                }
                                if (outFile.exists()) outFile.delete()
                                tmpFile.renameTo(outFile)
                                if (name.endsWith(".webp")) extractedCount++
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }

            if (extractedCount > 0) {
                marker.writeText(PACK_SIGNATURE)
                isVerifiedReady = true
                _packRevision.value = _packRevision.value + 1
            }
        }
    }

    private val KEY_REGEX = Regex("^[a-z0-9_]+$")
}

/**
 * Remembers and reacts to the extracted WebP file for [imageKey] from the bundled zip pack.
 */
@Composable
fun rememberWordVisualFile(imageKey: String?): File? {
    if (imageKey.isNullOrBlank() || LocalInspectionMode.current) return null
    val context = LocalContext.current
    val revision by WordVisualPackManager.packRevision.collectAsStateWithLifecycle()
    return remember(imageKey, revision) {
        WordVisualPackManager.resolveFile(context, imageKey)
    }
}
