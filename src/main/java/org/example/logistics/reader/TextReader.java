package org.example.logistics.reader;

import java.io.IOException;
import java.util.List;

public interface TextReader {

    List<String> readLines(String fileName) throws IOException;
}
