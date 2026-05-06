package com.quasient.pal.examples.fraudwatch.service;

import com.quasient.pal.examples.fraudwatch.model.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses CSV files into {@link Transaction} objects.
 *
 * <p>Expected format: {@code amount,merchant,category} (header row required).
 */
public class FileImportService {

    private int importSequence = 0;

    /**
     * Parse transactions from a classpath resource.
     */
    public List<Transaction> parseResource(String resourcePath) {
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalArgumentException(
                    "Resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))) {
            return parseLines(reader);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resource", e);
        }
    }

    /**
     * Parse transactions from a file system path.
     */
    public List<Transaction> parseFile(String filePath) {
        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(filePath), StandardCharsets.UTF_8)) {
            return parseLines(reader);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    private List<Transaction> parseLines(BufferedReader reader)
            throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        String line = reader.readLine(); // skip header

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",", 3);
            if (parts.length < 3) continue;

            try {
                double amount = Double.parseDouble(parts[0].trim());
                String merchant = parts[1].trim();
                String category = parts[2].trim().toUpperCase();

                importSequence++;
                String id = String.format("IMP-%04d", importSequence);

                transactions.add(new Transaction(
                        id, amount, merchant, category,
                        System.currentTimeMillis(),
                        Transaction.Source.IMPORT));
            } catch (NumberFormatException ignored) {
                // skip malformed rows
            }
        }
        return transactions;
    }
}
