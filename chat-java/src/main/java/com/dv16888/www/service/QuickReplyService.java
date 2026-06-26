package com.dv16888.www.service;

import com.dv16888.www.DemoApplication;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.QuickReply;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.QuickReplyRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuickReplyService {
	static Logger logger = LogManager.getLogger(QuickReplyService.class);
    @Autowired
    private QuickReplyRepository quickReplyRepository;

    @Autowired
    private ManagerIdentityRepository identityRepository;
    public List<QuickReply> listAll(){
        return quickReplyRepository.findAll();
    }
    public List<QuickReply> listAllByChannel(String channel){
    	ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
        return quickReplyRepository.findAllByIdentity(identity).orElse(null);
    }
    public void save(QuickReply quickReply, String channel) {
    	ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
    	quickReply.setIdentity(identity);
        quickReplyRepository.save(quickReply);
    }

    public QuickReply getById(Integer qid) {
        return quickReplyRepository.findById(qid).get();
    }

    public String delete(Integer qid) {
        quickReplyRepository.deleteById(qid);
        return "Quick Reply has been delete!" + qid;
    }

    public List<QuickReply> getListZhByPaging(int start, int end, String channel){
    	ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
    	List<QuickReply> listreply = quickReplyRepository.getQuickReplyByIdentityWithPaging(identity.getId(), start, end);
    	logger.info(listreply);
        return listreply;
    }
    public List<QuickReply> getListEnByPaging(int start, int end, String channel){
    	ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
    	List<QuickReply> listreply = quickReplyRepository.getQuickReplyByIdentityWithPaging(identity.getId(), start, end);
    	logger.info(listreply);
        return listreply;
    }
}
