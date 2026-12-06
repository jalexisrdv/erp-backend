package com.jardvcode.erp.checklists.exception.assignment;

import com.jardvcode.erp.shared.domain.DomainError;
import com.jardvcode.erp.shared.domain.DomainErrorType;

public final class DailyFolioLimitExceededException extends DomainError {

    private final static String message = "Se alcanzó el límite diario de folios disponibles.";

    public DailyFolioLimitExceededException(DomainErrorType errorType) {
        super(errorType, message);
    }

    public DailyFolioLimitExceededException() {
        super(message);
    }

}
