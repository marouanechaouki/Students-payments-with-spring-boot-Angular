package fr.cnam.demostudentpayments.service;

import fr.cnam.demostudentpayments.entities.Payment;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;

public interface PaymentService {
    Payment updateStatus(PaymentStatus status,  Long id);
    Payment savePayment(MultipartFile file, LocalDate date, double amount, PaymentType type, String studentCode) throws IOException;
    byte[] generateReceipt(Payment payment);
    byte[] downloadPaymentReceipt(Long paymentId);

    byte[] downloadPaymentFile(Long paymentId) throws IOException;
}
