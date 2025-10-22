package com.example.securityweb.exception;

import com.example.securityweb.form.MessageForm;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenOperationException extends RuntimeException {

    private final MessageForm messageForm;

    public ForbiddenOperationException(MessageForm messageForm) {
        super(messageForm.toString());
        this.messageForm = messageForm;
    }

    public MessageForm getMessageForm() {
        return messageForm;
    }
}