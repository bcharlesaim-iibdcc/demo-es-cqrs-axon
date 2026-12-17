package org.sid.demoescqrsaxon.queries.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import org.sid.demoescqrsaxon.enums.AccountStatus;

import java.util.Date;
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Account {
    @Id
    private String id;
    private double balance;
    private Date createDat;
    private String currency;
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
}
