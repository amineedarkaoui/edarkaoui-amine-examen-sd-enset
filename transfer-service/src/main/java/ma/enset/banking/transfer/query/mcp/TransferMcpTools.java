package ma.enset.banking.transfer.query.mcp;

import ma.enset.banking.transfer.common.queries.GetAllTransfersQuery;
import ma.enset.banking.transfer.common.queries.GetTransferByIdQuery;
import ma.enset.banking.transfer.common.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.banking.transfer.query.entity.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les virements bancaires avec montant, date, type et état.")
    public List<Transfer> getAllTransfers() {
        Transfer[] result = queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(Transfer[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }

    @Tool(description = "Retourne les détails d'un virement bancaire à partir de son identifiant.")
    public Transfer getTransferById(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
        ).join();
    }

    @Tool(description = "Retourne la liste des virements associés à un bénéficiaire donné.")
    public List<Transfer> getTransfersByBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String beneficiaryId) {
        Transfer[] result = queryGateway.query(
                new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class)
        ).join();
        return result != null ? List.of(result) : List.of();
    }
}
