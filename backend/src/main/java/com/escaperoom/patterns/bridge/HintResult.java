package com.escaperoom.patterns.bridge;

public class HintResult {
    private final String deliveryMethod;
    private final String content;
    private final Long sessionId;
    private final boolean success;

    public HintResult(String deliveryMethod, String content, Long sessionId, boolean success) {
        this.deliveryMethod = deliveryMethod;
        this.content = content;
        this.sessionId = sessionId;
        this.success = success;
    }

    public String getDeliveryMethod() { return deliveryMethod; }
    public String getContent()        { return content; }
    public Long getSessionId()        { return sessionId; }
    public boolean isSuccess()        { return success; }

    @Override
    public String toString() {
        return "[" + deliveryMethod + "] Session " + sessionId + ": " + content;
    }
}
