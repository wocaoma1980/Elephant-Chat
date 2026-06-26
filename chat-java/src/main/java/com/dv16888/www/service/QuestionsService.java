package com.dv16888.www.service;

import com.dv16888.www.entity.Questions;
import com.dv16888.www.repository.QuestionsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionsService {

    @Autowired
    private QuestionsRepository repository;

    public List<Questions> listAll(){
        return repository.findAll();
    }

    public void save(Questions questions){
        repository.save(questions);
    }

    public Questions getById(int qid) {
        return repository.findById(qid).get();
    }

    public String delete(int qid){
        repository.deleteById(qid);
        return "Questions has been delete!" + qid;
    }
}
