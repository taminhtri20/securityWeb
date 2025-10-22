package com.example.securityweb.form;

import lombok.Getter;

@Getter
public enum MessageCode {

    E0012("Internal Server Error"),

    E0149("Invalid username or password"),

    E0055("JWT token is expired"),

    E0056("Invalid JWT token"),

    E0057("JWT token is unsupported"),

    E0058("JWT claims string is empty"),

    E0050("JWT claims string is empty");

    private final String code;

    MessageCode(String code) {
        this.code = code;
    }

    public static MessageCode getMessageCode(String code) {
        for (MessageCode messageCode : MessageCode.values()) {
            if (messageCode.name().equalsIgnoreCase(code))
                return messageCode;
        }
        return null;
    }

    public boolean isErrorCode() {
        return name().startsWith("E");
    }

    public boolean isWarningCode() {
        return name().startsWith("W");
    }

    }
