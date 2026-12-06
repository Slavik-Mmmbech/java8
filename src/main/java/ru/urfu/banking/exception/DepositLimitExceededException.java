package ru.urfu.banking.exception;

public class DepositLimitExceededException extends Exception {

    public DepositLimitExceededException(String message) {
        super(message);
    }
}