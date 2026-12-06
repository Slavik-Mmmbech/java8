package ru.urfu.banking.model;

public enum ClientCategory {
    STANDARD(1.0, "Брелок с логотипом"),
    VIP(0.5, "Премиум-зонт"),
    PREMIUM(0.0, "Годовая подписка на сервисы");

    private final double commissionMultiplier; // Доп. поле
    private final String welcomeGift;

    ClientCategory(double commissionMultiplier, String welcomeGift) {
        this.commissionMultiplier = commissionMultiplier;
        this.welcomeGift = welcomeGift;
    }

    public double getCommissionMultiplier() { return commissionMultiplier; }
    public String getWelcomeGift() { return welcomeGift; }

    public String getClientStatusDescription() {
        return switch (this) {
            case STANDARD -> "Базовое обслуживание";
            case VIP -> "Приоритетная линия поддержки";
            case PREMIUM -> "Персональный менеджер и лаунж в аэропорту";
        };
    }
}