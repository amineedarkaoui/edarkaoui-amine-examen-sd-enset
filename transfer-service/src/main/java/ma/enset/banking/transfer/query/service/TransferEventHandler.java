package ma.enset.banking.transfer.query.service;

import ma.enset.banking.transfer.common.events.TransferCreatedEvent;
import ma.enset.banking.transfer.common.events.TransferStatusUpdatedEvent;
import ma.enset.banking.transfer.query.entity.Transfer;
import ma.enset.banking.transfer.query.repository.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
public class TransferEventHandler {

    private final TransferRepository repository;

    public TransferEventHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        repository.save(new Transfer(
                event.id(),
                event.beneficiaryId(),
                event.sourceRib(),
                event.montant(),
                event.description(),
                event.date(),
                event.type(),
                event.etat()
        ));
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        repository.findById(event.id()).ifPresent(transfer -> {
            transfer.setEtat(event.newStatus());
            repository.save(transfer);
        });
    }
}
