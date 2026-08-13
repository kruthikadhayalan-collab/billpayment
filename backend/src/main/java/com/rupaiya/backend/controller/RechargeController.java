package com.rupaiya.backend.controller;

import com.rupaiya.backend.config.CurrentUserResolver;
import com.rupaiya.backend.dao.CatalogDao;
import com.rupaiya.backend.dto.AuthDtos.ErrorResponse;
import com.rupaiya.backend.dto.PaymentDtos.RechargeRequest;
import com.rupaiya.backend.dto.PaymentResult;
import com.rupaiya.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/recharge")
public class RechargeController {

    private final CatalogDao catalogDao;
    private final PaymentService paymentService;
    private final CurrentUserResolver currentUserResolver;

    public RechargeController(CatalogDao catalogDao, PaymentService paymentService,
                               CurrentUserResolver currentUserResolver) {
        this.catalogDao = catalogDao;
        this.paymentService = paymentService;
        this.currentUserResolver = currentUserResolver;
    }

    @PostMapping
    public ResponseEntity<?> recharge(@RequestHeader("Authorization") String authHeader,
                                       @Valid @RequestBody RechargeRequest req) {
        String userId = currentUserResolver.resolveUserId(authHeader);

        Optional<Map<String, Object>> planOpt = catalogDao.getPlanById(req.planId);
        if (planOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ErrorResponse("Selected plan not found."));
        }

        BigDecimal amount = (BigDecimal) planOpt.get().get("price");

        PaymentResult result = paymentService.recordRecharge(userId, req.planId, amount, req.method, req.mobileNumber);
        return ResponseEntity.ok(result);
    }
}
