package ma.enset.banking.transfer.common.dtos;

import ma.enset.banking.transfer.common.enums.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequest(
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        TransferType type
) {}
