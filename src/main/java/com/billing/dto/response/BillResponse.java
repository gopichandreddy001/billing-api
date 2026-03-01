package com.billing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class BillResponse {
    UUID id;
    String billNumber;
    String customerName;
    String mobileNumber;
    LocalDate billDate;
    BigDecimal grandTotal;
    LocalDateTime createdAt;
    List<BillItemResponse> items;
}
