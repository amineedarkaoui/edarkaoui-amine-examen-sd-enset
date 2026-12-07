package ma.enset.banking.beneficiary.query.repository;

import ma.enset.banking.beneficiary.query.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
