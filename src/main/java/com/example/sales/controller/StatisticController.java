package com.example.sales.controller;

import com.example.sales.service.impl.StatisticServiceImpl;
import com.example.sales.model.dto.TransactionDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class StatisticController {

    private final StatisticServiceImpl service;

    public StatisticController(StatisticServiceImpl service) {
        this.service = service;
    }

    public Map<String, BigDecimal> getOverview(LocalDate start, LocalDate end) {
        return service.getOverviewStats(start, end);
    }

    public List<TransactionDTO> getHistory(LocalDate start, LocalDate end) {
        return service.getTransactionHistory(start, end);
    }
}