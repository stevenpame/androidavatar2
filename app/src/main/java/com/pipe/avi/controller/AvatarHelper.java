package com.pipe.avi.controller;

import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class AvatarHelper {

    private static final String AVATAR_URL = "https://models.readyplayer.me/699da146f005c9608f5ee8aa.glb";

    public static void setupAvatar(WebView webView) {
        // Desactivar interacciones táctiles desde Android
        webView.setOnTouchListener((v, event) -> true);
        webView.setClickable(false);
        webView.setFocusable(false);

        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);

        webView.setBackgroundColor(0); // Transparente

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <script type=\"module\" src=\"https://ajax.googleapis.com/ajax/libs/model-viewer/3.5.0/model-viewer.min.js\"></script>\n" +
                "    <style>\n" +
                "        html, body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: transparent; }\n" +
                "        model-viewer {\n" +
                "            width: 100%;\n" +
                "            height: 100%;\n" +
                "            --poster-color: transparent;\n" +
                "            pointer-events: none; /* Desactivar clics en CSS */\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <model-viewer \n" +
                "        id=\"avatar\"\n" +
                "        src=\"" + AVATAR_URL + "\" \n" +
                "        interaction-prompt=\"none\"\n" +
                "        disable-zoom \n" +
                "        camera-orbit=\"0deg 75deg 0.8m\"\n" +
                "        camera-target=\"0m 1.6m 0m\"\n" +
                "        field-of-view=\"35deg\"\n" +
                "        min-camera-orbit=\"auto auto 0.8m\"\n" +
                "        max-camera-orbit=\"auto auto 0.8m\"\n" +
                "        min-field-of-view=\"35deg\"\n" +
                "        max-field-of-view=\"35deg\"\n" +
                "        exposure=\"1.2\"\n" +
                "        shadow-intensity=\"1\">\n" +
                "    </model-viewer>\n" +
                "\n" +
                "    <script>\n" +
                "        const modelViewer = document.querySelector('#avatar');\n" +
                "        let isTalking = false;\n" +
                "        let frameId = null;\n" +
                "\n" +
                "        function setTalking(talking) {\n" +
                "            isTalking = (talking === 'true' || talking === true);\n" +
                "            if (isTalking) {\n" +
                "                startTalkingAnimation();\n" +
                "            } else {\n" +
                "                stopTalkingAnimation();\n" +
                "            }\n" +
                "        }\n" +
                "\n" +
                "        function startTalkingAnimation() {\n" +
                "            if (frameId) return;\n" +
                "            const animateMouth = () => {\n" +
                "                if (!isTalking) return;\n" +
                "                if (modelViewer.model) {\n" +
                "                    const mouthTargets = [15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25]; \n" +
                "                    mouthTargets.forEach(idx => {\n" +
                "                        if (typeof modelViewer.setInfluence === 'function') {\n" +
                "                            modelViewer.setInfluence(idx, Math.random() * 0.7);\n" +
                "                        }\n" +
                "                    });\n" +
                "                }\n" +
                "                frameId = setTimeout(() => {\n" +
                "                    requestAnimationFrame(animateMouth);\n" +
                "                }, 80);\n" +
                "            };\n" +
                "            animateMouth();\n" +
                "        }\n" +
                "\n" +
                "        function stopTalkingAnimation() {\n" +
                "            isTalking = false;\n" +
                "            clearTimeout(frameId);\n" +
                "            frameId = null;\n" +
                "            const mouthTargets = [15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25];\n" +
                "            mouthTargets.forEach(idx => {\n" +
                "                if (typeof modelViewer.setInfluence === 'function') {\n" +
                "                    modelViewer.setInfluence(idx, 0);\n" +
                "                }\n" +
                "            });\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        webView.loadDataWithBaseURL("https://models.readyplayer.me/", html, "text/html", "UTF-8", null);
    }

    public static void setSpeaking(WebView webView, boolean speaking) {
        webView.post(() -> webView.evaluateJavascript("setTalking(" + speaking + ")", null));
    }
}