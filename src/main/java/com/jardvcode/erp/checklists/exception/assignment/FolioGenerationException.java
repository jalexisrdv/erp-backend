package com.jardvcode.erp.checklists.exception.assignment;

import com.jardvcode.erp.shared.domain.DomainError;
import com.jardvcode.erp.shared.domain.DomainErrorType;

public final class FolioGenerationException extends DomainError {

    private final static String message = "No se pudo generar el folio de asignación. Por favor, intenta nuevamente.";

    public FolioGenerationException(DomainErrorType errorType) {
        super(errorType, message);
    }

    public FolioGenerationException() {
        super(message);
    }


}
