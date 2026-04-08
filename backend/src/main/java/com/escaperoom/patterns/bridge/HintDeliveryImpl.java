package com.escaperoom.patterns.bridge;

import org.springframework.stereotype.Component;

@Component("textHintDelivery")
class TextHintDelivery implements HintDelivery {
    @Override
    public HintResult deliver(String hintContent, Long sessionId) {
        System.out.println("[TextHintDelivery] Sending text hint to session " + sessionId + ": " + hintContent);
        return new HintResult("TEXT", hintContent, sessionId, true);
    }
}

@Component("visualHintDelivery")
class VisualHintDelivery implements HintDelivery {
    @Override
    public HintResult deliver(String hintContent, Long sessionId) {
        String visual = "[VISUAL CLUE] " + hintContent;
        System.out.println("[VisualHintDelivery] Sending visual hint to session " + sessionId);
        return new HintResult("VISUAL", visual, sessionId, true);
    }
}

@Component("audioHintDelivery")
class AudioHintDelivery implements HintDelivery {
    @Override
    public HintResult deliver(String hintContent, Long sessionId) {
        String audioRef = "AUDIO:" + hintContent.replaceAll("\\s+", "_").toLowerCase() + ".mp3";
        System.out.println("[AudioHintDelivery] Queuing audio hint for session " + sessionId + ": " + audioRef);
        return new HintResult("AUDIO", audioRef, sessionId, true);
    }
}