package com.billing.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class DashboardResponse {
    BigDecimal totalRevenue;
    long totalBills;
    long totalCustomers;
    BigDecimal averageBillValue;
    List<MonthlyRevenueResponse> revenueByMonth;
    List<TopCustomerResponse> topCustomers;
    List<TopCompanyResponse> topCompanies;
}
