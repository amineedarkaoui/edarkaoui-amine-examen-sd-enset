package ma.enset.banking.transfer.query.controller;

import ma.enset.banking.transfer.common.queries.GetAllTransfersQuery;
import ma.enset.banking.transfer.common.queries.GetTransferByIdQuery;
import ma.enset.banking.transfer.common.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.banking.transfer.query.entity.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public List<Transfer> getAllTransfers() {
        Transfer[] result = queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(Transfer[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public Transfer getTransferById(@PathVariable String id) {
        return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
        ).join();
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public List<Transfer> getTransfersByBeneficiary(@PathVariable String beneficiaryId) {
        Transfer[] result = queryGateway.query(
                new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }
}
