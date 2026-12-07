package ma.enset.banking.transfer.command.aggregate;

import ma.enset.banking.transfer.common.commands.CreateTransferCommand;
import ma.enset.banking.transfer.common.commands.UpdateTransferStatusCommand;
import ma.enset.banking.transfer.common.enums.TransferStatus;
import ma.enset.banking.transfer.common.enums.TransferType;
import ma.enset.banking.transfer.common.events.TransferCreatedEvent;
import ma.enset.banking.transfer.common.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MIN_AMOUNT = BigDecimal.valueOf(100);
    private static final BigDecimal SIMULATED_BALANCE = BigDecimal.valueOf(10000);

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus etat;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank()) {
            throw new IllegalArgumentException("L'identifiant du bénéficiaire est obligatoire.");
        }
        if (cmd.sourceRib() == null || cmd.sourceRib().isBlank()) {
            throw new IllegalArgumentException("Le RIB du compte source est obligatoire.");
        }
        if (cmd.type() == null) {
            throw new IllegalArgumentException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire.");
        }
        if (cmd.montant() == null || cmd.montant().compareTo(MIN_AMOUNT) <= 0) {
            throw new IllegalArgumentException("Le montant du virement doit être strictement supérieur à 100 DH.");
        }
        if (!hasSufficientBalance(cmd.sourceRib(), cmd.montant())) {
            throw new IllegalArgumentException("Solde insuffisant sur le compte source (solde simulé : 10000 DH).");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                cmd.id(),
                cmd.beneficiaryId(),
                cmd.sourceRib(),
                cmd.montant(),
                cmd.description(),
                LocalDateTime.now(),
                cmd.type(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand cmd) {
        if (cmd.newStatus() == null) {
            throw new IllegalArgumentException("Le nouvel état du virement est obligatoire.");
        }
        if (!isValidTransition(this.etat, cmd.newStatus())) {
            throw new IllegalArgumentException(
                    "Transition d'état non autorisée : " + this.etat + " -> " + cmd.newStatus()
            );
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(cmd.id(), cmd.newStatus()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.montant = event.montant();
        this.description = event.description();
        this.date = event.date();
        this.type = event.type();
        this.etat = event.etat();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.etat = event.newStatus();
    }

    private boolean hasSufficientBalance(String sourceRib, BigDecimal montant) {
        return montant.compareTo(SIMULATED_BALANCE) <= 0;
    }

    private boolean isValidTransition(TransferStatus current, TransferStatus target) {
        return current == TransferStatus.PENDING
                && (target == TransferStatus.EXECUTED
                || target == TransferStatus.REJECTED
                || target == TransferStatus.CANCELED);
    }
}
