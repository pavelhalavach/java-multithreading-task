package org.example.logistics.reader.impl;

import org.example.logistics.reader.TextReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TextReaderImpl implements TextReader {

    private static final Path DATA_DIR = Path.of("data");

    @Override
    public List<String> readLines(String fileName) throws IOException {
        Path external = DATA_DIR.resolve(fileName);
        if (Files.exists(external)) {
            return Files.readAllLines(external, StandardCharsets.UTF_8);
        }
        try (InputStream in = TextReaderImpl.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                throw new IOException("Data file not found: " + fileName);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            return reader.lines().toList();
        }
    }
}
