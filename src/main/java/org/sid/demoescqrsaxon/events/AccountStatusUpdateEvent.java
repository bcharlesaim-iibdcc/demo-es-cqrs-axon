package org.sid.demoescqrsaxon.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.sid.demoescqrsaxon.enums.AccountStatus;

@Getter
@AllArgsConstructor
public class AccountStatusUpdateEvent {
    private String accountId;
    private AccountStatus status;
}
