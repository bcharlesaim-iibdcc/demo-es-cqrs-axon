package org.sid.demoescqrsaxon.commands.dtos;

public record DebitAccountRequestDTO(String accountId,
                                     double amount,
                                     String currency) {
}
