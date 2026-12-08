package com.example.cryptotracker.bootstrap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import com.example.cryptotracker.model.PriceHistory;
import com.example.cryptotracker.repository.PriceHistoryRepository;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Seeds the separate "price_history" collection from a bundled CSV dataset at
 * startup. Seeding runs only when the collection is empty, rejects malformed
 * rows, removes duplicate coin/timestamp pairs and never calls an external
 * crypto API.
 */
@Component
public class PriceHistorySeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(PriceHistorySeeder.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final int COLUMN_COUNT = 5;

    private final PriceHistoryRepository priceHistoryRepository;
    private final Resource datasetResource;

    /**
     * Creates the seeder with its repository and dataset dependencies.
     *
     * @param priceHistoryRepository historical price repository
     * @param datasetResource        bundled CSV dataset
     */
    public PriceHistorySeeder(
            PriceHistoryRepository priceHistoryRepository,
            @Value("classpath:data/price_history.csv") Resource datasetResource) {
        this.priceHistoryRepository = priceHistoryRepository;
        this.datasetResource = datasetResource;
    }

    /**
     * Runs the seed at application startup.
     *
     * @param args application arguments supplied at startup
     */
    @Override
    public void run(ApplicationArguments args) {
        seed();
    }

    /**
     * Seeds history only when the collection is empty and returns the number of
     * records stored. Exposed for direct verification in tests.
     *
     * @return count of newly stored historical samples
     */
    public int seed() {
        if (priceHistoryRepository.count() > 0) {
            LOGGER.info("Skipping price history seeding because the collection is not empty");
            return 0;
        }

        List<PriceHistory> records = readDataset();
        int saved = 0;

        for (PriceHistory record : records) {
            try {
                // The unique coin/timestamp index also protects against races.
                priceHistoryRepository.save(record);
                saved++;
            } catch (DuplicateKeyException exception) {
                LOGGER.warn(
                        "Skipping duplicate price history for coin '{}' at {}",
                        record.getCoinId(),
                        record.getRecordedAt());
            }
        }

        LOGGER.info("Seeded {} price history records", saved);
        return saved;
    }

    /**
     * Reads and validates every row of the CSV dataset.
     *
     * @return valid, de-duplicated historical samples
     */
    private List<PriceHistory> readDataset() {
        List<PriceHistory> records = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(datasetResource.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine();

            // The first non-null line is the header and is not stored.
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                PriceHistory record = parseRow(line);
                if (record == null) {
                    continue;
                }

                String key = record.getCoinId() + "|" + record.getRecordedAt();
                if (!seenKeys.add(key)) {
                    LOGGER.warn("Skipping duplicate dataset row for coin '{}'", record.getCoinId());
                    continue;
                }

                records.add(record);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read the price history dataset", exception);
        }

        return records;
    }

    /**
     * Parses one CSV row and returns {@code null} when any value is invalid.
     *
     * @param line raw CSV line
     * @return a valid historical sample or {@code null}
     */
    private PriceHistory parseRow(String line) {
        String[] columns = line.split(",", -1);
        if (columns.length != COLUMN_COUNT) {
            LOGGER.warn("Skipping malformed price history row: {}", line);
            return null;
        }

        String coinId = columns[0].trim().toUpperCase(Locale.ROOT);
        if (coinId.isEmpty()) {
            LOGGER.warn("Skipping price history row with a blank coin id: {}", line);
            return null;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(columns[1].trim());
        } catch (NumberFormatException exception) {
            LOGGER.warn("Skipping price history row with an invalid price: {}", line);
            return null;
        }
        if (price.signum() <= 0) {
            LOGGER.warn("Skipping price history row with a non-positive price: {}", line);
            return null;
        }

        String currency = columns[2].trim().toUpperCase(Locale.ROOT);
        if (!currency.matches("[A-Z]{3}")) {
            LOGGER.warn("Skipping price history row with an invalid currency: {}", line);
            return null;
        }

        LocalDateTime recordedAt;
        try {
            recordedAt = LocalDateTime.parse(columns[3].trim(), TIMESTAMP_FORMAT);
        } catch (DateTimeParseException exception) {
            LOGGER.warn("Skipping price history row with an invalid timestamp: {}", line);
            return null;
        }

        String source = columns[4].trim();
        if (source.isEmpty()) {
            source = "SEED";
        }

        return new PriceHistory(coinId, price, currency, recordedAt, source);
    }
}
