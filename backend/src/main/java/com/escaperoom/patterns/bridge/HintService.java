package com.escaperoom.patterns.bridge;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class HintService {

    private HintDelivery deliveryMethod;

    public HintService(@Qualifier("textHintDelivery") HintDelivery defaultDelivery) {
        this.deliveryMethod = defaultDelivery;
    }

    public void setDeliveryMethod(HintDelivery deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public HintResult sendHint(String content, Long sessionId) {
        return deliveryMethod.deliver(content, sessionId);
    }

    public String getCurrentMethod() {
        return deliveryMethod.getClass().getSimpleName();
    }
}