package org.example.readers;

public class ReaderFactory {
    public static Reader createReaderByFileExtension(String fileExtension) {
        if (fileExtension.equalsIgnoreCase("csv")) {
            return new ReaderCsv();
        } else if (fileExtension.equalsIgnoreCase("json")) {
            return new ReaderJson();
        } else {
            throw new IllegalArgumentException("Программа не поддерживает такой формат файлов");
        }
    }
}