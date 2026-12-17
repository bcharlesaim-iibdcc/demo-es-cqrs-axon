package org.sid.demoescqrsaxon.queries.entities;

import jakarta.persistence.*;
import lombok.*;
import org.sid.demoescqrsaxon.enums.OperationType;

import java.util.Currency;
import java.util.Date;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountOperation {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Date date;
    private double amount;
    @Enumerated(EnumType.STRING)
    private OperationType type;
    private String currency;
    @ManyToOne
    private Account account;


}
