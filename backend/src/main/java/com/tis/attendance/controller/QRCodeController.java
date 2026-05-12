package com.tis.attendance.controller;

import com.tis.attendance.entity.QRCode;
import com.tis.attendance.service.QRCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/qrcode")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QRCodeController {

    private final QRCodeService qrCodeService;

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateQRCode(
            @RequestParam String purpose,
            @RequestParam Long createdBy) {
        QRCode qrCode = qrCodeService.generateQRCode(purpose, createdBy);

        Map<String, Object> response = Map.of(
                "id", qrCode.getId(),
                "code", qrCode.getCode(),
                "image", qrCode.getImageData(),
                "purpose", qrCode.getPurpose(),
                "isActive", qrCode.getIsActive(),
                "createdAt", qrCode.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getQRCode(@PathVariable Long id) {
        QRCode qrCode = qrCodeService.findById(id);

        Map<String, Object> response = Map.of(
                "id", qrCode.getId(),
                "code", qrCode.getCode(),
                "image", qrCode.getImageData(),
                "purpose", qrCode.getPurpose(),
                "isActive", qrCode.getIsActive(),
                "createdAt", qrCode.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<QRCode>> getAllActiveQRCodes() {
        List<QRCode> qrCodes = qrCodeService.findAllActive();
        return ResponseEntity.ok(qrCodes);
    }

    @GetMapping("/purpose/{purpose}")
    public ResponseEntity<List<QRCode>> getQRCodesByPurpose(@PathVariable String purpose) {
        List<QRCode> qrCodes = qrCodeService.findByPurpose(purpose);
        return ResponseEntity.ok(qrCodes);
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<QRCode> deactivateQRCode(@PathVariable Long id) {
        QRCode qrCode = qrCodeService.deactivateQRCode(id);
        return ResponseEntity.ok(qrCode);
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<QRCode> activateQRCode(@PathVariable Long id) {
        QRCode qrCode = qrCodeService.activateQRCode(id);
        return ResponseEntity.ok(qrCode);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQRCode(@PathVariable Long id) {
        qrCodeService.deleteQRCode(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Boolean>> validateQRCode(@RequestBody String code) {
        boolean isValid = qrCodeService.validateQRCode(code);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }
}
