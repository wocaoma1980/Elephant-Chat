package com.dv16888.www.repository;

import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Records;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecordsRepository extends JpaRepository<Records,Integer> {

    //根据customerid从对列表里查询
//    public Records findFirstByCustomerid(String customerid);
//    public List<Records> findAllByCustomerid(String customerid);
//    boolean existsRecordsByCustomeridAndSeen(String customerid, byte seen);
//    public List<Records> findAllByCustomeridAndSeen(String customerId, byte seen);

}
