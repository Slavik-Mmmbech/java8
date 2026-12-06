package ru.urfu.banking.exception;

public class InvalidDepositStateException extends RuntimeException {

    public InvalidDepositStateException(String message) {
        super(message);
    }
}