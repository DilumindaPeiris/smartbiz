package com.smartbiz.service;

import com.smartbiz.dto.erp.SaleRequest;
import com.smartbiz.entity.*;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.*;
import com.smartbiz.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles recording sales inside a single database transaction:
 * 1. Validates stock for every item
 * 2. Deducts product stock quantities
 * 3. Calculates total revenue and gross profit
 * 4. Automatically generates an Invoice
 * 5. Automatically logs an INCOME transaction
 */
@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final TenantHelper tenantHelper;

    public SaleService(
            SaleRepository saleRepository,
            InvoiceRepository invoiceRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository,
            TenantHelper tenantHelper
    ) {
        this.saleRepository = saleRepository;
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.tenantHelper = tenantHelper;
    }

    public List<Sale> listSales(CustomUserDetails user) {
        return saleRepository.findByBusinessIdOrderBySaleDateDesc(tenantHelper.requireBusinessId(user));
    }

    public List<Invoice> listInvoices(CustomUserDetails user) {
        return invoiceRepository.findByBusinessIdOrderByIssuedAtDesc(tenantHelper.requireBusinessId(user));
    }

    public Invoice getInvoice(CustomUserDetails user, Long invoiceId) {
        Long businessId = tenantHelper.requireBusinessId(user);
        return invoiceRepository.findByIdAndBusinessId(invoiceId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
    }

    @Transactional
    public Invoice createSale(CustomUserDetails user, SaleRequest request) {
        Business business = tenantHelper.requireBusiness(user);
        Long businessId = business.getId();

        Sale sale = new Sale();
        sale.setBusiness(business);
        sale.setSaleDate(LocalDateTime.now());
        sale.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod().toUpperCase() : "CASH");
        sale.setNotes(request.getNotes());

        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findByIdAndBusinessId(request.getCustomerId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
            sale.setCustomer(customer);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;

        for (SaleRequest.SaleItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findByIdAndBusinessId(itemReq.getProductId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: ID " + itemReq.getProductId()));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for '" + product.getName() + "'. Available: " + product.getStockQuantity());
            }

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            BigDecimal qty = BigDecimal.valueOf(itemReq.getQuantity());
            BigDecimal subtotal = product.getSellingPrice().multiply(qty);
            BigDecimal itemCost = product.getCostPrice().multiply(qty);
            BigDecimal itemProfit = subtotal.subtract(itemCost);

            SaleItem saleItem = new SaleItem();
            saleItem.setProduct(product);
            saleItem.setProductName(product.getName());
            saleItem.setQuantity(itemReq.getQuantity());
            saleItem.setUnitPrice(product.getSellingPrice());
            saleItem.setCostPrice(product.getCostPrice());
            saleItem.setSubtotal(subtotal);
            sale.addItem(saleItem);

            totalAmount = totalAmount.add(subtotal);
            totalProfit = totalProfit.add(itemProfit);
        }

        sale.setTotalAmount(totalAmount);
        sale.setTotalProfit(totalProfit);
        sale = saleRepository.save(sale);

        // Auto-generate Invoice
        long nextSeq = invoiceRepository.countByBusinessId(businessId) + 1;
        String invoiceNumber = String.format("INV-%d-%d-%04d", LocalDate.now().getYear(), businessId, nextSeq);

        Invoice invoice = new Invoice();
        invoice.setBusiness(business);
        invoice.setSale(sale);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setStatus(request.getInvoiceStatus() != null ? request.getInvoiceStatus().toUpperCase() : "PAID");
        invoice.setTotalAmount(totalAmount);
        invoice = invoiceRepository.save(invoice);

        // Auto-record daily INCOME transaction if invoice is PAID
        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
            Transaction incomeTx = new Transaction();
            incomeTx.setBusiness(business);
            incomeTx.setType("INCOME");
            incomeTx.setCategory("Sales");
            incomeTx.setAmount(totalAmount);
            incomeTx.setTransactionDate(LocalDate.now());
            incomeTx.setDescription("Auto-logged from " + invoiceNumber);
            transactionRepository.save(incomeTx);
        }

        return invoice;
    }

    @Transactional
    public Invoice updateInvoiceStatus(CustomUserDetails user, Long invoiceId, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!normalized.equals("PAID") && !normalized.equals("UNPAID")) {
            throw new IllegalArgumentException("Invoice status must be PAID or UNPAID");
        }
        Invoice invoice = getInvoice(user, invoiceId);
        invoice.setStatus(normalized);
        return invoiceRepository.save(invoice);
    }
}
