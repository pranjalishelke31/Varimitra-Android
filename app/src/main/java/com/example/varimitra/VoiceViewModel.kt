package com.example.varimitra

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.Locale

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    RESULT
}

class VoiceViewModel : ViewModel(), TextToSpeech.OnInitListener {

    private val _voiceState = mutableStateOf(VoiceState.IDLE)
    val voiceState: State<VoiceState> = _voiceState

    private val _recognizedText = mutableStateOf<String?>(null)
    val recognizedText: State<String?> = _recognizedText

    private val _actionFlow = MutableSharedFlow<AppAction>()
    val actionFlow: SharedFlow<AppAction> = _actionFlow

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    fun initTts(context: Context) {
        if (textToSpeech == null) {
            textToSpeech = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
        }
    }

    fun startListening(context: Context, language: String) {
        _voiceState.value = VoiceState.LISTENING
        _recognizedText.value = null

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
        }

        val langTag = if (language == "mr") "mr-IN" else "en-US"

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _voiceState.value = VoiceState.PROCESSING
            }

            override fun onError(error: Int) {
                _voiceState.value = VoiceState.IDLE
                val errorMsg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Please try again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout. Please try again."
                    else -> "Voice recognition error. Please try again."
                }
                _recognizedText.value = errorMsg
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val text = matches[0]
                    _recognizedText.value = text
                    _voiceState.value = VoiceState.RESULT
                    processSpokenText(text, language)
                } else {
                    _voiceState.value = VoiceState.IDLE
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    _recognizedText.value = matches[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _voiceState.value = VoiceState.IDLE
            _recognizedText.value = "Speech recognition unavailable"
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _voiceState.value = VoiceState.IDLE
    }

    fun processSpokenText(text: String, language: String) {
        viewModelScope.launch {
            _voiceState.value = VoiceState.PROCESSING
            val action = QwenLlmEngine.parseIntent(text, language)
            _voiceState.value = VoiceState.RESULT
            _actionFlow.emit(action)

            // Speak confirmation response
            speakActionConfirmation(action, language)
        }
    }

    fun speakActionConfirmation(action: AppAction, language: String) {
        if (!ttsReady || textToSpeech == null) return

        val locale = if (language == "mr") Locale.forLanguageTag("mr-IN") else Locale.ENGLISH
        textToSpeech?.language = locale

        val spokenMessage = when (action) {
            is AppAction.WaterNearby -> if (language == "mr") "तुमच्या जवळ तीन पाणी केंद्रे सापडली आहेत." else "Three water points were found near you."
            is AppAction.FoodNearby -> if (language == "mr") "तुमच्या जवळ अन्न छत्राचे ठिकाण सापडले आहे." else "Community food centers found near you."
            is AppAction.MedicineNearby -> if (language == "mr") "जवळचे वैद्यकीय केंद्र आणि रुग्णवाहिका उपलब्ध आहे." else "Medical camp and first aid post found near you."
            is AppAction.WomenSafetyNearby -> if (language == "mr") "महिला सुरक्षा मदत केंद्र उपलब्ध आहे." else "Women safety help desk found near you."
            is AppAction.StayNearby -> if (language == "mr") "मुक्कामासाठी धर्मशाळा आणि तंबू उपलब्ध आहेत." else "Nearby pilgrim rest shelters found."
            is AppAction.EmergencyHelp -> if (language == "mr") "आपत्कालीन मदत स्क्रीन उघडत आहे. कृपया कॉल कन्फर्म करा." else "Opening Emergency SOS screen. Please confirm alert."
            is AppAction.Routes -> if (language == "mr") "पंढरपूर वारी मार्ग नकाशा उघडत आहे." else "Opening Pandharpur Wari route map."
            is AppAction.Info -> if (language == "mr") "माहिती आणि मदत क्रमांक दाखवत आहे." else "Showing info and helpline numbers."
            else -> if (language == "mr") "मला समजले नाही, कृपया पुन्हा सांगा." else "Sorry, I couldn't understand. Please try again."
        }

        textToSpeech?.speak(spokenMessage, TextToSpeech.QUEUE_FLUSH, null, "WariMitraTTS")
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
