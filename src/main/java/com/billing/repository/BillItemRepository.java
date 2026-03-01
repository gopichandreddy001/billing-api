package com.billing.repository;

import com.billing.entity.Bill;
import com.billing.entity.BillItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface BillItemRepository extends JpaRepository<BillItem, UUID> {
    List<BillItem> findByBill(Bill bill);

    @Query("SELECT c.name, SUM(bi.subTotal) FROM BillItem bi JOIN bi.company c GROUP BY c.id, c.name ORDER BY SUM(bi.subTotal) DESC LIMIT 5")
    List<Object[]> getTopCompanies();
}
