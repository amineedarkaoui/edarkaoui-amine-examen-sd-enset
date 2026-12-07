package ma.enset.banking.transfer.query.entity;

import jakarta.persistence.*;
import ma.enset.banking.transfer.common.enums.TransferStatus;
import ma.enset.banking.transfer.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    private TransferStatus etat;

    public Transfer() {
    }

    public Transfer(String id, String beneficiaryId, String sourceRib, BigDecimal montant,
                    String description, LocalDateTime date, TransferType type, TransferStatus etat) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.montant = montant;
        this.description = description;
        this.date = date;
        this.type = type;
        this.etat = etat;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBeneficiaryId() { return beneficiaryId; }
    public void setBeneficiaryId(String beneficiaryId) { this.beneficiaryId = beneficiaryId; }

    public String getSourceRib() { return sourceRib; }
    public void setSourceRib(String sourceRib) { this.sourceRib = sourceRib; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public TransferType getType() { return type; }
    public void setType(TransferType type) { this.type = type; }

    public TransferStatus getEtat() { return etat; }
    public void setEtat(TransferStatus etat) { this.etat = etat; }
}
