package com.example.cryptotracker.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DuplicateKeyException;

import com.example.cryptotracker.model.PriceHistory;
import com.example.cryptotracker.repository.PriceHistoryRepository;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for PriceHistorySeeder. They verify empty versus populated
 * collections, valid and invalid CSV rows, duplicate suppression and the
 * correct mapping of stored historical samples.
 */
@ExtendWith(MockitoExtension.class)
class PriceHistorySeederTest {

    private static final String HEADER = "coinId,price,currency,recordedAt,source\n";

    @Mock
    private PriceHistoryRepository priceHistoryRepository;

    /**
     * Verifies that seeding is skipped when the collection already has data.
     */
    @Test
    void seedSkipsWhenCollectionIsNotEmpty() {
        when(priceHistoryRepository.count()).thenReturn(3L);
        PriceHistorySeeder seeder = seeder(HEADER + "BTC,42000,USD,2026-01-01T00:00:00,SEED\n");

        int saved = seeder.seed();

        assertThat(saved).isZero();
        verify(priceHistoryRepository, never()).save(any(PriceHistory.class));
    }

    /**
     * Verifies that valid rows are stored when the collection is empty.
     */
    @Test
    void seedStoresValidRowsWhenCollectionIsEmpty() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        when(priceHistoryRepository.save(any(PriceHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PriceHistorySeeder seeder = seeder(HEADER
                + "BTC,42000.00,USD,2026-01-01T00:00:00,SEED\n"
                + "ETH,2250.00,USD,2026-01-01T00:00:00,SEED\n");

        int saved = seeder.seed();

        assertThat(saved).isEqualTo(2);
        verify(priceHistoryRepository, times(2)).save(any(PriceHistory.class));
    }

    /**
     * Verifies that malformed rows are skipped while valid rows are stored.
     */
    @Test
    void seedSkipsInvalidRows() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        when(priceHistoryRepository.save(any(PriceHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PriceHistorySeeder seeder = seeder(HEADER
                + "BTC,not-a-number,USD,2026-01-01T00:00:00,SEED\n"
                + "ETH,2250,US,2026-01-01T00:00:00,SEED\n"
                + "SOL,98.40,USD,not-a-date,SEED\n"
                + ",12.00,USD,2026-01-01T00:00:00,SEED\n"
                + "ADA,0.52,USD\n"
                + "XRP,0.50,USD,2026-01-01T00:00:00,SEED\n");

        int saved = seeder.seed();

        assertThat(saved).isEqualTo(1);
        ArgumentCaptor<PriceHistory> captor = ArgumentCaptor.forClass(PriceHistory.class);
        verify(priceHistoryRepository).save(captor.capture());
        assertThat(captor.getValue().getCoinId()).isEqualTo("XRP");
    }

    /**
     * Verifies that duplicate coin/timestamp rows are stored only once.
     */
    @Test
    void seedPreventsDuplicateRows() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        when(priceHistoryRepository.save(any(PriceHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PriceHistorySeeder seeder = seeder(HEADER
                + "BTC,42000,USD,2026-01-01T00:00:00,SEED\n"
                + "BTC,43000,USD,2026-01-01T00:00:00,SEED\n");

        int saved = seeder.seed();

        assertThat(saved).isEqualTo(1);
        verify(priceHistoryRepository, times(1)).save(any(PriceHistory.class));
    }

    /**
     * Verifies that a header-only dataset stores nothing.
     */
    @Test
    void seedReturnsZeroForHeaderOnlyDataset() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        PriceHistorySeeder seeder = seeder(HEADER);

        assertThat(seeder.seed()).isZero();
        verify(priceHistoryRepository, never()).save(any(PriceHistory.class));
    }

    /**
     * Verifies that values are normalized and a blank source becomes SEED.
     */
    @Test
    void seedNormalizesCoinCurrencyAndSource() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        when(priceHistoryRepository.save(any(PriceHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PriceHistorySeeder seeder = seeder(HEADER + "btc,42000,usd,2026-01-01T00:00:00,\n");

        seeder.seed();

        ArgumentCaptor<PriceHistory> captor = ArgumentCaptor.forClass(PriceHistory.class);
        verify(priceHistoryRepository).save(captor.capture());
        PriceHistory stored = captor.getValue();
        assertThat(stored.getCoinId()).isEqualTo("BTC");
        assertThat(stored.getCurrency()).isEqualTo("USD");
        assertThat(stored.getSource()).isEqualTo("SEED");
        assertThat(stored.getPrice()).isEqualByComparingTo("42000");
    }

    /**
     * Verifies that a database duplicate is skipped without failing the seed.
     */
    @Test
    void seedSkipsRecordsRejectedByDatabaseIndex() {
        when(priceHistoryRepository.count()).thenReturn(0L);
        when(priceHistoryRepository.save(any(PriceHistory.class)))
                .thenThrow(new DuplicateKeyException("duplicate"))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PriceHistorySeeder seeder = seeder(HEADER
                + "BTC,42000,USD,2026-01-01T00:00:00,SEED\n"
                + "ETH,2250,USD,2026-01-01T00:00:00,SEED\n");

        assertThat(seeder.seed()).isEqualTo(1);
    }

    /**
     * Builds a seeder backed by an in-memory CSV resource.
     *
     * @param csv CSV content including the header
     * @return configured seeder
     */
    private PriceHistorySeeder seeder(String csv) {
        ByteArrayResource resource =
                new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8));
        return new PriceHistorySeeder(priceHistoryRepository, resource);
    }
}
