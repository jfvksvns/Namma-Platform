package com.namma.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.OnInitListener
import android.widget.Toast
import java.util.*

class TTSHelper(private val context: Context) : OnInitListener {

    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private val utteranceQueue = mutableListOf<String>()

    init {
        try {
            textToSpeech = TextToSpeech(context, this)
        } catch (e: Exception) {
            Toast.makeText(context, "TTS initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            try {
                // Set Kannada language
                val result = textToSpeech?.setLanguage(Locale("kn", "IN"))
                
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Fallback to English if Kannada not available
                    textToSpeech?.setLanguage(Locale.ENGLISH)
                }
                
                // Set speech properties
                textToSpeech?.setSpeechRate(0.8f) // Slightly slower for clarity
                textToSpeech?.setPitch(1.0f)
                
                isReady = true
                
                // Process queued utterances
                synchronized(utteranceQueue) {
                    utteranceQueue.forEach { speakInternal(it) }
                    utteranceQueue.clear()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error configuring TTS: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun speak(text: String) {
        if (text.isEmpty()) return
        
        if (isReady && textToSpeech != null) {
            speakInternal(text)
        } else {
            synchronized(utteranceQueue) {
                utteranceQueue.add(text)
            }
        }
    }

    private fun speakInternal(text: String) {
        try {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_ADD, null)
        } catch (e: Exception) {
            Toast.makeText(context, "Speech failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun setSpeechRate(rate: Float) {
        try {
            textToSpeech?.setSpeechRate(rate)
        } catch (e: Exception) {
            // Silently fail
        }
    }

    fun stop() {
        try {
            textToSpeech?.stop()
        } catch (e: Exception) {
            // Silently fail
        }
    }

    fun shutdown() {
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
            isReady = false
            utteranceQueue.clear()
        } catch (e: Exception) {
            // Silently fail during shutdown
        }
    }
}
