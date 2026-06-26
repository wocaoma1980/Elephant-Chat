package com.dv16888.www.repository;

import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Queue;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

public interface QueueRepository  extends JpaRepository<Queue,Integer> {
    //根据customerid从对列表里查询
    public Queue findFirstByCustomerid(String customerid);

    //查询排在之前的人数
    public Long countByActiveAndCreatedatLessThan(Byte active, Date createdat);

    /**
     *   query the list of queue of waiting
     *   SELECT * FROM chat_queue where active=0 order by createdat;
    * */
    public List<Queue> findByActiveAndIdentityOrderByCreatedat(Byte active, ManagerIdentity identity);
    
//    public List<Queue> findAllByActiveOrCsidOrderByCreatedatDesc(Byte active, Integer csid, Integer noId);
    public List<Queue> getAllQueueListByActiveAndIdentityOrderByCreatedatDesc(byte active, ManagerIdentity identity);
    
    public List<Queue> getAllQueueListByActiveAndIdentityAndManagershowOrderByCreatedatDesc(byte active, ManagerIdentity identity, Boolean show);
    
    public List<Queue> findAllByActiveAndCsidAndIdentityOrCsidAndIdentityOrderByCreatedatDesc(Byte active, Integer csid, ManagerIdentity m, Integer noId, ManagerIdentity m2);
//    public List<Queue> findAllByActiveAndCsidOrCsidOrderByCreatedatDesc(Byte active, Integer csid, Integer noId);
    
    public Queue findByCustomeridAndActive(String customerid, Byte Active);
    @Query(nativeQuery = true, value = "SELECT * FROM chat_queue cq WHERE cq.active = :active ORDER BY createdat DESC LIMIT :start, :end")
    public List<Queue> getAllQueueListByActiveAndLimit(byte active, int start, int end);

    @Query(nativeQuery = true, value = "SELECT * FROM chat_queue cq WHERE cq.active = :active AND cq.csid = :csid ORDER BY createdat DESC LIMIT :start, :end")
    public List<Queue> getQueueListByActiveAndCsidAndLimit(byte active, int csid,int start, int end);
    
    @Modifying
    @Transactional
    @Query("UPDATE Queue c SET c.managershow = false WHERE c.customerid = :customerid")
    int updateManagershowByCustomerId(@Param("customerid") String customerid);
}
