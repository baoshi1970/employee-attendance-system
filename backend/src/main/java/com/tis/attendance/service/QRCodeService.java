package com.tis.attendance.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.tis.attendance.entity.QRCode;
import com.tis.attendance.repository.QRCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QRCodeService {

    private final QRCodeRepository qrCodeRepository;

    public QRCode generateQRCode(String purpose, Long createdBy) {
        String uniqueData = UUID.randomUUID().toString();
        String qrContent = String.format("%s|%s|%d", purpose, uniqueData, System.currentTimeMillis());

        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrContent, BarcodeFormat.QR_CODE, 300, 300);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            byte[] imageData = outputStream.toByteArray();

            String base64Image = Base64.getEncoder().encodeToString(imageData);

            QRCode qrCode = new QRCode();
            qrCode.setCode(qrContent);
            qrCode.setImageData(base64Image);
            qrCode.setPurpose(purpose);
            qrCode.setIsActive(true);
            qrCode.setCreatedAt(LocalDateTime.now());
            qrCode.setCreatedBy(createdBy);

            return qrCodeRepository.save(qrCode);

        } catch (WriterException | IOException e) {
            throw new RuntimeException("Error generating QR code", e);
        }
    }

    public QRCode findById(Long id) {
        return qrCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("QR code not found"));
    }

    public QRCode findByCode(String code) {
        return qrCodeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("QR code not found"));
    }

    public List<QRCode> findAllActive() {
        return qrCodeRepository.findByIsActiveTrue();
    }

    public List<QRCode> findByPurpose(String purpose) {
        return qrCodeRepository.findByPurpose(purpose);
    }

    public QRCode deactivateQRCode(Long id) {
        QRCode qrCode = findById(id);
        qrCode.setIsActive(false);
        return qrCodeRepository.save(qrCode);
    }

    public QRCode activateQRCode(Long id) {
        QRCode qrCode = findById(id);
        qrCode.setIsActive(true);
        return qrCodeRepository.save(qrCode);
    }

    public void deleteQRCode(Long id) {
        qrCodeRepository.deleteById(id);
    }

    public boolean validateQRCode(String code) {
        return qrCodeRepository.findByCode(code)
                .map(QRCode::getIsActive)
                .orElse(false);
    }
}
