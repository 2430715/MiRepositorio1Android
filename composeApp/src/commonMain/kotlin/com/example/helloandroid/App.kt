package com.example.helloandroid

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    // Definimos el tema visual de Material Design 3
    MaterialTheme {
        // Inicializamos el reproductor de audio (específico para cada plataforma)
        val player = rememberAudioPlayer()
        // Inicializamos el gestor del acelerómetro para detectar movimiento
        val accelerometerManager = rememberAccelerometerManager()
        
        // Estado: Lista de canciones cargadas desde la carpeta seleccionada
        var playlist by remember { mutableStateOf(emptyList<String>()) }
        // Estado: Índice de la canción que está sonando actualmente
        var currentIndex by remember { mutableStateOf(0) }
        
        // Configuramos el selector de carpetas. Cuando se eligen archivos, actualizamos la playlist.
        val pickFolder = rememberFolderPicker { files ->
            if (files.isNotEmpty()) {
                playlist = files
                currentIndex = 0 // Reiniciamos al principio de la nueva lista
            }
        }
        
        // Texto que muestra la canción actual o un mensaje de aviso
        val currentSong = if (playlist.isNotEmpty()) playlist[currentIndex] else "Ninguna canción seleccionada"
        
        // Obtenemos los datos actuales del sensor (x, y, z)
        val sensorData by accelerometerManager.data
        // Bandera para evitar que una sola inclinación pase 100 canciones de golpe
        var canChangeByTilt by remember { mutableStateOf(true) }
        
        // Umbrales de sensibilidad: 5.0 es una inclinación clara, 2.0 es casi recto
        val tiltThreshold = 5.0f 
        val neutralThreshold = 2.0f 

        // Bloque de código que reacciona cada vez que los sensores o la playlist cambian
        LaunchedEffect(sensorData, playlist) {
            if (playlist.isEmpty()) return@LaunchedEffect // Si no hay canciones, no hacemos nada
            
            val x = sensorData.x // Inclinación Lateral (Izquierda/Derecha)
            val y = sensorData.y // Inclinación Vertical (Arriba/Abajo)
            
            if (canChangeByTilt) {
                // SI INCLINAMOS A LA DERECHA -> Siguiente canción
                if (x > tiltThreshold) {
                    currentIndex = (currentIndex + 1) % playlist.size
                    player.stop()
                    player.play(playlist[currentIndex])
                    canChangeByTilt = false // Bloqueamos hasta que vuelva a posición neutral
                } 
                // SI INCLINAMOS A LA IZQUIERDA -> Canción anterior
                else if (x < -tiltThreshold) {
                    currentIndex = if (currentIndex - 1 < 0) playlist.size - 1 else currentIndex - 1
                    player.stop()
                    player.play(playlist[currentIndex])
                    canChangeByTilt = false
                } 
                // SI INCLINAMOS HACIA ARRIBA -> Play (Reproducir)
                else if (y > tiltThreshold) {
                    player.play(playlist[currentIndex])
                    canChangeByTilt = false
                } 
                // SI INCLINAMOS HACIA ABAJO -> Pause (Pausar)
                else if (y < -tiltThreshold) {
                    player.pause()
                    canChangeByTilt = false
                }
            } else {
                // Si el móvil vuelve a estar recto (posición neutral), permitimos otra acción
                if (x > -neutralThreshold && x < neutralThreshold && 
                    y > -neutralThreshold && y < neutralThreshold) {
                    canChangeByTilt = true
                }
            }
        }

        // Diseño de la interfaz (UI)
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Reproductor Inteligente", style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(16.dp))

            // Botón para abrir el selector de carpetas del sistema
            Button(onClick = { pickFolder() }) {
                Text("📁 Seleccionar Carpeta de Música")
            }

            Spacer(Modifier.height(24.dp))

            // Tarjeta que muestra la canción que está sonando
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (playlist.isEmpty()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Canción actual:", style = MaterialTheme.typography.labelLarge)
                    // Extraemos solo el nombre del archivo para que no se vea la ruta fea de Android
                    Text(
                        text = if (playlist.isNotEmpty()) currentSong.split("/").last().split("%2F").last() else "Selecciona una carpeta",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Botones de control manual
            Row {
                Button(onClick = { if(playlist.isNotEmpty()) player.play(currentSong) }, enabled = playlist.isNotEmpty()) { Text("Play") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { player.pause() }, enabled = playlist.isNotEmpty()) { Text("Pause") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { player.stop() }, enabled = playlist.isNotEmpty()) { Text("Stop") }
            }
            
            Spacer(Modifier.height(32.dp))
            
            // Cuadro de ayuda para el usuario
            Surface(tonalElevation = 2.dp, shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Control por Inclinación:", style = MaterialTheme.typography.labelMedium)
                    Text("↔ Izq/Der: Anterior/Siguiente", style = MaterialTheme.typography.bodySmall)
                    Text("↕ Arriba/Abajo: Play/Pause", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
