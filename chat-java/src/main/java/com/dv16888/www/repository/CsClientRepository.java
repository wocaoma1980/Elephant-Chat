package com.dv16888.www.repository;

import com.dv16888.www.entity.CsClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CsClientRepository extends JpaRepository<CsClient, Integer> {
    CsClient getCsClientByCustomerId(String customerId);
    List<CsClient> getAllByCsId(int csId);
    CsClient findFirstByCustomerIdOrCustomerName(String customerId, String customerName);
    CsClient findFirstByCustomerName(String customerName);
    List<CsClient> getAllByCustomerNameIsContainingAndCsId(String name, int csid);
    List<CsClient> getAllByCustomerNameIsContaining(String name);
}
