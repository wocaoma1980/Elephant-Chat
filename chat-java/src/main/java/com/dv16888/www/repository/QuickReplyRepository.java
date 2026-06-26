package com.dv16888.www.repository;

import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.QuickReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface QuickReplyRepository extends JpaRepository<QuickReply, Integer> {

    @Query(nativeQuery = true, value = "SELECT * from chat_quickreply q where q.identity_id=:identity LIMIT :start, :end ")
    public List<QuickReply> getQuickReplyByIdentityWithPaging(Integer identity, int start, int end);
    
    public Optional<List<QuickReply>> findAllByIdentity(ManagerIdentity managerIdentity); 
    
    

}
