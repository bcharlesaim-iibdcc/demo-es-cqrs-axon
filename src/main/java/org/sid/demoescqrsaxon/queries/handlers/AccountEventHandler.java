package org.sid.demoescqrsaxon.queries.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.sid.demoescqrsaxon.enums.AccountStatus;
import org.sid.demoescqrsaxon.enums.OperationType;
import org.sid.demoescqrsaxon.events.*;
import org.sid.demoescqrsaxon.queries.entities.Account;
import org.sid.demoescqrsaxon.queries.entities.AccountOperation;
import org.sid.demoescqrsaxon.queries.queries.WatchEventQuery;
import org.sid.demoescqrsaxon.queries.repositories.AccountOperationRepository;
import org.sid.demoescqrsaxon.queries.repositories.AccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Component
@Slf4j
public class AccountEventHandler {
    private AccountRepository accountRepository;
    private AccountOperationRepository accountOperationRepository;
    private QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository, AccountOperationRepository accountOperationRepository, QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }
@EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> eventMessage){
        log.info("========== Query Side AccountCreatedEvent Received===========");
        Account account= Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .createDat(Date.from(eventMessage.getTimestamp()))
                .currency(event.getCurrency())
                .status(event.getStatus())
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountStatusUpdateEvent event){
        log.info("========== Query Side AccountStatusUpdateEvent Received===========");
        Account account=accountRepository.findById(event.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));
    account.setStatus(event.getStatus());
    accountRepository.save(account);
    }
@EventHandler
@Transactional
    public void on(AccountCreditedEvent event, EventMessage<?> eventMessage){
    log.info("========== Query Side AccountCreditedEvent Received===========");
    Account account=accountRepository.findById(event.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));
    account.setBalance(account.getBalance()+event.getAmount());
//accountRepository.save(account);
    AccountOperation accountOperation=AccountOperation.builder()
            .amount(event.getAmount())
            .date(Date.from(eventMessage.getTimestamp()))
            .type(OperationType.CREDIT)
            .currency(event.getCurrency())
            .account(account)
            .build();

    accountOperationRepository.save(accountOperation);
    queryUpdateEmitter.emit(
            WatchEventQuery.class,
            query -> query.getAccountId().equals(event.getAccountId()),
            accountOperation
    );
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> eventMessage){
        log.info("========== Query Side AccountDebitedEvent Received===========");
        Account account=accountRepository.findById(event.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));
        account.setBalance(account.getBalance()-event.getAmount());
        accountRepository.save(account);
        AccountOperation accountOperation=AccountOperation.builder()
                .amount(event.getAmount())
                .date(Date.from(eventMessage.getTimestamp()))
                .type(OperationType.DEBIT)
                .currency(event.getCurrency())
                .account(account)
                .build();

        accountOperationRepository.save(accountOperation);
        queryUpdateEmitter.emit(
                WatchEventQuery.class,
                query -> query.getAccountId().equals(event.getAccountId()),
                accountOperation
        );

    }

    @EventHandler
    public void on(AccountActivatedEvent event){
        log.info("========== Query Side AccountActivatedEvent Received===========");
        Account account=accountRepository.findById(event.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));
        account.setStatus(event.getStatus());
        accountRepository.save(account);
    }
}
