package com.dv16888.www.repository;

import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Integer> {

    public Visit findFirstByCustomerid(String customerid);

}
