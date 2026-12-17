package org.sid.demoescqrsaxon.queries.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.sid.demoescqrsaxon.queries.dto.AccountStatementResponseDTO;
import org.sid.demoescqrsaxon.queries.entities.Account;
import org.sid.demoescqrsaxon.queries.entities.AccountOperation;
import org.sid.demoescqrsaxon.queries.queries.GetAccountStatementQuery;
import org.sid.demoescqrsaxon.queries.queries.GetAllAccountsQuery;
import org.sid.demoescqrsaxon.queries.queries.WatchEventQuery;
import org.sid.demoescqrsaxon.queries.repositories.AccountOperationRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import reactor.core.publisher.Flux;

import java.awt.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
public class AccountQueryController {
    private QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Account>> getAllAccount() {

        CompletableFuture<List<Account>> response =
                queryGateway.query(
                        new GetAllAccountsQuery(),
                        ResponseTypes.multipleInstancesOf(Account.class)
                );

        return response;
    }
    @GetMapping("/AccountStatement/{accountId}")
public CompletableFuture<AccountStatementResponseDTO> getAccountStatement(@PathVariable String accountId){
        CompletableFuture<AccountStatementResponseDTO> response=queryGateway.query(new GetAccountStatementQuery(accountId),
        ResponseTypes.instanceOf(AccountStatementResponseDTO.class)
        );
        return response;
    }
   @GetMapping(value="/watch/{accountId}",produces=MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch(@PathVariable String accountId){
     SubscriptionQueryResult<AccountOperation,AccountOperation> result=queryGateway.subscriptionQuery(new WatchEventQuery(accountId),
             ResponseTypes.instanceOf(AccountOperation.class),
             ResponseTypes.instanceOf(AccountOperation.class)
     );
     return result.initialResult().concatWith(result.updates());

}

}
