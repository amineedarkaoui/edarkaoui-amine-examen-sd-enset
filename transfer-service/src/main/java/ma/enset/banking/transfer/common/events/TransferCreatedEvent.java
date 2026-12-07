package ma.enset.banking.transfer.common.events;

import ma.enset.banking.transfer.common.enums.TransferStatus;
import ma.enset.banking.transfer.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        LocalDateTime date,
        TransferType type,
        TransferStatus etat
) {}
