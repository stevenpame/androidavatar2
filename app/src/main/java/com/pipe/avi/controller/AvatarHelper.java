package com.pipe.avi.controller;

import android.speech.tts.TextToSpeech;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.util.Locale;

public class AvatarHelper {

    private static final String AVATAR_URL = "https://models.readyplayer.me/699da146f005c9608f5ee8aa.glb";
    private static TextToSpeech tts;

    public static void setupAvatar(WebView webView) {
        if (tts == null) {
            tts = new TextToSpeech(webView.getContext(), status -> {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(new Locale("es", "ES"));
                }
            });
        }

        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webView.setBackgroundColor(0);

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <script type=\"module\" src=\"https://ajax.googleapis.com/ajax/libs/model-viewer/3.5.0/model-viewer.min.js\"></script>\n" +
                "    <style>\n" +
                "        html, body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: transparent; }\n" +
                "        model-viewer { width: 100%; height: 100%; --poster-color: transparent; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <model-viewer id=\"avatar\" src=\"" + AVATAR_URL + "\" \n" +
                "        interaction-prompt=\"none\" disable-zoom \n" +
                "        camera-orbit=\"0deg 75deg 0.25m\" camera-target=\"0m 1.62m 0m\" \n" +
                "        field-of-view=\"15deg\" exposure=\"1.2\" shadow-intensity=\"1\">\n" +
                "    </model-viewer>\n" +
                "    <script>\n" +
                "        const modelViewer = document.querySelector('#avatar');\n" +
                "        let isTalking = false;\n" +
                "        let frameId = null;\n" +
                "        window.setTalking = function(talking) {\n" +
                "            isTalking = talking;\n" +
                "            if (isTalking) startTalkingAnimation();\n" +
                "            else stopTalkingAnimation();\n" +
                "        }\n" +
                "        function startTalkingAnimation() {\n" +
                "            if (frameId) return;\n" +
                "            const animateMouth = () => {\n" +
                "                if (!isTalking) return;\n" +
                "                if (modelViewer.model && modelViewer.model.internals) {\n" +
                "                    const value = 0.2 + Math.random() * 0.6;\n" +
                "                    modelViewer.model.internals.runtime.primitiveInstances.forEach(inst => {\n" +
                "                    if (inst.setMorphTargetWeight) {\n" +
                "                        inst.setMorphTargetWeight('mouthOpen', value);\n" +
                "                        inst.setMorphTargetWeight('vowel_a', value);\n" +
                "                    }\n" +
                "                    });\n" +
                "                }\n" +
                "                frameId = setTimeout(() => requestAnimationFrame(animateMouth), 100);\n" +
                "            };\n" +
                "            animateMouth();\n" +
                "        }\n" +
                "        function stopTalkingAnimation() {\n" +
                "            isTalking = false;\n" +
                "            clearTimeout(frameId); frameId = null;\n" +
                "            if (modelViewer.model && modelViewer.model.internals) {\n" +
                "                modelViewer.model.internals.runtime.primitiveInstances.forEach(inst => {\n" +
                "                    if (inst.setMorphTargetWeight) {\n" +
                "                        inst.setMorphTargetWeight('mouthOpen', 0);\n" +
                "                        inst.setMorphTargetWeight('vowel_a', 0);\n" +
                "                    }\n" +
                "                });\n" +
                "            }\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        webView.loadDataWithBaseURL("https://models.readyplayer.me/", html, "text/html", "UTF-8", null);
    }

    public static void setSpeaking(WebView webView, boolean speaking) {
        webView.post(() -> webView.evaluateJavascript("if(window.setTalking) window.setTalking(" + speaking + ")", null));
    }

    public static void speak(WebView webView, String text) {
        if (tts != null && text != null && !text.isEmpty()) {
            webView.evaluateJavascript("setTalking(true)", null);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "avatar_speech");
            new Thread(() -> {
                while (tts.isSpeaking()) {
                    try { Thread.sleep(100); } catch (InterruptedException e) {}
                }
                webView.post(() -> webView.evaluateJavascript("setTalking(false)", null));
            }).start();
        }
    }
}