package org.example.util;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {
    public static String getFileExtension(String filePath) {
        int dotIndex = filePath.lastIndexOf(".");

        if (dotIndex >= 0) {
            return filePath.substring(dotIndex + 1);
        }

        return "";
    }

    public static void validateAndResolvePath(String filePath) {
        try {
            Path path = Paths.get(filePath);

            if (!Files.exists(path) || !Files.isRegularFile(path)) {
                throw new IllegalArgumentException("Файл не найден или указан неверный путь");
            } else {
                System.out.println("Файл найден");
            }

        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Некорректный формат пути");
        }
    }

        public static void checkIfFilepathIsEmptyOrNull(String filePath) {
            if (filePath == null || filePath.isBlank()) {
                throw new IllegalArgumentException("Путь к файлу не может быть пустым");
            }
        }
    }