package ru.urfu.banking.model;
import java.util.Objects;

public class StandardDeposit extends Deposit {
    private int compoundingFrequency;

    public StandardDeposit(double initialAmount, double annualRate, double termInYears, int compoundingFrequency, Client client) {
        super(initialAmount, annualRate, termInYears, client);
        if (compoundingFrequency <= 0) throw new IllegalArgumentException("Количество начислений должно быть > 0!");
        this.compoundingFrequency = compoundingFrequency;
    }

    public int getCompoundingFrequency() { return compoundingFrequency; }

    @Override
    public double calculateFinalAmount() {
        double P = getInitialAmount(); double r = getAnnualRate();
        double t = getTermInYears(); double n = this.compoundingFrequency;
        return P * Math.pow((1 + r / n), n * t);
    }

    @Override
    public String toString() {
        return "StandardDeposit{n=" + compoundingFrequency + ", base=" + super.toString() + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StandardDeposit that = (StandardDeposit) o;
        return compoundingFrequency == that.compoundingFrequency;
    }

    @Override
    public int hashCode() { return Objects.hash(super.hashCode(), compoundingFrequency); }
}