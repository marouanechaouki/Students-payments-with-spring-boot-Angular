package fr.cnam.demostudentpayments.service;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import fr.cnam.demostudentpayments.entities.Payment;
import fr.cnam.demostudentpayments.entities.Student;
import fr.cnam.demostudentpayments.enums.PaymentStatus;
import fr.cnam.demostudentpayments.enums.PaymentType;
import fr.cnam.demostudentpayments.repository.PaymentRepository;
import fr.cnam.demostudentpayments.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.kernel.colors.ColorConstants;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, StudentRepository studentRepository) {
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public Payment updateStatus(PaymentStatus status, Long id) {
        Payment payment = paymentRepository.findById(id).get();
        payment.setStatus(status);
        return paymentRepository.save(payment);
    }

    @Override
    public Payment savePayment(MultipartFile file, LocalDate date, double amount,
                               PaymentType type, String studentCode) throws IOException {
        Path folderPath = Paths.get(System.getProperty("user.home"), "cnam-data", "payments");
        if (!Files.exists(folderPath)) Files.createDirectories(folderPath);

        String fileName = UUID.randomUUID().toString();
        Path filePath = Paths.get(folderPath.toString(), fileName + ".pdf");
        Files.copy(file.getInputStream(), filePath);

        Student student = studentRepository.findByCode(studentCode);
        Payment payment = Payment.builder()
                .date(date).amount(amount).type(type).student(student)
                .file(filePath.toUri().toString())
                .status(PaymentStatus.CREATED)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // ── Générer et écrire le reçu ──────────────────────
        byte[] receipt = generateReceipt(savedPayment);
        Path receiptPath = Paths.get(folderPath.toString(), "receipt-" + fileName + ".pdf");
        Files.write(receiptPath, receipt);

        return savedPayment;
    }

    @Override
    public byte[] generateReceipt(Payment payment) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(new PdfDocument(new PdfWriter(outputStream)));

        // ── TITRE ─────────────────────────────────────────────
        document.add(new Paragraph("REÇU DE PAIEMENT")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setFontSize(16)
                .setMarginBottom(20));

        // ── TABLEAU : 2 colonnes (40% | 60%) ──────────────────
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .setWidth(UnitValue.createPercentValue(100));

        // ── EN-TÊTE ───────────────────────────────────────────
        table.addHeaderCell(new Cell()
                .add(new Paragraph("Champ").setBold())
                .setBackgroundColor(new DeviceRgb(0, 102, 204))
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.CENTER));

        table.addHeaderCell(new Cell()
                .add(new Paragraph("Valeur").setBold())
                .setBackgroundColor(new DeviceRgb(0, 102, 204))
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.CENTER));

        // ── LIGNES ────────────────────────────────────────────
        ajouterLigne(table, "Référence",  payment.getId().toString(),                    false);
        ajouterLigne(table, "Date",       payment.getDate().toString(),                  true);
        ajouterLigne(table, "Montant",    payment.getAmount() + " DT",            false);
        ajouterLigne(table, "Type",       payment.getType().toString(),                  true);
        ajouterLigne(table, "Statut",     payment.getStatus().toString(),                false);
        ajouterLigne(table, "Étudiant",   payment.getStudent().getFirstName() + " "
                + payment.getStudent().getLastName(),          true);

        document.add(table);
        document.close();
        return outputStream.toByteArray();
    }

    // ── Helper : ajoute une ligne avec alternance de couleur ──
    private void ajouterLigne(Table table, String label, String valeur, boolean grise) {
        DeviceRgb bg = grise ? new DeviceRgb(240, 240, 240) : new DeviceRgb(255, 255, 255);

        table.addCell(new Cell()
                .add(new Paragraph(label).setBold())
                .setBackgroundColor(bg)
                .setPadding(8));

        table.addCell(new Cell()
                .add(new Paragraph(valeur))
                .setBackgroundColor(bg)
                .setPadding(8));
    }
    @Override
    public byte[] downloadPaymentReceipt(Long paymentId)  {
        Payment payment = paymentRepository.findById(paymentId).get();
        return generateReceipt(payment);
    }
    @Override
    public byte[] downloadPaymentFile(Long paymentId) throws IOException {
        Payment payment = paymentRepository.findById(paymentId).get();
        return Files.readAllBytes(Path.of(URI.create(payment.getFile())));
    }

}
// Methode simple pour generer le recu sans style:
//    public byte[] generateReceipt(Payment payment) {
//        // 1 Créer le PDF en mémoire (pas sur disque)
//        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//        Document document = new Document(new PdfDocument(new PdfWriter(outputStream)));
//
//        // 2 Écrire le contenu
//        document.add(new Paragraph("REÇU DE PAIEMENT"));
//        document.add(new Paragraph("Montant : " + payment.getAmount()));
//        document.add(new Paragraph("Date : "    + payment.getDate()));
//        document.add(new Paragraph("Type : "    + payment.getType()));
//        document.add(new Paragraph("Étudiant : "+ payment.getStudent().getFirstName()));
//
//        // 3 Fermer et retourner les bytes
//        document.close();
//        return outputStream.toByteArray(); // ← c'est juste un tableau de bytes
//    }
