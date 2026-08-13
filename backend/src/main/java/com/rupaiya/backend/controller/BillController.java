package com.rupaiya.backend.controller;

import com.rupaiya.backend.config.CurrentUserResolver;
import com.rupaiya.backend.dao.CatalogDao;
import com.rupaiya.backend.dto.AuthDtos.ErrorResponse;
import com.rupaiya.backend.dto.PaymentDtos.BillAmountResponse;
import com.rupaiya.backend.dto.PaymentDtos.FetchBillRequest;
import com.rupaiya.backend.dto.PaymentDtos.PayBillRequest;
import com.rupaiya.backend.dto.PaymentResult;
import com.rupaiya.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final CatalogDao catalogDao;
    private final PaymentService paymentService;
    private final CurrentUserResolver currentUserResolver;

    public BillController(CatalogDao catalogDao, PaymentService paymentService,
                           CurrentUserResolver currentUserResolver) {
        this.catalogDao = catalogDao;
        this.paymentService = paymentService;
        this.currentUserResolver = currentUserResolver;
    }

    @PostMapping("/fetch")
    public ResponseEntity<?> fetchBill(@RequestHeader("Authorization") String authHeader,
                                        @Valid @RequestBody FetchBillRequest req) {
        currentUserResolver.resolveUserId(authHeader); // just confirms the caller is logged in

        Optional<Map<String, Object>> billerOpt = catalogDao.getBillerById(req.billerId);
        if (billerOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ErrorResponse("Selected biller not found."));
        }

        BigDecimal amount = catalogDao.simulateBillAmount(req.consumerNumber);
        return ResponseEntity.ok(new BillAmountResponse(req.billerId, req.consumerNumber, amount));
    }

    @PostMapping("/pay")
    public ResponseEntity<?> payBill(@RequestHeader("Authorization") String authHeader,
                                      @Valid @RequestBody PayBillRequest req) {
        String userId = currentUserResolver.resolveUserId(authHeader);

        Optional<Map<String, Object>> billerOpt = catalogDao.getBillerById(req.billerId);
        if (billerOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ErrorResponse("Selected biller not found."));
        }

        PaymentResult result = paymentService.recordBillPayment(
                userId, req.billerId, req.amount, req.method, req.consumerNumber);
        return ResponseEntity.ok(result);
    }
}
