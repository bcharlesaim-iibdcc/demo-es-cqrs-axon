package org.sid.demoescqrsaxon.commands.dtos;

import org.sid.demoescqrsaxon.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(
        String accountId,
        AccountStatus status
) {
}
