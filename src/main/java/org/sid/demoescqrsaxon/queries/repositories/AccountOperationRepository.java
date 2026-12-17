package org.sid.demoescqrsaxon.queries.repositories;

import org.sid.demoescqrsaxon.queries.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation,Long> {
    List<AccountOperation> findByAccountId(String accountId);
}
