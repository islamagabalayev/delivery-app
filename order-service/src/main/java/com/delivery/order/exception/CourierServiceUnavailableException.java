package com.delivery.order.exception;

public class CourierServiceUnavailableException extends RuntimeException {

    public CourierServiceUnavailableException() {
        super("Courier service is not reachable, please try again later");
    }
}
