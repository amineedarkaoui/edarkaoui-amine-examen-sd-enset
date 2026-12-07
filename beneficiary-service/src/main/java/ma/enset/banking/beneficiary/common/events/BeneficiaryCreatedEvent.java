package ma.enset.banking.beneficiary.common.events;

import ma.enset.banking.beneficiary.common.enums.BeneficiaryType;

public record BeneficiaryCreatedEvent(
        String id,
        String nom,
        String prenom,
        String rib,
        BeneficiaryType type
) {}
