package ma.enset.banking.beneficiary.command.aggregate;

import ma.enset.banking.beneficiary.common.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.common.enums.BeneficiaryType;
import ma.enset.banking.beneficiary.common.events.BeneficiaryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private BeneficiaryType type;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        if (cmd.nom() == null || cmd.nom().isBlank()) {
            throw new IllegalArgumentException("Le nom du bénéficiaire est obligatoire.");
        }
        if (cmd.prenom() == null || cmd.prenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom du bénéficiaire est obligatoire.");
        }
        if (cmd.type() == null) {
            throw new IllegalArgumentException("Le type de bénéficiaire (PHYSIQUE ou MORALE) est obligatoire.");
        }
        if (!isValidRib(cmd.rib())) {
            throw new IllegalArgumentException("RIB invalide : doit contenir exactement 24 chiffres et ne pas commencer par 000.");
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                cmd.id(),
                cmd.nom(),
                cmd.prenom(),
                cmd.rib(),
                cmd.type()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    /**
     * Simule la réponse du service REST externe chargé de valider la conformité du RIB.
     */
    private boolean isValidRib(String rib) {
        return rib != null && rib.matches("^\\d{24}$") && !rib.startsWith("000");
    }
}
