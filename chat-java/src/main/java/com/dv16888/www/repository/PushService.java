package com.dv16888.www.repository;

public interface PushService {
    /**
     * Push to specified user
     * @param userId
     * @param msg
     */
    void pushMsgToOne(String userId,String msg, Boolean tocustomerservice);

    /**
     * Push to all users
     * @param msg
     */
    void pushMsgToAll(String msg);
}
