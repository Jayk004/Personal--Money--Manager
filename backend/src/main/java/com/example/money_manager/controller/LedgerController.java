package com.example.money_manager.controller;

import com.example.money_manager.dto.LedgerDTO;
import com.example.money_manager.service.LedgerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {
    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public ResponseEntity<List<LedgerDTO>> getAllLedgers() {
        return ResponseEntity.ok(ledgerService.getAllLedgers());
    }

    @PostMapping
    public ResponseEntity<LedgerDTO> createLedger(@RequestBody LedgerDTO dto) {
        return ResponseEntity.ok(ledgerService.createLedger(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LedgerDTO> updateLedger(@PathVariable Long id, @RequestBody LedgerDTO dto) {
        return ResponseEntity.ok(ledgerService.updateLedger(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLedger(@PathVariable Long id) {
        ledgerService.deleteLedger(id);
        return ResponseEntity.noContent().build();
    }
}
