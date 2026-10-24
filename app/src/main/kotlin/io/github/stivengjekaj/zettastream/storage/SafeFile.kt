package io.github.stivengjekaj.zettastream.storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Writes a file through a temporary file, so that a stop during a write keeps
 * the old file. One write runs at a time, so two writes do not mix their bytes.
 */
class SafeFile(private val file: File) {
    private val lock = Mutex()

    suspend fun write(text: String) = lock.withLock {
        withContext(Dispatchers.IO) {
            // The folder of a new profile does not exist before its first write.
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, file.name + ".tmp")
            temp.writeText(text)
            // File.renameTo does not replace a file on Windows. Files.move does, on each system.
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        }
    }
}
