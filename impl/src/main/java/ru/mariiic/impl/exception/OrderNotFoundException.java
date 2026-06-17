package ru.mariiic.impl.exception;

public class OrderNotFoundException extends NotFoundException {
    public OrderNotFoundException(String message) {
        super(message, "Order not found");
    }
}
