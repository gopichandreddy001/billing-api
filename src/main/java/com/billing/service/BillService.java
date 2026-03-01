package com.billing.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.billing.dto.request.CreateBillRequest;
import com.billing.dto.response.ApiResponse;
import com.billing.dto.response.BillItemResponse;
import com.billing.dto.response.BillResponse;
import com.billing.dto.response.DashboardResponse;
import com.billing.dto.response.MonthlyRevenueResponse;
import com.billing.dto.response.TopCompanyResponse;
import com.billing.dto.response.TopCustomerResponse;
import com.billing.entity.Bill;
import com.billing.entity.BillItem;
import com.billing.entity.Company;
import com.billing.entity.Customer;
import com.billing.exception.BillException;
import com.billing.repository.BillItemRepository;
import com.billing.repository.BillRepository;
import com.billing.repository.CompanyRepository;
import com.billing.repository.CustomerRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final BillItemRepository billItemRepository;
    private final SmsService smsService;

    private String normalizePhoneNumber(String number) {
        String cleaned = number.replaceAll("[\\s\\-().]+", "");
        if (cleaned.startsWith("+")) {
            return cleaned;
        }
        if (cleaned.startsWith("0")) {
            cleaned = cleaned.substring(1);
        }
        if (cleaned.startsWith("91") && cleaned.length() == 12) {
            return "+" + cleaned;
        }
        return "+91" + cleaned;
    }

    @Transactional
    public ApiResponse createBill(CreateBillRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BillException("Bill must have at least one item");
        }
        var normalizedNumber = normalizePhoneNumber(request.getMobileNumber());
        var customer = customerRepository.findByMobileNumber(normalizedNumber);
        if (customer == null) {
            Customer newCustomer = new Customer();
            newCustomer.setName(request.getCustomerName());
            newCustomer.setMobileNumber(normalizedNumber);
            customer = customerRepository.save(newCustomer);
        } else if (!customer.getName().equalsIgnoreCase(request.getCustomerName())) {
            customer.setName(request.getCustomerName());
            customer = customerRepository.save(customer);
        }
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (var item : request.getItems()) {
            var company = companyRepository.findByName(item.getCompanyName());
            if (company == null) {
                Company newCompany = new Company();
                newCompany.setName(item.getCompanyName());
                company = companyRepository.save(newCompany);
            }
            grandTotal = grandTotal.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        long count = billRepository.count() + 1;
        String billNumber = String.format("BILL-%d-%05d", LocalDate.now().getYear(), count);
        Bill bill = new Bill();
        bill.setBillNumber(billNumber);
        bill.setCustomer(customer);
        bill.setBillDate(request.getBillDate());
        bill.setGrandTotal(grandTotal);
        bill = billRepository.save(bill);
        for (var item : request.getItems()) {
            var company = companyRepository.findByName(item.getCompanyName());
            var billItem = new BillItem();
            billItem.setBill(bill);
            billItem.setCompany(company);
            billItem.setItemName(item.getItemName());
            billItem.setQuantity(item.getQuantity());
            billItem.setUnitPrice(item.getUnitPrice());
            billItem.setSubTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            billItemRepository.save(billItem);      
        }
        try {
            smsService.sendBillSms(
            normalizedNumber,
            request.getCustomerName(),
            billNumber,
            grandTotal
            );
        } catch (Exception e) {
            System.err.println("SMS failed: " + e.getMessage());
        }
        ApiResponse response = new ApiResponse();
        response.setMessage("Bill created successfully");
        response.setBillNumber(billNumber);
        return response;
    }

    public void deleteBill(UUID id) {
        Bill bill = billRepository.findById(id)
            .orElseThrow(() -> new BillException("Bill not found with id: " + id));
        billItemRepository.deleteAll(billItemRepository.findByBill(bill));
        billRepository.delete(bill);
    }

    public List<BillResponse> getAllBills() {
    return billRepository.findAll().stream().map(bill -> {
        BillResponse response = new BillResponse();
        response.setId(bill.getId());
        response.setBillNumber(bill.getBillNumber());
        response.setCustomerName(bill.getCustomer().getName());
        response.setMobileNumber(bill.getCustomer().getMobileNumber());
        response.setBillDate(bill.getBillDate());
        response.setGrandTotal(bill.getGrandTotal());
        response.setCreatedAt(bill.getCreatedAt());
        return response;
    }).toList();
    }

    public DashboardResponse getDashboard() {
        DashboardResponse dashboard = new DashboardResponse();

        BigDecimal totalRevenue = billRepository.getTotalRevenue();
        long totalBills = billRepository.count();
        long totalCustomers = customerRepository.count();

        dashboard.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        dashboard.setTotalBills(totalBills);
        dashboard.setTotalCustomers(totalCustomers);
        dashboard.setAverageBillValue(totalBills > 0
            ? dashboard.getTotalRevenue().divide(BigDecimal.valueOf(totalBills), 2, java.math.RoundingMode.HALF_UP)
            : BigDecimal.ZERO);

        dashboard.setRevenueByMonth(
            billRepository.getRevenueByMonth().stream()
                .map(row -> new MonthlyRevenueResponse((String) row[0], (BigDecimal) row[1]))
                .toList()
        );

        dashboard.setTopCustomers(
            billRepository.getTopCustomers().stream()
                .map(row -> new TopCustomerResponse((String) row[0], (BigDecimal) row[1], ((Number) row[2]).longValue()))
                .toList()
        );

        dashboard.setTopCompanies(
            billItemRepository.getTopCompanies().stream()
                .map(row -> new TopCompanyResponse((String) row[0], (BigDecimal) row[1]))
                .toList()
        );

        return dashboard;
    }

    public BillResponse getBillByNumber(String billNumber) {
        Bill bill = billRepository.findByBillNumber(billNumber);
        if(bill == null) {
            throw new BillException("Bill not found with number: " + billNumber);
        }
        BillResponse response = new BillResponse();
        response.setBillNumber(bill.getBillNumber());
        response.setCustomerName(bill.getCustomer().getName());
        response.setMobileNumber(bill.getCustomer().getMobileNumber());
        response.setBillDate(bill.getBillDate());
        response.setGrandTotal(bill.getGrandTotal());
        response.setCreatedAt(bill.getCreatedAt());
        List<BillItemResponse> items = billItemRepository.findByBill(bill).stream().map(billItem -> {
            BillItemResponse itemResponse = new BillItemResponse();
            itemResponse.setCompanyName(billItem.getCompany().getName());
            itemResponse.setItemName(billItem.getItemName());
            itemResponse.setQuantity(billItem.getQuantity());
            itemResponse.setUnitPrice(billItem.getUnitPrice());
            itemResponse.setSubTotal(billItem.getSubTotal());
            return itemResponse;
        }).toList();
        response.setItems(items);
        return response;
    }
}
