package com.dv16888.www.cassandra;

import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.*;

@PrimaryKeyClass
@Data
public class ChatRecordKey {

    @PrimaryKeyColumn(name = "customerid", type = PrimaryKeyType.PARTITIONED)
    private String customerId;

   

    @PrimaryKeyColumn(name = "rid", type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID rid;

    public ChatRecordKey() {}
    public ChatRecordKey(String customerId, UUID rid) {
        this.customerId = customerId;
        this.rid = rid;
    }
    // getters/setters...
}
