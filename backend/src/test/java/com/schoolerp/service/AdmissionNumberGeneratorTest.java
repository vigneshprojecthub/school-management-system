package com.schoolerp.service;

import com.schoolerp.repository.StudentRepository;
import com.schoolerp.util.AdmissionNumberGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdmissionNumberGeneratorTest {

    @Mock
    private StudentRepository studentRepository;

    private AdmissionNumberGenerator generator;

    @BeforeEach
    void setUp() {
        // No existing students
        when(studentRepository.findByAdmissionNumber(anyString())).thenReturn(Optional.empty());
        generator = new AdmissionNumberGenerator(studentRepository);
    }

    @Test
    void generate_returnsCorrectFormat() {
        String num = generator.generate(2024);
        assertNotNull(num);
        assertTrue(num.startsWith("ST-2024-"), "Should start with ST-2024-");
        assertEquals(3, num.split("-").length, "Should have 3 parts");
    }

    @Test
    void generate_incrementsSequentially() {
        String first  = generator.generate(2024);
        String second = generator.generate(2024);
        String third  = generator.generate(2024);

        int seq1 = Integer.parseInt(first.split("-")[2]);
        int seq2 = Integer.parseInt(second.split("-")[2]);
        int seq3 = Integer.parseInt(third.split("-")[2]);

        assertTrue(seq2 > seq1, "Second should be greater than first");
        assertTrue(seq3 > seq2, "Third should be greater than second");
    }

    @Test
    void generate_isThreadSafe() throws InterruptedException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        ConcurrentHashMap<String, Boolean> results = new ConcurrentHashMap<>();
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger errors = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    String num = generator.generate(2024);
                    Boolean prev = results.put(num, true);
                    if (prev != null) {
                        errors.incrementAndGet(); // duplicate detected
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(0, errors.get(), "No duplicate admission numbers should be generated");
        assertEquals(threadCount, results.size(), "All generated numbers should be unique");
    }

    @Test
    void generate_withDifferentYears_producesCorrectPrefix() {
        String y2023 = generator.generate(2023);
        String y2025 = generator.generate(2025);

        assertTrue(y2023.startsWith("ST-2023-"));
        assertTrue(y2025.startsWith("ST-2025-"));
    }
}
