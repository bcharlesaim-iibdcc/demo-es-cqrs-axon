package org.sid.demoescqrsaxon.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import org.sid.demoescqrsaxon.commands.commands.*;
import org.sid.demoescqrsaxon.enums.AccountStatus;
import org.sid.demoescqrsaxon.events.*;

@Aggregate
public class AccountAggregate {
    @AggregateIdentifier
    private String accountid;
    private double balance;
    private AccountStatus status;

    public AccountAggregate() {
    }

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        if(command.getInitialBalance()<=0) throw new RuntimeException("solde initial negatif");
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(),
                command.getInitialBalance(),
                AccountStatus.CREATED,
                command.getCurrency()));



    }
    @EventSourcingHandler
    public void on(AccountCreatedEvent event){
        this.accountid= event.getAccountId();
        this.balance=event.getInitialBalance();
        this.status=event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
if(this.status!=AccountStatus.ACTIVATED) throw new RuntimeException("The account "+command.getId()+" is not activated");
if (command.getAmount()<= 0) throw new RuntimeException("Invalid amount");

AggregateLifecycle.apply(
                new AccountCreditedEvent(
                        command.getId(),
                        command.getAmount(),
                        command.getCurrency()
                )
        );
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {

        System.out.println("===== EVENEMENT RECU =====");

        System.out.println("Type : " + event.getClass().getName());
        System.out.println("AccountId : " + event.getAccountId());
        System.out.println("Amount : " + event.getAmount());
        System.out.println("Currency : " + event.getCurrency());

        this.balance = this.balance + event.getAmount();

        System.out.println("Balance : " + this.balance);

        System.out.println("Aggregate actif : "
                + AggregateLifecycle.isLive());
    }

    @CommandHandler
    public void handle(ActivateAccountCommand command){
      if(!status.equals(AccountStatus.CREATED))throw new RuntimeException("impossible d'activer ce compte");
AggregateLifecycle.apply(new AccountActivatedEvent(command.getId(),AccountStatus.ACTIVATED));


    }
    @EventSourcingHandler
    public void on(AccountActivatedEvent event){
 this.status=event.getStatus();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        if(this.status !=AccountStatus.ACTIVATED) throw new RuntimeException("The account "+command.getId()+" is not activated");
        if (command.getAmount()<= 0) throw new RuntimeException("Invalid amount");
        if(command.getAmount()>this.balance) throw new RuntimeException("le solde est insuffisant");

        AggregateLifecycle.apply(
                new AccountDebitedEvent(
                        command.getId(),
                        command.getAmount(),
                        command.getCurrency()
                )
        );
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance = this.balance-event.getAmount();
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command){
if(command.getStatus()==null) throw new RuntimeException("Invalid command");
if(this.status==command.getStatus()) throw new RuntimeException("the account has already this command");
AggregateLifecycle.apply(new AccountStatusUpdateEvent(command.getId(),command.getStatus()) );

    }
    @EventSourcingHandler
    public void on(AccountStatusUpdateEvent event){
    this.status=event.getStatus();
    }


}
