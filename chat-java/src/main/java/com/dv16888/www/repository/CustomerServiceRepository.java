package com.dv16888.www.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.ManagerIdentity;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerServiceRepository extends JpaRepository<Customerservice, Integer> {
    Customerservice findByUsername(String userName);
    List<Customerservice> findByActive(Byte active);
    int countByActive(byte active);
    Customerservice findFirstByCsid(Integer id);

    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = "delete from chat_customerservice where csid = :csid")
    void deleteUserById(int csid);
    
    List<Customerservice> findCsidByActive(Byte active);
    
    List<Customerservice> findByActiveAndIdentity(Byte active, ManagerIdentity identity);
    
    Optional<List<Customerservice>> findByIdentity(ManagerIdentity identity);
    
    @Query("SELECT c.username FROM Customerservice c WHERE c.csid = :csid")
    String findUsernameByCsid(@Param("csid") Integer csid);
}
