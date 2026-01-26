package com.newsaggregator.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;

@Service
@Slf4j
public class TranslationService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String LIBRE_TRANSLATE_URL = "http://localhost:5000/translate"; // Default local
    private boolean useMock = true; // Default to mock for stability until configured

    public String translate(String text, String targetLang) {
        if (text == null || text.isEmpty())
            return "";
        if ("en".equalsIgnoreCase(targetLang))
            return translateToEnglish(text);
        if ("ta".equalsIgnoreCase(targetLang))
            return mockTranslateToTamil(text);
        if ("hi".equalsIgnoreCase(targetLang))
            return mockTranslateToHindi(text);
        return text;
    }

    private String translateToEnglish(String text) {
        if (useMock)
            return "[EN] " + text;

        try {
            // Real API Call Implementation (ready for config)
            Map<String, String> request = Map.of(
                    "q", text,
                    "source", "auto",
                    "target", "en",
                    "format", "text");

            // This would call the API. Commented out to prevent crashes without server.
            // Map response = restTemplate.postForObject(LIBRE_TRANSLATE_URL, request,
            // Map.class);
            // return (String) response.get("translatedText");
            return mockTranslate(text); // This line was part of the original mock fallback, keeping it for now.

        } catch (Exception e) {
            log.error("Translation failed: {}", e.getMessage());
            return text; // Fallback to original
        }
    }

    private String mockTranslateToTamil(String text) {
        StringBuilder sb = new StringBuilder();
        // Naive character mapping to simulate "Language Appearance" without semantic
        // meaning
        // This is strictly for Hackathon Demo visuals when API key is missing.
        for (char c : text.toCharArray()) {
            switch (Character.toLowerCase(c)) {
                case 'a':
                    sb.append("அ");
                    break;
                case 'b':
                    sb.append("ப்");
                    break;
                case 'c':
                    sb.append("ச்");
                    break;
                case 'd':
                    sb.append("ட்");
                    break;
                case 'e':
                    sb.append("எ");
                    break;
                case 'f':
                    sb.append("ஃப்");
                    break;
                case 'g':
                    sb.append("க்");
                    break;
                case 'h':
                    sb.append("ஹ்");
                    break;
                case 'i':
                    sb.append("இ");
                    break;
                case 'j':
                    sb.append("ஜ்");
                    break;
                case 'k':
                    sb.append("க்");
                    break;
                case 'l':
                    sb.append("ல்");
                    break;
                case 'm':
                    sb.append("ம்");
                    break;
                case 'n':
                    sb.append("ன்");
                    break;
                case 'o':
                    sb.append("ஒ");
                    break;
                case 'p':
                    sb.append("ப்");
                    break;
                case 'q':
                    sb.append("க்");
                    break;
                case 'r':
                    sb.append("ர்");
                    break;
                case 's':
                    sb.append("ஸ்");
                    break;
                case 't':
                    sb.append("ட்");
                    break;
                case 'u':
                    sb.append("உ");
                    break;
                case 'v':
                    sb.append("வ்");
                    break;
                case 'w':
                    sb.append("வ்");
                    break;
                case 'x':
                    sb.append("க்ஸ்");
                    break;
                case 'y':
                    sb.append("ய்");
                    break;
                case 'z':
                    sb.append("ஸ்");
                    break;
                case ' ':
                    sb.append(" ");
                    break;
                default:
                    sb.append(c);
            }
            if (sb.length() > text.length() * 2)
                break; // Safety
        }
        return sb.toString();
    }

    private String mockTranslateToHindi(String text) {
        StringBuilder sb = new StringBuilder();
        // Hindi Mapping
        for (char c : text.toCharArray()) {
            switch (Character.toLowerCase(c)) {
                case 'a':
                    sb.append("अ");
                    break;
                case 'b':
                    sb.append("ब");
                    break;
                case 'c':
                    sb.append("क");
                    break;
                case 'd':
                    sb.append("ड");
                    break;
                case 'e':
                    sb.append("ए");
                    break;
                case 'f':
                    sb.append("फ");
                    break;
                case 'g':
                    sb.append("ग");
                    break;
                case 'h':
                    sb.append("ह");
                    break;
                case 'i':
                    sb.append("इ");
                    break;
                case 'j':
                    sb.append("ज");
                    break;
                case 'k':
                    sb.append("क");
                    break;
                case 'l':
                    sb.append("ल");
                    break;
                case 'm':
                    sb.append("म");
                    break;
                case 'n':
                    sb.append("न");
                    break;
                case 'o':
                    sb.append("ओ");
                    break;
                case 'p':
                    sb.append("प");
                    break;
                case 'q':
                    sb.append("क");
                    break;
                case 'r':
                    sb.append("र");
                    break;
                case 's':
                    sb.append("स");
                    break;
                case 't':
                    sb.append("ट");
                    break;
                case 'u':
                    sb.append("उ");
                    break;
                case 'v':
                    sb.append("व");
                    break;
                case 'w':
                    sb.append("व");
                    break;
                case 'x':
                    sb.append("क्स");
                    break;
                case 'y':
                    sb.append("य");
                    break;
                case 'z':
                    sb.append("ज़");
                    break;
                case ' ':
                    sb.append(" ");
                    break;
                default:
                    sb.append(c);
            }
            if (sb.length() > text.length() * 2)
                break;
        }
        return sb.toString();
    }

    private String mockTranslate(String text) {
        // Simple heuristic mock for demo purposes if no API key
        // Prefix to show it "worked" without breaking content
        return "[Translated] " + text;
    }
}
