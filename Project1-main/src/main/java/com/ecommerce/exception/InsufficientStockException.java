package com.ecommerce.exception;

/** Thrown when an order requests more units than are available in stock. */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) { super(message); }
}
