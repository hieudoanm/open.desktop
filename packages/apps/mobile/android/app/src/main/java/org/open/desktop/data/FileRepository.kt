package org.open.desktop.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class FileEntry(
    val uri: Uri,
    val name: String,
    val isDirectory: Boolean,
    val mimeType: String?,
    val sizeBytes: Long,
    val lastModified: Long,
) {
    val displayType: String
        get() =
            when {
                isDirectory -> "Folder"
                mimeType != null -> mimeType.substringAfterLast('/').uppercase()
                name.contains('.') -> name.substringAfterLast('.').uppercase()
                else -> "File"
            }
}

class FileRepository(
    private val context: Context,
) {
    suspend fun listChildren(directoryUri: Uri): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val directory =
                    DocumentFile.fromTreeUri(context, directoryUri)
                        ?: error("The selected location is not accessible")
                directory
                    .listFiles()
                    .map { it.toEntry() }
                    .sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
            }
        }

    suspend fun createFolder(
        parentUri: Uri,
        name: String,
    ): Result<FileEntry> =
        withContext(Dispatchers.IO) {
            runCatching {
                val parent = DocumentFile.fromTreeUri(context, parentUri) ?: error("Parent folder is not accessible")
                val cleanName = name.trim().ifBlank { error("Folder name cannot be empty") }
                parent.createDirectory(cleanName)?.toEntry() ?: error("Android did not allow the folder to be created")
            }
        }

    suspend fun rename(
        uri: Uri,
        name: String,
    ): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val document =
                    DocumentFile.fromSingleUri(context, uri) ?: DocumentFile.fromTreeUri(context, uri)
                        ?: error("File is not accessible")
                val cleanName = name.trim().ifBlank { error("Name cannot be empty") }
                if (!document.renameTo(cleanName)) error("Android did not allow this item to be renamed")
            }
        }

    suspend fun delete(uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val document =
                    DocumentFile.fromSingleUri(context, uri) ?: DocumentFile.fromTreeUri(context, uri)
                        ?: error("File is not accessible")
                if (!document.delete()) error("Android did not allow this item to be deleted")
            }
        }

    suspend fun copyInto(
        sourceUri: Uri,
        targetDirectoryUri: Uri,
    ): Result<FileEntry> =
        withContext(Dispatchers.IO) {
            runCatching {
                val source =
                    DocumentFile.fromSingleUri(context, sourceUri) ?: DocumentFile.fromTreeUri(context, sourceUri)
                        ?: error("Source file is not accessible")
                if (source.isDirectory) error("Copying folders is not currently supported")
                val targetDirectory =
                    DocumentFile.fromTreeUri(context, targetDirectoryUri)
                        ?: error("Target folder is not accessible")
                val mimeType = source.type ?: mimeTypeForName(source.name.orEmpty()) ?: "application/octet-stream"
                val target =
                    targetDirectory.createFile(mimeType, source.name ?: "copy")
                        ?: error("Target file could not be created")
                context.contentResolver.openInputStream(source.uri)?.use { input ->
                    context.contentResolver.openOutputStream(target.uri)?.use { output ->
                        input.copyTo(output)
                    } ?: error("Target file could not be opened")
                } ?: error("Source file could not be opened")
                target.toEntry()
            }
        }

    suspend fun search(
        rootUri: Uri,
        query: String,
        limit: Int = 30,
    ): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val normalized = query.trim().lowercase()
                if (normalized.isEmpty()) return@runCatching emptyList()
                val root = DocumentFile.fromTreeUri(context, rootUri) ?: error("The selected location is not accessible")
                val results = mutableListOf<FileEntry>()
                val pending = ArrayDeque<DocumentFile>()
                pending.add(root)
                var visited = 0
                while (pending.isNotEmpty() && results.size < limit && visited < 250) {
                    val current = pending.removeFirst()
                    visited++
                    val children = runCatching { current.listFiles() }.getOrDefault(emptyArray())
                    for (child in children) {
                        if (child.name?.lowercase()?.contains(normalized) == true) results += child.toEntry()
                        if (child.isDirectory && results.size < limit) pending.add(child)
                        if (results.size >= limit || visited >= 250) break
                    }
                }
                results
            }
        }

    fun openIntent(entry: FileEntry): Intent =
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(entry.uri, entry.mimeType ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun DocumentFile.toEntry() =
        FileEntry(
            uri = uri,
            name = name ?: uri.lastPathSegment ?: "Unnamed",
            isDirectory = isDirectory,
            mimeType = type,
            sizeBytes = if (isFile) length() else 0L,
            lastModified = lastModified(),
        )

    private fun mimeTypeForName(name: String): String? {
        val extension = name.substringAfterLast('.', "")
        if (extension.isBlank()) return null
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase())
    }
}
