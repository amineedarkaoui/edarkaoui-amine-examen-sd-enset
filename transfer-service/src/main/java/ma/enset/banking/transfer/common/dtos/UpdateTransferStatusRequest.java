package ma.enset.banking.transfer.common.dtos;

import ma.enset.banking.transfer.common.enums.TransferStatus;

public record UpdateTransferStatusRequest(
        TransferStatus status
) {}
