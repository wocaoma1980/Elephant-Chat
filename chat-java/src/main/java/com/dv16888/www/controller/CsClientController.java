package com.dv16888.www.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.entity.CsClient;
import com.dv16888.www.service.CsClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class CsClientController {
    @Autowired
    private CsClientService csClientService;

    @GetMapping("/csidbycustomerid/{customerId}")
    public String customerServiceByCustomerId(@PathVariable("customerId") String customerId){
        CsClient csClient = csClientService.getByClientId(customerId);
        if(csClient == null){
        	
            return "{\"csid\": 0}";
        }else {
            return "{\"csid\": "+csClient.getCsId()+"}";
        }
    }

    @CrossOrigin
    @PostMapping("/createcsclient")
    public String createCsClient(@RequestBody JSONObject jsonParam){
//        System.out.println(jsonParam.toJSONString());
        CsClient csClient  = JSON.parseObject(jsonParam.toJSONString(), CsClient.class);
        CsClient dbClient = csClientService.getByClientId(csClient.getCustomerId());
        if(dbClient != null){
            csClient.setCscid(dbClient.getCscid());
        }
        csClientService.insertUpdate(csClient);
        return "{ \"status\": \"Success\" }";
    }
}
