package org.sid.demoescqrsaxon.queries.repositories;

import org.sid.demoescqrsaxon.queries.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account,String> {
}
