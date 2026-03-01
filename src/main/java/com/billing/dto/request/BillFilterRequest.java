package com.billing.dto.request;

import java.time.LocalDate;

import lombok.Data;
@Data
public class BillFilterRequest {
    String customerName;
    String companyName;
    LocalDate fromDate;
    LocalDate toDate;
}
