package com.dv16888.www.model;

public class SendMessage {
    private String uid;
    private String touid;
    private String content;
    private String type;
    private String chattime;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
    
    public String getTouid() {
        return touid;
    }
    
    public void setTouid(String touid) {
        this.touid = touid;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public void setChattime(String chattime){
        this.chattime = chattime;
    }
    
    public String getChattime(){
        return chattime;
    }
}
