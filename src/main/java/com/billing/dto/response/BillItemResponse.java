package com.billing.dto.response;

import java.math.BigDecimal;

import lombok.Data;
@Data
public class BillItemResponse {
    String companyName;
    String itemName;
    int quantity;
    BigDecimal unitPrice;
    BigDecimal subTotal;
}
