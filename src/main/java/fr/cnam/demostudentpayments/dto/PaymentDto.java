package fr.cnam.demostudentpayments.dto;

import fr.cnam.demostudentpayments.entities.Student;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @ToString @Builder
public class PaymentDto {

    private Long id;
    private LocalDate date;
    private double amount;
    private PaymentType type;
    private PaymentStatus status;


}
