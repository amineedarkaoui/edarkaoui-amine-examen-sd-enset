package ma.enset.banking.beneficiary.common.dtos;

import ma.enset.banking.beneficiary.common.enums.BeneficiaryType;

public record CreateBeneficiaryRequest(
        String nom,
        String prenom,
        String rib,
        BeneficiaryType type
) {}
