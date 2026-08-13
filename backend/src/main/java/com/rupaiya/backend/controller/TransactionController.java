package com.rupaiya.backend.controller;

import com.rupaiya.backend.config.CurrentUserResolver;
import com.rupaiya.backend.dao.TransactionDao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionDao transactionDao;
    private final CurrentUserResolver currentUserResolver;

    public TransactionController(TransactionDao transactionDao, CurrentUserResolver currentUserResolver) {
        this.transactionDao = transactionDao;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestHeader("Authorization") String authHeader) {
        String userId = currentUserResolver.resolveUserId(authHeader);
        return transactionDao.findForUser(userId);
    }
}
