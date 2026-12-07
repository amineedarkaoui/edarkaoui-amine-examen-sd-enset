package ma.enset.banking.beneficiary.query.controller;

import ma.enset.banking.beneficiary.common.queries.GetAllBeneficiariesQuery;
import ma.enset.banking.beneficiary.common.queries.GetBeneficiaryByIdQuery;
import ma.enset.banking.beneficiary.query.entity.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public List<Beneficiary> getAllBeneficiaries() {
        Beneficiary[] result = queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public Beneficiary getBeneficiaryById(@PathVariable String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}
