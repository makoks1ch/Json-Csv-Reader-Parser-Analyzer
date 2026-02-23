package org.example;

import org.example.readers.Reader;
import org.example.readers.ReaderFactory;
import org.example.util.FileUtils;

import java.util.*;

public class Main {

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Введите действие, которое хотите выполнить: \n1 - Указать путь к файлу, и вывести статистику \n2 - Завершить работу программы");
            int action = scanner.nextInt();

            scanner.nextLine();
            switch (action) {
                case 1:
                    System.out.println("Введите путь к файлу:");
                    String filePath = scanner.nextLine();

                    try {
                        FileUtils.validateAndResolvePath(filePath);

                        FileUtils.checkIfFilepathIsEmptyOrNull(filePath);

                        String extension = FileUtils.getFileExtension(filePath);

                        Reader reader = ReaderFactory.createReaderByFileExtension(extension);

                        reader.read(filePath);

                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;
                case 2:
                    running = false;
            }
        }
    }
}