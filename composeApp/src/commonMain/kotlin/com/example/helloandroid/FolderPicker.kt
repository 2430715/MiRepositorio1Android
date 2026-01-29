package com.example.helloandroid

import androidx.compose.runtime.Composable

@Composable
expect fun rememberFolderPicker(onFilesSelected: (List<String>) -> Unit): () -> Unit
