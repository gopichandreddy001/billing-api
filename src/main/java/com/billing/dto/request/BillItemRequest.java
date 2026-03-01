package com.billing.dto.request;

import java.math.BigDecimal;

import lombok.Data;
@Data
public class BillItemRequest {
    String companyName;
    String itemName;
    int quantity;
    BigDecimal unitPrice;
}
