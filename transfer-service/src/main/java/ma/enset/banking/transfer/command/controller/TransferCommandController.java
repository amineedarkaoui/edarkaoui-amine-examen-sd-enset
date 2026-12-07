package ma.enset.banking.transfer.command.controller;

import ma.enset.banking.transfer.common.commands.CreateTransferCommand;
import ma.enset.banking.transfer.common.commands.UpdateTransferStatusCommand;
import ma.enset.banking.transfer.common.dtos.CreateTransferRequest;
import ma.enset.banking.transfer.common.dtos.UpdateTransferStatusRequest;
import ma.enset.banking.transfer.common.enums.TransferStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> createTransfer(@RequestBody CreateTransferRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(
                id,
                request.beneficiaryId(),
                request.sourceRib(),
                request.montant(),
                request.description(),
                request.type()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", id,
                "etat", TransferStatus.PENDING.name(),
                "message", "Virement créé avec succès"
        ));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Map<String, String>> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateTransferStatusRequest request) {
        commandGateway.sendAndWait(new UpdateTransferStatusCommand(id, request.status()));
        return ResponseEntity.ok(Map.of(
                "id", id,
                "etat", request.status().name(),
                "message", "État du virement mis à jour"
        ));
    }
}
