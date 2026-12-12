package com.riangle.nimbra.engine

import android.content.Context
import java.io.File

/**
 * Where the engine keeps its files, in the app's own storage: the encrypted store and
 * settings in `noBackupFiles/nimbra` (never in a backup or a device transfer), what it can
 * fetch again in `cache/nimbra`, and the secrets' sealed items beside the store.
 */
class EngineFolders(val data: File, val cache: File, val secrets: File) {
    companion object {
        fun of(context: Context): EngineFolders {
            val data = File(context.noBackupFilesDir, "nimbra")
            val folders = EngineFolders(
                data = data,
                cache = File(context.cacheDir, "nimbra"),
                secrets = File(context.noBackupFilesDir, "secrets"),
            )
            listOf(folders.data, folders.cache, folders.secrets).forEach { dir ->
                if (!dir.isDirectory && !dir.mkdirs()) error("Couldn't make the folder ${dir.name}.")
            }
            return folders
        }
    }
}
