package com.rupaiya.backend.controller;

import com.rupaiya.backend.config.CurrentUserResolver;
import com.rupaiya.backend.config.UnauthorizedException;
import com.rupaiya.backend.dao.InvoiceDao;
import com.rupaiya.backend.dto.AuthDtos.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceDao invoiceDao;
    private final CurrentUserResolver currentUserResolver;

    public InvoiceController(InvoiceDao invoiceDao, CurrentUserResolver currentUserResolver) {
        this.invoiceDao = invoiceDao;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestHeader("Authorization") String authHeader) {
        String userId = currentUserResolver.resolveUserId(authHeader);
        return invoiceDao.findForUser(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@RequestHeader("Authorization") String authHeader, @PathVariable String id) {
        String userId = currentUserResolver.resolveUserId(authHeader);
        Optional<Map<String, Object>> invoice = invoiceDao.findById(id);
        return authorizeAndReturn(invoice, userId);
    }

    @GetMapping("/by-transaction/{transactionId}")
    public ResponseEntity<?> byTransaction(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable String transactionId) {
        String userId = currentUserResolver.resolveUserId(authHeader);
        Optional<Map<String, Object>> invoice = invoiceDao.findByTransactionId(transactionId);
        return authorizeAndReturn(invoice, userId);
    }

    private ResponseEntity<?> authorizeAndReturn(Optional<Map<String, Object>> invoice, String userId) {
        if (invoice.isEmpty()) {
            return ResponseEntity.status(404).body(new ErrorResponse("Invoice not found."));
        }
        // Make sure the invoice actually belongs to the requesting user -
        // otherwise a valid session could view someone else's invoice by id.
        if (!userId.equals(invoice.get().get("userId"))) {
            throw new UnauthorizedException("You don't have access to this invoice.");
        }
        return ResponseEntity.ok(invoice.get());
    }
}
