package com.nikhila.bankassistant.ingestion;

import java.util.ArrayList;
import java.util.List;

public class Chunker {

    public record Chunk(String docId, String docTitle, String section, String content) {}

    private static final int MAX_CHARS = 1500;

    public List<Chunk> chunk(String docId, String markdown) {
        List<Chunk> chunks = new ArrayList<>();
        if (markdown == null || markdown.isBlank()) {
            return chunks;
        }

        String title = docId;
        String section = "Overview";
        StringBuilder body = new StringBuilder();

        for (String line : markdown.split("\\R")) {
            if (line.startsWith("# ")) {
                title = line.substring(2).trim();
            } else if (line.startsWith("## ")) {
                flush(chunks, docId, title, section, body);
                section = line.substring(3).trim();
            } else {
                body.append(line).append("\n");
            }
        }
        flush(chunks, docId, title, section, body);
        return chunks;
    }

    private void flush(List<Chunk> chunks, String docId, String title,
                       String section, StringBuilder body) {
        String text = body.toString().trim();
        body.setLength(0);
        if (text.isEmpty()) {
            return;
        }
        for (String part : splitLong(text)) {
            chunks.add(new Chunk(docId, title, section, part));
        }
    }

    private List<String> splitLong(String text) {
        if (text.length() <= MAX_CHARS) {
            return List.of(text);
        }
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String paragraph : text.split("\\n\\s*\\n")) {
            if (current.length() > 0 && current.length() + paragraph.length() > MAX_CHARS) {
                parts.add(current.toString().trim());
                current.setLength(0);
            }
            current.append(paragraph).append("\n\n");
        }
        if (current.length() > 0) {
            parts.add(current.toString().trim());
        }
        return parts;
    }
}


