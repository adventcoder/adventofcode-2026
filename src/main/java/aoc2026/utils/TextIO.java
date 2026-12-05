package aoc2026.utils;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.stream.Collectors;

public class TextIO {
    public static String readResource(Class<?> root, String path, Charset cs) throws IOException {
        try (InputStream in = root.getResourceAsStream(path)) {
            if (in == null)
                throw new FileNotFoundException("resource not found: " + path);
            return read(in, cs);
        }
    }

    public static String read(InputStream in, Charset cs) throws IOException {
        return new BufferedReader(new InputStreamReader(in, cs))
            .lines()
            .collect(Collectors.joining("\n"));
    }
}
