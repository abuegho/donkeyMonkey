package com.donkeymonkey.haki;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public final class Speaker {
    private TextToSpeech tts;
    private boolean ready;

    public Speaker(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status != TextToSpeech.SUCCESS) return;
                int result = tts.setLanguage(Locale.US);
                ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    public boolean ready() { return ready; }

    public void speak(String text, float rate) {
        if (!ready || text == null) return;
        tts.setSpeechRate(rate);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "haki");
    }

    public void stop() {
        if (tts != null) tts.stop();
    }
}
