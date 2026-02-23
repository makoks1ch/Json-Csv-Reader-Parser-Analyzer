package org.example.readers;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.Dto;
import org.example.model.GroupTypeCompositeKey;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class ReaderJson implements Reader {

    public void read(String filePath) throws FileNotFoundException {

        StatisticsService statisticsService = new StatisticsService();

        ObjectMapper mapper = new ObjectMapper();
        JsonFactory factory = mapper.getFactory();
        Path path = Paths.get(filePath);

        try (InputStream inputStream = Files.newInputStream(path); JsonParser parser = factory.createParser(inputStream)) {

            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("Ожидался массив");
            }

            while (parser.nextToken() == JsonToken.START_OBJECT) {
                Dto dto = mapper.readValue(parser, Dto.class);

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

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}