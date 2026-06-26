package com.dv16888.www.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.entity.CsClient;
import com.dv16888.www.entity.CustomerData;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.repository.CsClientRepository;
import com.dv16888.www.repository.CustomerDataRepository;
import com.dv16888.www.repository.CustomerServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Resolves an optional display name for {@code chat.user_message} JSON (e.g. Telegram).
 * Uses the same {@code receive} value as written to the log (RocketMQ consumer + {@code /savemessage}).
 * <ul>
 *   <li><b>Guest / unknown</b> — no {@code senderName} key is added; downstream UIs use {@code customerId} / {@code uid}.</li>
 *   <li><b>Customer</b> ({@code receive != 0} in current traffic): try {@code chat_cs_client.customer_name},
 *       then {@code customer_data.value} (plain string ≤200 chars, or JSON with name-like keys).</li>
 *   <li><b>Staff</b> ({@code receive == 0}): {@code chat_customerservice.realname} or {@code username} for {@code csid}.</li>
 * </ul>
 * All lookups are best-effort; failures return empty and never affect chat delivery.
 */
@Service
public class ChatLogSenderDisplayService {

    /** Keep log / Telegram lines readable; full id still in JSON. */
    private static final int MAX_SENDER_LABEL_LENGTH = 120;

    @Autowired
    private CsClientRepository csClientRepository;

    @Autowired
    private CustomerServiceRepository customerServiceRepository;

    @Autowired
    private CustomerDataRepository customerDataRepository;

    /**
     * @param protoReceive same as logged field {@code receive} / {@link com.dv16888.www.proto.ChatProto.ChatDTOProto#getReceive()}
     * @param customerId   derived customer id for this message (UUID string)
     * @param csid         agent id when known (0 if none)
     */
    public Optional<String> resolve(int protoReceive, String customerId, int csid) {
        try {
            if (protoReceive == 0) {
                return resolveStaff(csid);
            }
            return resolveCustomer(customerId);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private Optional<String> resolveStaff(int csid) {
        if (csid <= 0) {
            return Optional.empty();
        }
        Customerservice agent = customerServiceRepository.findFirstByCsid(csid);
        if (agent == null) {
            return Optional.empty();
        }
        if (agent.getRealname() != null && !agent.getRealname().isBlank()) {
            return Optional.of(clampLabel(agent.getRealname().trim()));
        }
        if (agent.getUsername() != null && !agent.getUsername().isBlank()) {
            return Optional.of(clampLabel(agent.getUsername().trim()));
        }
        return Optional.empty();
    }

    private Optional<String> resolveCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return Optional.empty();
        }
        CsClient cc = csClientRepository.getCsClientByCustomerId(customerId);
        if (cc != null && cc.getCustomerName() != null && !cc.getCustomerName().isBlank()) {
            return Optional.of(clampLabel(cc.getCustomerName().trim()));
        }
        CustomerData cd = customerDataRepository.findByCustomerId(customerId);
        if (cd == null || cd.getValue() == null) {
            return Optional.empty();
        }
        String v = cd.getValue().trim();
        if (v.isEmpty()) {
            return Optional.empty();
        }
        if (v.startsWith("{")) {
            try {
                JSONObject jo = JSON.parseObject(v);
                if (jo == null) {
                    return Optional.empty();
                }
                for (String k : new String[] {"name", "username", "realname", "displayName", "nickname"}) {
                    String s = jo.getString(k);
                    if (s != null && !s.isBlank()) {
                        return Optional.of(clampLabel(s.trim()));
                    }
                }
            } catch (Exception ignored) {
                // fall through
            }
            return Optional.empty();
        }
        if (v.length() <= 200) {
            return Optional.of(clampLabel(v));
        }
        return Optional.empty();
    }

    private static String clampLabel(String s) {
        if (s.length() <= MAX_SENDER_LABEL_LENGTH) {
            return s;
        }
        return s.substring(0, MAX_SENDER_LABEL_LENGTH - 1) + "…";
    }
}
