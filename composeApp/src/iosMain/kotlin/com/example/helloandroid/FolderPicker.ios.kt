package com.example.helloandroid

import androidx.compose.runtime.Composable

@Composable
actual fun rememberFolderPicker(onFilesSelected: (List<String>) -> Unit): () -> Unit {
    // Implementación simplificada para iOS (iOS tiene un sistema de archivos muy restringido)
    return { 
        println("Selección de carpetas no disponible en esta demo de iOS")
    }
}
