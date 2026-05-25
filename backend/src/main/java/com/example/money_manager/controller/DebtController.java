package com.example.money_manager.controller;

import com.example.money_manager.dto.DebtDTO;
import com.example.money_manager.dto.DebtPaymentDTO;
import com.example.money_manager.service.DebtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/debts")
public class DebtController {
    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @GetMapping
    public ResponseEntity<List<DebtDTO>> getAllDebts() {
        return ResponseEntity.ok(debtService.getAllDebts());
    }

    @PostMapping
    public ResponseEntity<DebtDTO> createDebt(@RequestBody DebtDTO dto) {
        return ResponseEntity.ok(debtService.createDebt(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DebtDTO> updateDebt(@PathVariable Long id, @RequestBody DebtDTO dto) {
        return ResponseEntity.ok(debtService.updateDebt(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDebt(@PathVariable Long id) {
        debtService.deleteDebt(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{debtId}/payments")
    public ResponseEntity<List<DebtPaymentDTO>> getPayments(@PathVariable Long debtId) {
        return ResponseEntity.ok(debtService.getPayments(debtId));
    }

    @PostMapping("/{debtId}/payments")
    public ResponseEntity<DebtPaymentDTO> addPayment(@PathVariable Long debtId, @RequestBody DebtPaymentDTO dto) {
        return ResponseEntity.ok(debtService.addPayment(debtId, dto));
    }

    @PutMapping("/payments/{paymentId}")
    public ResponseEntity<DebtPaymentDTO> updatePayment(@PathVariable Long paymentId, @RequestBody DebtPaymentDTO dto) {
        return ResponseEntity.ok(debtService.updatePayment(paymentId, dto));
    }

    @DeleteMapping("/payments/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long paymentId) {
        debtService.deletePayment(paymentId);
        return ResponseEntity.noContent().build();
    }
}
