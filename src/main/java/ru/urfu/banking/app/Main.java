package ru.urfu.banking.app;

import ru.urfu.banking.model.*;
import ru.urfu.banking.service.DepositRepository;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация работы с постоянным хранилищем (CSV) ===\n");

        // 1. Создание репозитория (указывается имя файла)
        DepositRepository repository = new DepositRepository("deposits.csv");

        // 2. ЧТЕНИЕ ПРИ ЗАПУСКЕ: загрузка ранее сохранённых вкладов
        List<Deposit> deposits = new ArrayList<>(repository.loadAll());

        // Если хранилище было пустым — добавляются стартовые данные
        if (deposits.isEmpty()) {
            System.out.println(" Инициализация стартовых данных...");
            Client clientA = new Client("Иванов Иван", "4500 123456", ClientCategory.STANDARD);
            Client clientB = new Client("Петров Петр", "4500 654321", ClientCategory.PREMIUM);

            deposits.add(new StandardDeposit(100_000, 0.05, 2, 12, clientA));
            deposits.add(new SpecialDeposit(200_000, 0.07, 3, 5000, clientB));
        }

        // 3. Демонстрация того, что сейчас в "памяти" программы
        System.out.println("\n--- Текущие вклады в программе ---");
        for (Deposit d : deposits) {
            System.out.printf("%s => %.2f руб.\n", d, d.calculateFinalAmount());
        }

        // 4. Добавление нового вклада (изменение данных)
        System.out.println("\n Добавляем новый вклад...");
        Client clientC = new Client("Сидоров Сидор", "4500 999999", ClientCategory.VIP);
        deposits.add(new StandardDeposit(500_000, 0.08, 5, 4, clientC));

        // 5. запись перед завершением: сохранение всего в файл
        repository.saveAll(deposits);

        System.out.println("\n Программа завершена. Перезапустите — данные восстановятся из файла.");
    }
}