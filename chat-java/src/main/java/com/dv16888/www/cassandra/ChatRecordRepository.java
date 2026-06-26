package com.dv16888.www.cassandra;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRecordRepository extends CassandraRepository<ChatRecord, ChatRecordKey> {

	// newest message for a customer (ordered by time via rid DESC)
    ChatRecord findFirstByKeyCustomerIdOrderByKeyRidDesc(String customerId);

    // all messages for a customer, newest first
    List<ChatRecord> findAllByKeyCustomerIdOrderByKeyRidDesc(String customerId);

    // seen flag filters (keep Byte)
    @AllowFiltering
    boolean existsByKeyCustomerIdAndSeen(String customerId, Byte seen);

    @AllowFiltering
    List<ChatRecord> findAllByKeyCustomerIdAndSeenOrderByKeyRidDesc(String customerId, Byte seen);

    // fetch a specific record when you know both keys
    Optional<ChatRecord> findFirstByKeyCustomerIdAndKeyRid(String customerId, UUID rid);
}