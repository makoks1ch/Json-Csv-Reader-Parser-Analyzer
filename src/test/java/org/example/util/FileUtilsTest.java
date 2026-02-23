package org.example.util;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUtilsTest {

    //Для метода getFileExtension
    @Test
    void whenFilePathIsCorrectAndFileIsCsvThanGetCsvExtension() {
        assertEquals("csv", FileUtils.getFileExtension("file.csv"));
    }

    @Test
    void whenFilePathIsCorrectAndFileIsJsonThanGetJsonExtension() {
        assertEquals("json", FileUtils.getFileExtension("file.json"));
    }

    @Test
    void whenNoExtensionThanReturnEmptyString() {
        assertEquals("", FileUtils.getFileExtension("file"));
    }

    @Test
    void whenDotIsLastCharacterThanReturnEmptyString() {
        assertEquals("", FileUtils.getFileExtension("file."));
    }

    @Test
    void whenMultipleDotsThanReturnLastExtension() {
        assertEquals("json", FileUtils.getFileExtension("file.csv.json"));
    }
    //Для метода validateAndResolvePath
    @Test
    void whenPathIsInvalidThanThrowException() {
        String invalidPath = "import org.example.model.GroupTypeCompositeKey///**()7767;";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileUtils.validateAndResolvePath(invalidPath)
        );

        assertEquals("Некорректный формат пути", exception.getMessage());
    }

    @Test
    void WhenFileDoesNotExistThanThrowException() {
        String nonExistingPath = "non_existing_file_123456.txt";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileUtils.validateAndResolvePath(nonExistingPath)
        );

        assertEquals("Файл не найден или указан неверный путь", exception.getMessage());
    }

    @Test
    void WhenFileExistsThanNotThrowException() throws IOException {
        Path tempFile = Files.createTempFile("test", ".txt");

        assertDoesNotThrow(() ->
                FileUtils.validateAndResolvePath(tempFile.toString())
        );

        Files.deleteIfExists(tempFile);
    }
    //Для метода checkIfFilepathIsEmptyOrNull
    @Test
    void whenPathIsNullThanThrowException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileUtils.checkIfFilepathIsEmptyOrNull(null)
        );

        assertEquals("Путь к файлу не может быть пустым", exception.getMessage());
    }

    @Test
    void whenPathIsEmptyThanThrowException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileUtils.checkIfFilepathIsEmptyOrNull("")
        );

        assertEquals("Путь к файлу не может быть пустым", exception.getMessage());
    }

    @Test
    void whenPathIsBlankThanThrowException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileUtils.checkIfFilepathIsEmptyOrNull("  ")
        );

        assertEquals("Путь к файлу не может быть пустым", exception.getMessage());
    }

    @Test
    void whenPathIsValidThanShouldNotThrowException() {
        assertDoesNotThrow(() ->
                FileUtils.checkIfFilepathIsEmptyOrNull("file.csv")
        );
    }
}