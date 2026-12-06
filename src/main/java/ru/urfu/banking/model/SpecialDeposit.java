package ru.urfu.banking.model;

import java.util.Objects;

public class SpecialDeposit extends Deposit {
    private double monthlyTopUp;

    public SpecialDeposit(double initialAmount, double annualRate, double termInYears, double monthlyTopUp, Client client) {
        super(initialAmount, annualRate, termInYears, client);
        if (monthlyTopUp < 0) throw new IllegalArgumentException("Пополнение не может быть отрицательным!");
        this.monthlyTopUp = monthlyTopUp;
    }

    public double getMonthlyTopUp() { return monthlyTopUp; }

    @Override
    public double calculateFinalAmount() {
        double P = getInitialAmount(); double r = getAnnualRate();
        double t = getTermInYears(); double n = 12;
        double principalPart = P * Math.pow((1 + r / n), n * t);
        double topUpPart = monthlyTopUp * ((Math.pow(1 + r / n, n * t) - 1) / (r / n));
        return principalPart + topUpPart;
    }

    @Override
    public String toString() {
        return "SpecialDeposit{monthlyTopUp=" + monthlyTopUp + ", base=" + super.toString() + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SpecialDeposit that = (SpecialDeposit) o;
        return Double.compare(that.monthlyTopUp, monthlyTopUp) == 0;
    }

    @Override
    public int hashCode() { return Objects.hash(super.hashCode(), monthlyTopUp); }
}