package fr.cnam.demostudentpayments.repository;

import fr.cnam.demostudentpayments.entities.Payment;
import fr.cnam.demostudentpayments.entities.Student;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudentCode(String code);
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByType(PaymentType type);
}
