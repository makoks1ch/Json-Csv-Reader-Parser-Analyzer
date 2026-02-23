package org.example.readers;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import org.example.model.Dto;
import org.example.model.GroupTypeCompositeKey;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class ReaderCsv implements Reader {

    public void read(String filePath) {

        StatisticsService statisticsService = new StatisticsService();

        CSVParser parser = new CSVParserBuilder().withSeparator(',').withIgnoreQuotations(false).build();
        try (BufferedReader bufferedReader = Files.newBufferedReader(Paths.get(filePath));
             CSVReader reader = new CSVReaderBuilder(bufferedReader).withCSVParser(parser).withSkipLines(1).build()
        ) {

            String[] row;

            while ((row = reader.readNext()) != null) {

                String group = row[0];
                String type = row[1];
                long number = Long.parseLong(row[2]);
                long weight = Long.parseLong(row[3]);

                Dto dto = new Dto(group, type, number, weight);

                statisticsService.sumWeightOfObjectsInEachGroup(dto.getGroup(), dto.getWeight());
                statisticsService.showMinAndMaxObjectWeightInFile(dto.getWeight());

                statisticsService.writeTypeToTempFile(dto);
            }
            statisticsService.closeAllWriters();
            statisticsService.processTempFilesForDuplicates();

            // Выводим дубликаты
            System.out.println("\nСписок всех дубликатов, и количество раз, сколько каждый из них встречается:");
            for (Map.Entry<GroupTypeCompositeKey, Long> entry : statisticsService.duplicateByCount.entrySet()) {
                System.out.println("Group: " + entry.getKey().group() + ", Type: " + entry.getKey().type() + ", Сколько раз этот дубликат повторился: " + entry.getValue());
            }
            statisticsService.deleteTempFiles();

            // Суммарный вес по группам
            System.out.println("\nСуммарный вес объектов в каждой группе:");
            for (Map.Entry<String, BigDecimal> entry : statisticsService.summaryWeightByGroup.entrySet()) {
                System.out.println("Group: " + entry.getKey() + ", Weight: " + entry.getValue());
            }

            // Минимальный и максимальный вес в файле
            System.out.println("\nМаксимальный и минимальный веса объектов в файле:");
            System.out.println("Максимальный: " + statisticsService.MAX + ", минимальный: " + statisticsService.MIN + "\n");

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException(e);
        }
    }
}