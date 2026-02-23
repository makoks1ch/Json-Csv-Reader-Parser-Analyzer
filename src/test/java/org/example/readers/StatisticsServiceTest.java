package org.example.readers;

import org.example.model.Dto;
import org.example.model.GroupTypeCompositeKey;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsServiceTest {

    private final StatisticsService statisticsService = new StatisticsService();

    @AfterEach
    void closeAllStreams() throws IOException {
        statisticsService.closeAllWriters();
        statisticsService.deleteTempFiles();
    }

    @Test
    void shouldSumWeightByGroup() {
        StatisticsService statisticsService = new StatisticsService();

        StatisticsServiceTest.this.statisticsService.sumWeightOfObjectsInEachGroup("A", 10L);
        StatisticsServiceTest.this.statisticsService.sumWeightOfObjectsInEachGroup("A", 20L);
        StatisticsServiceTest.this.statisticsService.sumWeightOfObjectsInEachGroup("B", 5L);

        assertEquals(new BigDecimal("30"), StatisticsServiceTest.this.statisticsService.summaryWeightByGroup.get("A"));
        assertEquals(new BigDecimal("5"), StatisticsServiceTest.this.statisticsService.summaryWeightByGroup.get("B"));
    }

    @Test
    void shouldCalculateMinAndMaxCorrectly() {
        StatisticsService statisticsService = new StatisticsService();

        StatisticsServiceTest.this.statisticsService.showMinAndMaxObjectWeightInFile(10L);
        StatisticsServiceTest.this.statisticsService.showMinAndMaxObjectWeightInFile(30L);
        StatisticsServiceTest.this.statisticsService.showMinAndMaxObjectWeightInFile(50L);
        StatisticsServiceTest.this.statisticsService.showMinAndMaxObjectWeightInFile(70L);
        StatisticsServiceTest.this.statisticsService.showMinAndMaxObjectWeightInFile(100L);

        assertEquals(10L, StatisticsServiceTest.this.statisticsService.MIN);
        assertEquals(100L, StatisticsServiceTest.this.statisticsService.MAX);
    }

    @Test
    void whenWriteTypeToTempFileThanCreateFileForNewGroup() throws IOException {

        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 1, 10));
        statisticsService.closeAllWriters();

        assertTrue(statisticsService.tempFiles.containsKey("A"));

        Path file = statisticsService.tempFiles.get("A");
        assertTrue(Files.exists(file));

        String fileAsString = Files.readString(file);
        assertTrue(fileAsString.contains("TYPE1"));
    }

    @Test
    void whenWriteTypeToTempFileThanAppendToSameFileForSameGroup() throws IOException {

        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 1, 10));
        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE2", 2, 20));
        statisticsService.closeAllWriters();

        Path file = statisticsService.tempFiles.get("A");
        String fileAsString = Files.readString(file);

        assertTrue(fileAsString.contains("TYPE1"));
        assertTrue(fileAsString.contains("TYPE2"));
    }

    @Test
    void whenWriteTypeToTempFileThanCreateDifferentFilesForDifferentGroups() throws IOException {

        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 1, 10));
        statisticsService.writeTypeToTempFile(new Dto("B", "TYPE1", 2, 20));
        statisticsService.closeAllWriters();

        assertNotEquals(statisticsService.tempFiles.get("A"), statisticsService.tempFiles.get("B"));
    }

    @Test
    void whenProcessTempFilesForDuplicatesThanOnlyDetectedMustBeAdded() throws IOException {

        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 1, 10));
        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 2, 20));
        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE2", 3, 30));

        statisticsService.closeAllWriters();
        statisticsService.processTempFilesForDuplicates();

        GroupTypeCompositeKey duplicateKey = new GroupTypeCompositeKey("A", "TYPE1");

        assertTrue(statisticsService.duplicateByCount.containsKey(duplicateKey));
        assertEquals(2L, statisticsService.duplicateByCount.get(duplicateKey));

        GroupTypeCompositeKey uniqueKey = new GroupTypeCompositeKey("A", "TYPE2");

        assertFalse(statisticsService.duplicateByCount.containsKey(uniqueKey));
    }

    @Test
    void whenProcessDeleteTempFilesThanTempFilesMustBERemoved() throws IOException {

        statisticsService.writeTypeToTempFile(new Dto("A", "TYPE1", 1, 10));
        statisticsService.closeAllWriters();

        Path file = statisticsService.tempFiles.get("A");
        assertTrue(Files.exists(file));

        statisticsService.deleteTempFiles();

        assertFalse(Files.exists(file));
    }
}