package com.schoolerp.util;

import com.schoolerp.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
public class AdmissionNumberGenerator {

    private final StudentRepository studentRepository;
    private final AtomicLong sequence = new AtomicLong(0);

    /**
     * Generates a unique admission number in format: ST-{YEAR}-{4-digit-seq}
     * e.g., ST-2024-0042
     * Thread-safe.
     */
    public synchronized String generate(int year) {
        long next = sequence.incrementAndGet();
        // also check DB in case of restart
        String candidate;
        do {
            candidate = String.format("ST-%d-%04d", year, next);
            next++;
        } while (studentRepository.findByAdmissionNumber(candidate).isPresent());

        sequence.set(next - 1);
        return candidate;
    }
}
