package org.sid.demoescqrsaxon.queries.handlers;

import org.axonframework.queryhandling.QueryHandler;
import org.sid.demoescqrsaxon.queries.dto.AccountStatementResponseDTO;
import org.sid.demoescqrsaxon.queries.entities.Account;
import org.sid.demoescqrsaxon.queries.entities.AccountOperation;
import org.sid.demoescqrsaxon.queries.queries.GetAccountStatementQuery;
import org.sid.demoescqrsaxon.queries.queries.GetAllAccountsQuery;
import org.sid.demoescqrsaxon.queries.queries.WatchEventQuery;
import org.sid.demoescqrsaxon.queries.repositories.AccountOperationRepository;
import org.sid.demoescqrsaxon.queries.repositories.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountQueryHandler {

    private AccountRepository accountRepository;
    private AccountOperationRepository accountOperationRepository;

    public AccountQueryHandler(AccountRepository accountRepository, AccountOperationRepository accountOperationRepository) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }
    @QueryHandler
    public AccountStatementResponseDTO on(GetAccountStatementQuery query){
        Account account  =accountRepository.findById(query.getAccountId()).orElseThrow(()->new RuntimeException("compte introuvable"));

List<AccountOperation> operations=accountOperationRepository.findByAccountId(query.getAccountId());

return new AccountStatementResponseDTO(account,operations);
    }

    @QueryHandler
    public AccountOperation on(WatchEventQuery query) {
        return AccountOperation.builder().build();
    }
}
