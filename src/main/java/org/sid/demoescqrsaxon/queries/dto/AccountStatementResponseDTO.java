package org.sid.demoescqrsaxon.queries.dto;

import org.sid.demoescqrsaxon.queries.entities.Account;
import org.sid.demoescqrsaxon.queries.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(
        Account account,
        List<AccountOperation> operations
) {
}
