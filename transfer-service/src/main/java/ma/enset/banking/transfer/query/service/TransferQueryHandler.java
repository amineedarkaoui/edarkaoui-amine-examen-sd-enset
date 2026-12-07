package ma.enset.banking.transfer.query.service;

import ma.enset.banking.transfer.common.queries.GetAllTransfersQuery;
import ma.enset.banking.transfer.common.queries.GetTransferByIdQuery;
import ma.enset.banking.transfer.common.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.banking.transfer.query.entity.Transfer;
import ma.enset.banking.transfer.query.repository.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class TransferQueryHandler {

    private final TransferRepository repository;

    public TransferQueryHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Transfer[] handle(GetAllTransfersQuery query) {
        return repository.findAll().toArray(Transfer[]::new);
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new NoSuchElementException("Virement introuvable : " + query.id()));
    }

    @QueryHandler
    public Transfer[] handle(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.beneficiaryId()).toArray(Transfer[]::new);
    }
}
