package com.otilm.api.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageHandlingException extends Exception implements PlatformException {

    private String queueName;
    /**
     * The message object the handler failed to process, left out of the exception's string. That message can carry
     * secrets.
     */
    private Object messageData;

    public MessageHandlingException(String message) {
        super(message);
    }

    public MessageHandlingException(String message, Throwable cause) {
        super(message, cause);
    }

    public MessageHandlingException(String queueName, Object messageData, String message) {
        this(message);
        this.queueName = queueName;
        this.messageData = messageData;
    }

    public MessageHandlingException(String queueName, Object messageData, String message, Throwable cause) {
        this(message, cause);
        this.queueName = queueName;
        this.messageData = messageData;
    }

}
