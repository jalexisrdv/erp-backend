package com.jardvcode.erp.checklists.service.assignment;

import com.jardvcode.erp.checklists.exception.assignment.DailyFolioLimitExceededException;
import com.jardvcode.erp.checklists.exception.assignment.FolioGenerationException;
import com.jardvcode.erp.checklists.repository.assignment.AssigmentRepository;
import com.jardvcode.erp.shared.domain.DomainError;
import com.jardvcode.erp.shared.domain.DomainErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.util.function.Function;

/**
 * Generates sequential daily numeric folios in the format {@code yyMMdd001} using the
 * {@code America/Mexico_City} timezone.
 * <p>
 * Daily capacity is bounded to 999 folios ({@code yyMMdd001} to {@code yyMMdd999}) via
 * {@link #DAILY_FOLIO_RANGE}; exceeding this limit throws {@link DailyFolioLimitExceededException}.
 * <p>
 * Concurrency is handled without database locks by relying on a {@code UNIQUE} database constraint
 * and optimistic retries within isolated transactions via {@link TransactionTemplate}.
 */
@Service
public class AssignmentFolioGenerator {

    private final static Logger LOG = LoggerFactory.getLogger(AssignmentFolioGenerator.class);

    private final AssigmentRepository repository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    private static final int MAX_RETRIES = 5;
    private static final long DAILY_FOLIO_RANGE = 1000L;
    private static final ZoneId ZONE_ID = ZoneId.of("America/Mexico_City");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");

    public AssignmentFolioGenerator(AssigmentRepository repository, TransactionTemplate transactionTemplate, Clock clock) {
        this.repository = repository;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    @Autowired
    public AssignmentFolioGenerator(AssigmentRepository repository, TransactionTemplate transactionTemplate) {
        this(repository, transactionTemplate, Clock.system(ZONE_ID));
    }

    public <T> T executeWithFolio(Function<Long, T> action) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return transactionTemplate.execute(status -> {
                    Long newFolio = generateNextDailyFolio();
                    return action.apply(newFolio);
                });
            } catch(DomainError e) {
                throw e;
            } catch(Exception e) {
                LOG.error("Failed to generate or save folio on attempt {}/{}", attempt, MAX_RETRIES, e);
            }
        }

        throw new FolioGenerationException(DomainErrorType.CONFLICT);
    }

    private Long generateNextDailyFolio() {
        String datePrefix = LocalDate.now(clock).format(DATE_FORMATTER);
        long baseFolio = Long.parseLong(datePrefix) * DAILY_FOLIO_RANGE;
        long startRange = baseFolio + 1L;
        long endRange = baseFolio + (DAILY_FOLIO_RANGE - 1L);

        return repository.findMaxFolioInRange(startRange, endRange)
                .map(maxFolio -> {
                    if (maxFolio >= endRange) {
                        throw new DailyFolioLimitExceededException();
                    }
                    return maxFolio + 1L;
                })
                .orElse(startRange);
    }

}

