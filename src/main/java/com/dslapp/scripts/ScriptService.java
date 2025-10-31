package com.dslapp.scripts;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ScriptService {
    private final Path scriptsDir;

    public ScriptService(Path scriptsDir) {
        this.scriptsDir = scriptsDir == null ? Path.of("scripts") : scriptsDir;
    }

    public void ensureScriptsDir() throws IOException {
        if (!Files.exists(scriptsDir)) {
            Files.createDirectories(scriptsDir);
        }
    }

    private String sanitizeName(String name) {
        if (name == null) throw new IllegalArgumentException("Script name is required");
        String trimmed = name.trim();
        if (!trimmed.matches("[A-Za-z0-9._-]+(\\.dsl)?")) {
            throw new IllegalArgumentException("Invalid script name. Use letters, numbers, dot, underscore, hyphen, and optional .dsl extension.");
        }
        if (!trimmed.endsWith(".dsl")) trimmed = trimmed + ".dsl";
        return trimmed;
    }

    private Path resolveScript(String name) {
        return scriptsDir.resolve(sanitizeName(name));
    }

    public Path createScript(String name, String content) throws IOException {
        ensureScriptsDir();
        Path file = resolveScript(name);
        if (Files.exists(file)) {
            throw new FileAlreadyExistsException("Script already exists: " + file.getFileName());
        }
        Files.writeString(file, content == null ? "" : content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        return file;
    }

    public Path editScript(String name, String content) throws IOException {
        ensureScriptsDir();
        Path file = resolveScript(name);
        if (!Files.exists(file)) {
            throw new NoSuchFileException("Script not found: " + file.getFileName());
        }
        Files.writeString(file, content == null ? "" : content, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }

    public String readScript(String name) throws IOException {
        ensureScriptsDir();
        Path file = resolveScript(name);
        if (!Files.exists(file)) {
            throw new NoSuchFileException("Script not found: " + file.getFileName());
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    public List<String> listScripts() throws IOException {
        ensureScriptsDir();
        try (Stream<Path> stream = Files.list(scriptsDir)) {
            return stream
                .filter(p -> !Files.isDirectory(p))
                .filter(p -> p.getFileName().toString().endsWith(".dsl"))
                .sorted()
                .map(p -> p.getFileName().toString())
                .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    public Path getScriptsDir() {
        return scriptsDir;
    }
}