package com.billing.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopCustomerResponse {
    String customerName;
    BigDecimal totalSpend;
    long billCount;
}
