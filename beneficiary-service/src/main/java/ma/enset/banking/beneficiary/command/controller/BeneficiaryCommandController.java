package ma.enset.banking.beneficiary.command.controller;

import ma.enset.banking.beneficiary.common.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.common.dtos.CreateBeneficiaryRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> createBeneficiary(@RequestBody CreateBeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id,
                request.nom(),
                request.prenom(),
                request.rib(),
                request.type()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", id, "message", "Bénéficiaire créé avec succès"));
    }
}
