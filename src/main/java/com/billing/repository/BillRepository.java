package com.billing.repository;

import com.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BillRepository extends JpaRepository<Bill, UUID> {
    Bill findByBillNumber(String billNumber);

    @Query("SELECT SUM(b.grandTotal) FROM Bill b")
    BigDecimal getTotalRevenue();

    @Query("SELECT TO_CHAR(b.billDate, 'YYYY-MM') as month, SUM(b.grandTotal) as revenue FROM Bill b GROUP BY TO_CHAR(b.billDate, 'YYYY-MM') ORDER BY month")
    List<Object[]> getRevenueByMonth();

    @Query("SELECT c.name, SUM(b.grandTotal), COUNT(b.id) FROM Bill b JOIN b.customer c GROUP BY c.id, c.name ORDER BY SUM(b.grandTotal) DESC LIMIT 5")
    List<Object[]> getTopCustomers();
}
