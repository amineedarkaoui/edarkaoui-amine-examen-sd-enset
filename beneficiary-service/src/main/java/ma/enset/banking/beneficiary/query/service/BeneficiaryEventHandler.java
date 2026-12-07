package ma.enset.banking.beneficiary.query.service;

import ma.enset.banking.beneficiary.common.events.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.query.entity.Beneficiary;
import ma.enset.banking.beneficiary.query.repository.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(
                event.id(),
                event.nom(),
                event.prenom(),
                event.rib(),
                event.type()
        ));
    }
}
