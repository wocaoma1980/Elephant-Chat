package com.dv16888.www.service;

import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.entity.CsClient;
import com.dv16888.www.entity.Queue;
import com.dv16888.www.entity.Visit;
import com.dv16888.www.repository.CsClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CsClientService {
    @Autowired
    private CsClientRepository csClientRepository;

    @Autowired
    private VisitService visitService;

    public CsClient insertUpdate(CsClient csClient){
        return csClientRepository.save(csClient);
    }

    public CsClient getByClientId(String customerId){
        return csClientRepository.getCsClientByCustomerId(customerId);
    }

    public void saveWhenJoin(Queue queue){
        CsClient csClient = csClientRepository.getCsClientByCustomerId(queue.getCustomerid());
        if(csClient == null){
            csClient = new CsClient();
            csClient.setCsId(queue.getCsid());
            csClient.setCustomerId(queue.getCustomerid());
            Visit visit = visitService.findFirstByCustomerid(queue.getCustomerid());
            JSONObject jsonObject = JSONObject.parseObject(visit.getContent());
            csClient.setCustomerName(jsonObject.getString("real_name"));
            csClientRepository.save(csClient);
        }
    }

    public List<CsClient> getCsClientsByCsId(int csId){
        return csClientRepository.getAllByCsId(csId);
    }

    public CsClient getClientByIdOrName(String customerId, String name){
        return csClientRepository.findFirstByCustomerIdOrCustomerName(customerId, name);
    }
    
    public CsClient getClientByName(String name){
        return csClientRepository.findFirstByCustomerName(name);
    }

    public List<CsClient> getAllClientByNameAndCsid(String name, int csid){
        return csClientRepository.getAllByCustomerNameIsContainingAndCsId(name, csid);
    }

    public List<CsClient> getAllClientByName(String name){
        return csClientRepository.getAllByCustomerNameIsContaining(name);
    }
}
