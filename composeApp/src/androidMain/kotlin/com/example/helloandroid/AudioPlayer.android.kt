package com.example.helloandroid

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

// Clase que maneja la reproducción de audio usando la API nativa de Android (MediaPlayer)
actual class AudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    // Función para reproducir una canción a partir de su URI
    actual fun play(url: String) {
        try {
            stop() // Si ya había algo sonando, lo detenemos y limpiamos
            
            val uri = Uri.parse(url)
            mediaPlayer = MediaPlayer().apply {
                // Configuramos que este audio es de tipo MÚSICA
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                
                // ContentResolver permite abrir archivos seleccionados por el usuario (Uris de contenido)
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    // Le pasamos el "Descriptor de archivo" al MediaPlayer para que pueda leerlo
                    setDataSource(pfd.fileDescriptor)
                }
                
                // Preparamos el archivo de forma asíncrona para no bloquear la app
                prepareAsync()
                
                // Cuando el archivo esté listo, empezamos a sonar
                setOnPreparedListener { 
                    start()
                }
                
                // Si ocurre un error (archivo corrupto, etc.), lo mostramos en la consola
                setOnErrorListener { _, what, extra ->
                    Log.e("AudioPlayer", "Error MediaPlayer: $what, $extra")
                    true
                }
            }
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error al intentar reproducir: ${e.message}")
        }
    }

    // Función para pausar o reanudar
    actual fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause() // Si suena, pausamos
                } else {
                    it.start() // Si está pausado, reanudamos
                }
            }
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error en pausa: ${e.message}")
        }
    }

    // Función para detener completamente y liberar la memoria
    actual fun stop() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release() // Importante: libera los recursos del sistema
            }
            mediaPlayer = null
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error al detener: ${e.message}")
        }
    }

    // Se llama cuando el componente de Compose se destruye
    fun release() {
        stop()
    }
}

// Función especial de Compose que crea y recuerda el reproductor mientras la app esté abierta
@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val context = LocalContext.current
    val player = remember { AudioPlayer(context) }
    
    // DisposableEffect asegura que cuando cierres la app, el reproductor se apague correctamente
    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }
    return player
}
