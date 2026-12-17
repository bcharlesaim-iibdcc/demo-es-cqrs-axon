package org.sid.demoescqrsaxon.commands.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.sid.demoescqrsaxon.commands.commands.*;
import org.sid.demoescqrsaxon.commands.dtos.AddNewAccountRequestDTO;
import org.sid.demoescqrsaxon.commands.dtos.CreditAccountRequestDTO;
import org.sid.demoescqrsaxon.commands.dtos.DebitAccountRequestDTO;
import org.sid.demoescqrsaxon.commands.dtos.UpdateAccountStatusRequestDTO;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/accounts")
public class AccountCommandController {

    private CommandGateway commandGateway;
    private EventStore eventStore;

    public AccountCommandController(
            CommandGateway commandGateway,
            EventStore eventStore) {

        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/add")
    public CompletableFuture<String> addNewAccount(
            @RequestBody AddNewAccountRequestDTO requestDTO) {

        CompletableFuture<String> future =
                commandGateway.send(
                        new AddAccountCommand(
                                UUID.randomUUID().toString(),
                                requestDTO.initialBalance(),
                                requestDTO.currency()
                        )
                );

        return future;
    }

    @ExceptionHandler(Exception.class)
    public String exceptionHandler(Exception exception) {
        return exception.getMessage();
    }

    @GetMapping("/events/{accountId}")
    public Stream eventStore(@PathVariable String accountId) {
        return eventStore.readEvents(accountId).asStream();
    }

    @PutMapping("/active/{accountId}")
    public CompletableFuture<String> activeAccount(@PathVariable String accountId){
        return commandGateway.send(
                new ActivateAccountCommand(accountId)
        );
    }
    @PutMapping("/credit")
    public CompletableFuture<String> creditAccount(@RequestBody CreditAccountRequestDTO requestDTO){
        return commandGateway.send(new CreditAccountCommand(
          requestDTO.accountId(),
                requestDTO.amount(),
                requestDTO.currency()
                ));
    }

    @PutMapping("/debit")
    public CompletableFuture<String> debitAccount(@RequestBody DebitAccountRequestDTO requestDTO){
        return commandGateway.send(new DebitAccountCommand(
                requestDTO.accountId(),
                requestDTO.amount(),
                requestDTO.currency()
        ));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<String> updateAccountStatus(@RequestBody UpdateAccountStatusRequestDTO requestDTO){
        return commandGateway.send(new UpdateAccountStatusCommand(
                requestDTO.accountId(),
                requestDTO.status()

        ));
    }

}