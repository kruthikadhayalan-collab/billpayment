package com.rupaiya.backend.controller;

import com.rupaiya.backend.dao.CatalogDao;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogDao catalogDao;

    public CatalogController(CatalogDao catalogDao) {
        this.catalogDao = catalogDao;
    }

    @GetMapping("/operators")
    public List<Map<String, Object>> operators() {
        return catalogDao.getOperators();
    }

    @GetMapping("/plans")
    public List<Map<String, Object>> plans(@RequestParam String operatorId) {
        return catalogDao.getPlansForOperator(operatorId);
    }

    @GetMapping("/billers")
    public List<Map<String, Object>> billers(@RequestParam String category) {
        return catalogDao.getBillersForCategory(category);
    }
}
