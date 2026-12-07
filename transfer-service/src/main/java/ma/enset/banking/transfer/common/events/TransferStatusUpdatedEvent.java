package ma.enset.banking.transfer.common.events;

import ma.enset.banking.transfer.common.enums.TransferStatus;

public record TransferStatusUpdatedEvent(
        String id,
        TransferStatus newStatus
) {}
