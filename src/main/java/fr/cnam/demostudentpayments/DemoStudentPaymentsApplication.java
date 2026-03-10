package fr.cnam.demostudentpayments;

import fr.cnam.demostudentpayments.entities.Payment;
import fr.cnam.demostudentpayments.entities.Student;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import fr.cnam.demostudentpayments.repository.PaymentRepository;
import fr.cnam.demostudentpayments.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

@SpringBootApplication
public class DemoStudentPaymentsApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoStudentPaymentsApplication.class, args);
    }
    @Bean
    CommandLineRunner init(StudentRepository studentRepository, PaymentRepository paymentRepository) {
        return args -> {
            studentRepository.save(Student.builder()
                             .id(UUID.randomUUID().toString())
                            .firstName("Mohamed")
                            .code("112233")
                            .programId("GlSID")
                             .build());
            studentRepository.save(Student.builder()
                    .id(UUID.randomUUID().toString())
                    .firstName("Lamiaa")
                    .code("112244")
                    .programId("IA")
                    .build());
            studentRepository.save(Student.builder()
                    .id(UUID.randomUUID().toString())
                    .firstName("Rim")
                    .code("112255")
                    .programId("AISL")
                    .build());
            studentRepository.save(Student.builder()
                    .id(UUID.randomUUID().toString())
                    .firstName("Mehdi")
                    .code("112266")
                    .programId("SDIA")
                    .build());
            PaymentType[] type = PaymentType.values();
            Random random = new Random();
            studentRepository.findAll().forEach(st -> {
                for (int i = 0; i <10 ; i++) {
                    int index = random.nextInt(type.length);
                    Payment payment = Payment.builder()
                            .amount(1000*(int) (Math.random()*20000))
                            .type(type[index])
                            .status(PaymentStatus.CREATED)
                            .date(LocalDate.now())
                            .student(st)
                            .build();
                    paymentRepository.save(payment);
                }
            });
        };
    }

}
