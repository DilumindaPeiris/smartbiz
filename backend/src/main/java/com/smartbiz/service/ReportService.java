package com.smartbiz.service;

import com.smartbiz.entity.Product;
import com.smartbiz.entity.Sale;
import com.smartbiz.entity.SaleItem;
import com.smartbiz.entity.Transaction;
import com.smartbiz.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Aggregates real-time Dashboard KPIs and Sales Reports from MySQL.
 * Also reused by OpenAI Business Insights in Phase 5 so AI answers are grounded in real data.
 */
@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final TransactionRepository transactionRepository;

    public ReportService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            SupplierRepository supplierRepository,
            TransactionRepository transactionRepository
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> getDashboardSummary(Long businessId) {
        List<Sale> sales = saleRepository.findByBusinessIdOrderBySaleDateDesc(businessId);
        List<Product> products = productRepository.findByBusinessIdOrderByNameAsc(businessId);
        List<Product> lowStock = productRepository.findLowStockProducts(businessId);
        List<Transaction> transactions = transactionRepository
                .findByBusinessIdOrderByTransactionDateDescCreatedAtDesc(businessId);

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSalesProfit = sales.stream()
                .map(Sale::getTotalProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netProfit = totalSalesProfit.subtract(totalExpenses);

        BigDecimal inventoryValue = products.stream()
                .map(p -> p.getCostPrice().multiply(BigDecimal.valueOf(p.getStockQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Last 7 days daily sales chart data
        LocalDate today = LocalDate.now();
        Map<LocalDate, BigDecimal> dailyMap = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyMap.put(today.minusDays(i), BigDecimal.ZERO);
        }
        for (Sale s : sales) {
            LocalDate saleDay = s.getSaleDate().toLocalDate();
            if (dailyMap.containsKey(saleDay)) {
                dailyMap.put(saleDay, dailyMap.get(saleDay).add(s.getTotalAmount()));
            }
        }
        List<Map<String, Object>> dailyTrend = new ArrayList<>();
        dailyMap.forEach((date, amount) -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", date.toString());
            point.put("revenue", amount);
            dailyTrend.add(point);
        });

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRevenue", totalRevenue);
        summary.put("totalSalesProfit", totalSalesProfit);
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpenses", totalExpenses);
        summary.put("netProfit", netProfit);
        summary.put("totalOrders", sales.size());
        summary.put("totalProducts", products.size());
        summary.put("lowStockCount", lowStock.size());
        summary.put("inventoryValue", inventoryValue);
        summary.put("totalCustomers", customerRepository.countByBusinessId(businessId));
        summary.put("totalSuppliers", supplierRepository.countByBusinessId(businessId));
        summary.put("topProducts", computeTopProducts(sales, 5));
        summary.put("dailyRevenueTrend", dailyTrend);
        summary.put("lowStockProducts", lowStock);
        summary.put("recentSales", sales.stream().limit(5).toList());

        return summary;
    }

    public Map<String, Object> getSalesReport(Long businessId, LocalDate from, LocalDate to) {
        LocalDate startDate = from != null ? from : LocalDate.now().minusDays(30);
        LocalDate endDate = to != null ? to : LocalDate.now();

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Sale> sales = saleRepository.findByBusinessIdAndSaleDateBetweenOrderBySaleDateDesc(
                businessId, startDateTime, endDateTime);

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProfit = sales.stream()
                .map(Sale::getTotalProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgOrderValue = sales.isEmpty()
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(sales.size()), 2, RoundingMode.HALF_UP);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("from", startDate.toString());
        report.put("to", endDate.toString());
        report.put("orderCount", sales.size());
        report.put("totalRevenue", totalRevenue);
        report.put("totalProfit", totalProfit);
        report.put("averageOrderValue", avgOrderValue);
        report.put("topProducts", computeTopProducts(sales, 5));
        report.put("sales", sales);
        return report;
    }

    private List<Map<String, Object>> computeTopProducts(List<Sale> sales, int limit) {
        Map<String, Integer> qtyByProduct = new HashMap<>();
        Map<String, BigDecimal> revByProduct = new HashMap<>();

        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                qtyByProduct.merge(item.getProductName(), item.getQuantity(), Integer::sum);
                revByProduct.merge(item.getProductName(), item.getSubtotal(), BigDecimal::add);
            }
        }

        return qtyByProduct.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("productName", entry.getKey());
                    row.put("unitsSold", entry.getValue());
                    row.put("revenue", revByProduct.getOrDefault(entry.getKey(), BigDecimal.ZERO));
                    return row;
                })
                .toList();
    }
}
