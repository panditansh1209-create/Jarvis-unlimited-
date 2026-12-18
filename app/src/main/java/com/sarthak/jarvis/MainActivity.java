
package com.sarthak.jarvis;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView status;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(10, 12, 20));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(34);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("नमस्ते! मैं आपका JARVIS हूँ।");
        status.setTextSize(18);
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(10, 35, 10, 35);

        Button listen = new Button(this);
        listen.setText("🎙️  TALK TO JARVIS");

        Button greet = new Button(this);
        greet.setText("JARVIS START");

        layout.addView(title);
        layout.addView(status);
        layout.addView(listen);
        layout.addView(greet);

        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int language = tts.setLanguage(
                    new Locale("hi", "IN")
                );

                ttsReady = language != TextToSpeech.LANG_MISSING_DATA
                    && language != TextToSpeech.LANG_NOT_SUPPORTED;

                tts.setSpeechRate(0.90f);
            }
        });

        greet.setOnClickListener(v ->
            speak("नमस्ते! JARVIS सिस्टम तैयार है। बताइए, मैं आपकी क्या सहायता करूँ?")
        );

        listen.setOnClickListener(v -> startListening());
    }

    private void speak(String message) {
        status.setText(message);

        if (ttsReady) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
        }
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 101
            );
            return;
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("आपके फोन में Speech Recognition उपलब्ध नहीं है।");
            return;
        }

        if (recognizer != null) {
            recognizer.destroy();
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                status.setText("सुन रहा हूँ...");
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches =
                    results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    );

                if (matches != null && !matches.isEmpty()) {
                    handleCommand(matches.get(0).toLowerCase());
                } else {
                    speak("मुझे आपकी आवाज समझ नहीं आई।");
                }
            }

            @Override
            public void onError(int error) {
                status.setText("आवाज नहीं मिली। दोबारा प्रयास करें।");
            }

            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rms) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });

        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "hi-IN"
        );

        recognizer.startListening(intent);
    }

    private void handleCommand(String command) {
        status.setText("आपने कहा: " + command);

        if (command.contains("समय") || command.contains("टाइम")) {
            String time = new SimpleDateFormat(
                "hh:mm a", Locale.getDefault()
            ).format(new Date());

            speak("अभी समय है " + time);
        }

        else if (command.contains("तारीख") || command.contains("दिनांक")) {
            String date = new SimpleDateFormat(
                "dd MMMM yyyy", new Locale("hi", "IN")
            ).format(new Date());

            speak("आज की तारीख है " + date);
        }

        else if (command.contains("नमस्ते") ||
                 command.contains("हेलो")) {
            speak("नमस्ते! मैं आपकी सहायता के लिए तैयार हूँ।");
        }

        else if (command.contains("तुम्हारा नाम")) {
            speak("मेरा नाम JARVIS है।");
        }

        else if (command.contains("कैसे हो")) {
            speak("मैं बिल्कुल तैयार हूँ। बताइए क्या करना है?");
        }

        else if (command.contains("धन्यवाद")) {
            speak("आपका स्वागत है।");
        }

        else {
            speak("यह कमांड अभी मेरे पास उपलब्ध नहीं है।");
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == 101 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        } else {
            speak("माइक्रोफोन की अनुमति जरूरी है।");
        }
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) {
            recognizer.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}
