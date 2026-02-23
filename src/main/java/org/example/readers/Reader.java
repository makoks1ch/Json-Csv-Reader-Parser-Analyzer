package org.example.readers;

import java.io.FileNotFoundException;

public interface Reader {
    void read(String filePath) throws FileNotFoundException;
}