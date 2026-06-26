package com.dv16888.www.vo;

import java.util.Date;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MessageRecord {
    private Byte receive;
    private String content;
    private String type;
    private String chattime;
    private String channelId;
    private Date sorttime;
    private UUID rid;
    private String sender;
}
