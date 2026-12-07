package ma.enset.banking.transfer.common.commands;

import ma.enset.banking.transfer.common.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateTransferStatusCommand(
        @TargetAggregateIdentifier String id,
        TransferStatus newStatus
) {}
