package ma.enset.banking.beneficiary.query.service;

import ma.enset.banking.beneficiary.common.queries.GetAllBeneficiariesQuery;
import ma.enset.banking.beneficiary.common.queries.GetBeneficiaryByIdQuery;
import ma.enset.banking.beneficiary.query.entity.Beneficiary;
import ma.enset.banking.beneficiary.query.repository.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Beneficiary[] handle(GetAllBeneficiariesQuery query) {
        return repository.findAll().toArray(Beneficiary[]::new);
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new NoSuchElementException("Bénéficiaire introuvable : " + query.id()));
    }
}
