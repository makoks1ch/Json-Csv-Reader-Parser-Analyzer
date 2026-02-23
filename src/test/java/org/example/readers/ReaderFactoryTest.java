package org.example.readers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReaderFactoryTest {

    @Test
    void whenGetCsvExtensionThanCreateReaderCsv() {
        Reader reader = ReaderFactory.createReaderByFileExtension("csv");
        assertInstanceOf(ReaderCsv.class, reader);
    }

    @Test
    void whenGetJsonExtensionThanCreateReaderJson() {
        Reader reader = ReaderFactory.createReaderByFileExtension("json");
        assertInstanceOf(ReaderJson.class, reader);
    }

    @Test
    void whenGetIncorrectOrUnsupportedExtensionThanThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ReaderFactory.createReaderByFileExtension("xml")
        );
        assertEquals("Программа не поддерживает такой формат файлов", exception.getMessage());
    }

    @Test
    void whenExtensionIsUpperCaseThanCreateReader() {
        Reader reader = ReaderFactory.createReaderByFileExtension("CSV");

        assertInstanceOf(ReaderCsv.class, reader);
    }
}