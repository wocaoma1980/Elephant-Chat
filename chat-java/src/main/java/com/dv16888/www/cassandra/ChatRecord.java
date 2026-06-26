package com.dv16888.www.cassandra;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.cassandra.core.mapping.*;
import org.springframework.data.cassandra.core.mapping.CassandraType.Name;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table("chat_records")
@Data
@AllArgsConstructor
public class ChatRecord {

    @PrimaryKey
    private ChatRecordKey key;

    @Column("chattime")
    private Instant chattime;              // for display; not part of key

    @Column("csid")
    private Integer csid;

    @CassandraType(type = CassandraType.Name.BLOB)
    private byte[] content;

    @CassandraType(type = CassandraType.Name.TINYINT)
    private Byte seen;                     // keep Byte like your JPA code

    private String ipaddress;

    @CassandraType(type = CassandraType.Name.TINYINT)
    private Byte receive;                  // keep Byte

    private String type;

    @Column("identity_id")
    private UUID identityId;

    public ChatRecord() {}

}
