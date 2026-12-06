package ru.urfu.banking.model;

import ru.urfu.banking.exception.DepositLimitExceededException;
import ru.urfu.banking.exception.InvalidDepositStateException;
import java.util.Objects;

public abstract class Deposit implements Comparable<Deposit> {
    private double initialAmount;
    private double annualRate;
    private double termInYears;
    private final Client client;

    public static final double MAX_DEPOSIT_LIMIT = 10_000_000.0;

    public Deposit(double initialAmount, double annualRate, double termInYears, Client client) {
        if (initialAmount < 0) throw new IllegalArgumentException("Сумма не может быть отрицательной!");
        if (annualRate < 0) throw new IllegalArgumentException("Ставка не может быть отрицательной!");
        if (termInYears <= 0) throw new IllegalArgumentException("Срок должен быть строго больше 0!");
        if (client == null) throw new IllegalArgumentException("Клиент должен быть указан!");

        this.initialAmount = initialAmount;
        this.annualRate = annualRate;
        this.termInYears = termInYears;
        this.client = client;
    }

    public abstract double calculateFinalAmount();

    public void validateDepositLimit() throws DepositLimitExceededException {
        if (initialAmount > MAX_DEPOSIT_LIMIT) {
            throw new DepositLimitExceededException(
                    String.format("Сумма вклада %.2f превышает максимальный лимит банка %.2f!",
                            initialAmount, MAX_DEPOSIT_LIMIT)
            );
        }
    }

    public void validateStateBeforeCalculation() {
        if (annualRate > 1.0)
            throw new InvalidDepositStateException(
                    "Недопустимое состояние вклада: годовая ставка превышает 100%!"
            );
        }
    }

    public Client getClient() { return client; }
    public double getInitialAmount() { return initialAmount; }
    public double getAnnualRate() { return annualRate; }
    public double getTermInYears() { return termInYears; }

    @Override
    public int compareTo(Deposit other) {
        return Double.compare(this.calculateFinalAmount(), other.calculateFinalAmount());
    }

    @Override
    public String toString() {
        return String.format("Deposit{P=%.2f, r=%.4f, t=%.2f, client=%s}",
                initialAmount, annualRate, termInYears, client.fullName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Deposit deposit = (Deposit) o;
        return Double.compare(deposit.initialAmount, initialAmount) == 0 &&
                Double.compare(deposit.annualRate, annualRate) == 0 &&
                Double.compare(deposit.termInYears, termInYears) == 0 &&
                Objects.equals(client, deposit.client);
    }

    @Override
    public int hashCode() {
        return Objects.hash(initialAmount, annualRate, termInYears, client);
    }
}