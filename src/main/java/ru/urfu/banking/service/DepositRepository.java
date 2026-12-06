package ru.urfu.banking.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import ru.urfu.banking.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class DepositRepository {

    private final Path filePath;

    // Заголовки CSV-файла
    private static final String[] HEADERS = {
            "type", "initialAmount", "annualRate", "termInYears",
            "clientFullName", "clientPassport", "clientCategory", "extraParam"
    };

    public DepositRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    // ЧТЕНИЕ: загрузка вкладов из файла при старте
    public List<Deposit> loadAll() {
        List<Deposit> deposits = new ArrayList<>();

        // Если файла ещё нет — возврат пустого список
        if (!Files.exists(filePath)) {
            System.out.println("Файл хранилища не найден. Будет создан новый.");
            return deposits;
        }

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader(HEADERS)
                     .setSkipHeaderRecord(true)
                     .build())) {

            for (CSVRecord record : parser) {
                Deposit deposit = parseRecord(record);
                if (deposit != null) {
                    deposits.add(deposit);
                }
            }
            System.out.println("Загружено вкладов из файла: " + deposits.size());
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }

        return deposits;
    }

    // ЗАПИСЬ: сохранение всех вкладов в файл
    public void saveAll(List<Deposit> deposits) {
        try (Writer writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .builder()
                     .setHeader(HEADERS)
                     .build())) {

            for (Deposit deposit : deposits) {
                printer.printRecord(toRecord(deposit));
            }
            System.out.println("💾 Сохранено вкладов в файл: " + deposits.size());
        } catch (IOException e) {
            System.err.println("❌ Ошибка записи в файл: " + e.getMessage());
        }
    }

    // 🔧 Преобразование строки CSV в объект Deposit (с учётом полиморфизма)
    private Deposit parseRecord(CSVRecord record) {
        String type = record.get("type");
        double initialAmount = Double.parseDouble(record.get("initialAmount"));
        double annualRate = Double.parseDouble(record.get("annualRate"));
        double termInYears = Double.parseDouble(record.get("termInYears"));

        String fullName = record.get("clientFullName");
        String passport = record.get("clientPassport");
        ClientCategory category = ClientCategory.valueOf(record.get("clientCategory"));
        Client client = new Client(fullName, passport, category);

        double extraParam = Double.parseDouble(record.get("extraParam"));

        // Создание нужного подкласса (полиморфизм при десериализации)
        return switch (type) {
            case "STANDARD" -> new StandardDeposit(initialAmount, annualRate, termInYears,
                    (int) extraParam, client);
            case "SPECIAL" -> new SpecialDeposit(initialAmount, annualRate, termInYears,
                    extraParam, client);
            default -> {
                System.err.println("⚠️ Неизвестный тип вклада: " + type);
                yield null;
            }
        };
    }

    // 🔧 Преобразование объекта Deposit в массив значений для CSV
    private Object[] toRecord(Deposit deposit) {
        Client client = deposit.getClient();
        String type;
        double extraParam;

        if (deposit instanceof StandardDeposit sd) {
            type = "STANDARD";
            extraParam = sd.getCompoundingFrequency();
        } else if (deposit instanceof SpecialDeposit sp) {
            type = "SPECIAL";
            extraParam = sp.getMonthlyTopUp();
        } else {
            throw new IllegalArgumentException("Неизвестный тип вклада для сохранения");
        }

        return new Object[]{
                type,
                deposit.getInitialAmount(),
                deposit.getAnnualRate(),
                deposit.getTermInYears(),
                client.fullName(),
                client.passportNumber(),
                client.category().name(),
                extraParam
        };
    }
}