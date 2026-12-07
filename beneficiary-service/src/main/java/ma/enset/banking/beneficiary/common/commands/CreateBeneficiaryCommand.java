package ma.enset.banking.beneficiary.common.commands;

import ma.enset.banking.beneficiary.common.enums.BeneficiaryType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String nom,
        String prenom,
        String rib,
        BeneficiaryType type
) {}
