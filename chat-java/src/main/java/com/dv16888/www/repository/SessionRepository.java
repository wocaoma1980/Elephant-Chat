package com.dv16888.www.repository;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dv16888.www.entity.Session;

public interface SessionRepository extends JpaRepository<Session, Integer>{
	public Optional<List<Session>> findAllByCustomerid(String customerid);
	public Optional<List<Session>> findAllByCustomeridAndAccess(String customerid, Boolean access);
	
	public Optional<Session> findFirstByChannelId(String channelId);
	
	@Modifying
    @Transactional
    @Query("UPDATE Session c SET c.access = false WHERE c.customerid = :customerid")
    int updateAccessFalseByCustomerId(@Param("customerid") String customerid);
	
	List<Session> findByCustomeridAndKickedFalse(String customerid);
	
	@Modifying
    @Transactional
    @Query("UPDATE Session s SET s.kicked = true WHERE s.customerid = :customerid")
    int updateKickedByCustomerid(String customerid);

}


