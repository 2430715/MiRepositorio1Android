package com.example.helloandroid

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.documentfile.provider.DocumentFile

@Composable
actual fun rememberFolderPicker(onFilesSelected: (List<String>) -> Unit): () -> Unit {
    val context = LocalContext.current
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            // Persistir permisos
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            
            val documentFile = DocumentFile.fromTreeUri(context, it)
            val files = documentFile?.listFiles()
                ?.filter { file -> file.name?.endsWith(".mp3", ignoreCase = true) == true }
                ?.map { file -> file.uri.toString() }
                ?: emptyList()
            
            onFilesSelected(files)
        }
    }
    
    return { launcher.launch(null) }
}
