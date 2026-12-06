package com.jardvcode.erp.inventory.exception.movement;

import com.jardvcode.erp.shared.domain.DomainError;
import com.jardvcode.erp.shared.domain.DomainErrorType;

public final class AssignmentFolioNotFoundException extends DomainError {
    private static final String message = "No se encontró ninguna asignación de checklist con el folio: %d";

    public AssignmentFolioNotFoundException(DomainErrorType domainErrorType, Long folio) {
        super(domainErrorType, String.format(message, folio));
    }

}