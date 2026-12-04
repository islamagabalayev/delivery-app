package com.delivery.order.exception;

public class NoCourierAvailableException extends RuntimeException {

    public NoCourierAvailableException() {
        super("No courier is available right now, the order was rejected");
    }
}
