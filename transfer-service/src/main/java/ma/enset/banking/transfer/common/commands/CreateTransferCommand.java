package ma.enset.banking.transfer.common.commands;

import ma.enset.banking.transfer.common.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        TransferType type
) {}
