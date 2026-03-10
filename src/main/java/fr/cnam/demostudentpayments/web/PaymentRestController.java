package fr.cnam.demostudentpayments.web;

import fr.cnam.demostudentpayments.entities.Payment;
import fr.cnam.demostudentpayments.entities.Student;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import fr.cnam.demostudentpayments.repository.PaymentRepository;
import fr.cnam.demostudentpayments.repository.StudentRepository;
import fr.cnam.demostudentpayments.service.PaymentService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;


@RestController
@CrossOrigin("*")
public class PaymentRestController {
    private final StudentRepository studentRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    public PaymentRestController(StudentRepository studentRepository, PaymentRepository paymentRepository, PaymentService paymentService) {
        this.studentRepository = studentRepository;
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
    }

    @GetMapping("/payments")
    public List<Payment> getPayments() {
        return paymentRepository.findAll();
    }

    @GetMapping("/students/{code}/payments")
    public List<Payment> paymentByStudent(@PathVariable String code) {
        return paymentRepository.findByStudentCode(code);
    }

    @GetMapping("/payments/byStatus")
    public List<Payment> paymentByStatus(@RequestParam PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    @GetMapping("/students/byType")
    public List<Payment> paymentByType(@RequestParam PaymentType type) {
        return paymentRepository.findByType(type);
    }

    @GetMapping("/payments/{id}")
    public Payment getPayment(@PathVariable Long id) {
        return paymentRepository.findById(id).get();
    }

    @GetMapping("/students")
    public List<Student> getStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/students/{code}")
    public Student getStudent(@PathVariable String code) {
            return studentRepository.findByCode(code);
    }

    @GetMapping ("/studentsByProgramId")
    public List<Student> getStudentsByProgramId(@RequestParam String programId) {
        return studentRepository.findByProgramId(programId);
    }

    @PutMapping("/payments/{id}")
    public Payment updateStatus(@RequestParam PaymentStatus status, @PathVariable Long id) {
       return  paymentService.updateStatus(status, id);
    }
    @PostMapping(value = "/payments",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Payment savePayment(@RequestParam MultipartFile file, LocalDate date, double amount, PaymentType type,String studentCode) throws IOException {

        return paymentService.savePayment(file, date, amount, type, studentCode);

    }
    @GetMapping(value = "/paymentReceipt/{paymentId}",produces =  MediaType.APPLICATION_PDF_VALUE)
    public byte[] downloadPaymentReceipt(@PathVariable Long paymentId) throws IOException {
        return paymentService.downloadPaymentReceipt(paymentId);
    }
    @GetMapping(value = "/paymentFile/{paymentId}",produces =  MediaType.APPLICATION_PDF_VALUE)
    public byte[] downloadPaymentFile(@PathVariable Long paymentId) throws IOException {
        return  paymentService.downloadPaymentFile(paymentId);
    }


}
