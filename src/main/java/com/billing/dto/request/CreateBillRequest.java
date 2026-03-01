package com.billing.dto.request;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class CreateBillRequest {
    String customerName;
    String mobileNumber;
    LocalDate billDate;
    List<BillItemRequest> items;
}
