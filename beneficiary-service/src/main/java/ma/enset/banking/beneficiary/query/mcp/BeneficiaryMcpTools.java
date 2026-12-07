package ma.enset.banking.beneficiary.query.mcp;

import ma.enset.banking.beneficiary.common.queries.GetAllBeneficiariesQuery;
import ma.enset.banking.beneficiary.common.queries.GetBeneficiaryByIdQuery;
import ma.enset.banking.beneficiary.query.entity.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste complète des bénéficiaires bancaires enregistrés (id, nom, prénom, RIB, type).")
    public List<Beneficiary> getAllBeneficiaries() {
        Beneficiary[] result = queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }

    @Tool(description = "Retourne les détails d'un bénéficiaire bancaire à partir de son identifiant.")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return queryGateway.query(
                new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}
