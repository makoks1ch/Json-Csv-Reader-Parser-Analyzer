package org.example.readers;

import org.example.model.Dto;
import org.example.model.GroupTypeCompositeKey;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

class StatisticsService {

    Long MIN = Long.MAX_VALUE;
    Long MAX = Long.MIN_VALUE;

    Map<String, BigDecimal> summaryWeightByGroup = new HashMap<>();

    Map<GroupTypeCompositeKey, Long> duplicateByCount = new HashMap<>();
    Map<String, Path> tempFiles = new HashMap<>();
    Map<String, BufferedWriter> writers = new HashMap<>();

    void sumWeightOfObjectsInEachGroup(String group, Long weight) {
        if (!summaryWeightByGroup.containsKey(group)) {
            summaryWeightByGroup.put(group, BigDecimal.valueOf(weight));
        } else {
            summaryWeightByGroup.merge(group, BigDecimal.valueOf(weight), BigDecimal::add);
        }
    }

    void showMinAndMaxObjectWeightInFile(Long weight) {
        if (weight > MAX) {
            MAX = weight;
        }

        if (weight < MIN) {
            MIN = weight;
        }
    }

    void writeTypeToTempFile(Dto dto) throws IOException {

        String group = dto.getGroup();

        // если группа впервые встретилась
        if (!tempFiles.containsKey(group)) {

            Path tempFile = Files.createTempFile("group_" + group + "_", ".tmp");
            tempFiles.put(group, tempFile);

            BufferedWriter writer = Files.newBufferedWriter(tempFile);
            writers.put(group, writer);
        }

        BufferedWriter writer = writers.get(group);

        // внутри одной группы нам нужен только type
        writer.write(dto.getType());
        writer.newLine();
    }

    void processTempFilesForDuplicates() throws IOException {

        for (Map.Entry<String, Path> entry : tempFiles.entrySet()) {

            String group = entry.getKey();
            Path tempFile = entry.getValue();

            Map<String, Long> localCount = new HashMap<>();

            try (BufferedReader reader = Files.newBufferedReader(tempFile)) {

                String type;

                while ((type = reader.readLine()) != null) {
                    localCount.merge(type, 1L, Long::sum);
                }
            }

            // сохраняем только дубликаты
            for (Map.Entry<String, Long> entry2 : localCount.entrySet()) {

                if (entry2.getValue() > 1) {
                    GroupTypeCompositeKey key = new GroupTypeCompositeKey(group, entry2.getKey());

                    duplicateByCount.put(key, entry2.getValue());
                }
            }
        }
    }

    void closeAllWriters() {
        for (BufferedWriter writer : writers.values()) {
            try {
                writer.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    void deleteTempFiles() throws IOException {
        for (Path temp : tempFiles.values()) {
            Files.deleteIfExists(temp);
        }
    }
}