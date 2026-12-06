package ru.urfu.banking.model;

public record Client(String fullName, String passportNumber, ClientCategory category)
        implements Comparable<Client> {

    public Client {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ФИО клиента не может быть пустым!");
        }
        if (passportNumber == null || passportNumber.isBlank()) {
            throw new IllegalArgumentException("Паспорт не может быть пустым!");
        }
    }

    // Реализация интерфейса Comparable для встроенной сортировки (по ФИО)
    @Override
    public int compareTo(Client other) {
        return this.fullName.compareTo(other.fullName);
    }
}
