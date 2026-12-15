package com.guilherme.botoesdevoz;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private boolean ready = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 32, 28, 32);
        root.setBackgroundColor(Color.rgb(12, 16, 30));

        TextView title = new TextView(this);
        title.setText("BOTÕES DE VOZ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(this);
        subtitle.setText("Toque em um nome para ouvir");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subParams.setMargins(0, 12, 0, 34);
        root.addView(subtitle, subParams);

        addVoiceButton(root, "elloá Almeida", "elloá Almeida", Color.rgb(90, 75, 220));
        addVoiceButton(root, "Joyce Almeida", "Joyce Almeida", Color.rgb(0, 145, 125));
        addVoiceButton(root, "Valentina Almeida", "Valentina Almeida", Color.rgb(210, 85, 130));
        addVoiceButton(root, "Valentina quatro olho", "Valentina quatro olho", Color.rgb(230, 135, 45));
        addVoiceButton(root, "valentina é burra", "valentina é burra", Color.rgb(190, 65, 65));

        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("pt", "BR"));
                ready = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED;
                tts.setSpeechRate(0.92f);
                tts.setPitch(0.88f);

                // Prefere uma voz masculina em português do Brasil, se instalada.
                if (ready) {
                    Set<Voice> voices = tts.getVoices();
                    if (voices != null) {
                        for (Voice voice : voices) {
                            String voiceName = voice.getName().toLowerCase(Locale.ROOT);
                            Locale voiceLocale = voice.getLocale();
                            if (voiceLocale != null &&
                                    "pt".equals(voiceLocale.getLanguage()) &&
                                    "BR".equals(voiceLocale.getCountry()) &&
                                    (voiceName.contains("male") ||
                                     voiceName.contains("masculino") ||
                                     voiceName.contains("homem"))) {
                                tts.setVoice(voice);
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private void addVoiceButton(LinearLayout root, String label, String phrase, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(20);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 76);
        params.setMargins(0, 10, 0, 10);
        root.addView(button, params);
        button.setOnClickListener(v -> {
            if (ready && tts != null) {
                tts.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "voice_" + phrase);
            } else {
                android.widget.Toast.makeText(this,
                    "A voz em português não está disponível neste aparelho.",
                    android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
