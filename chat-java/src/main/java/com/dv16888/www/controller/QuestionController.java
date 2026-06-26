package com.dv16888.www.controller;

import com.alibaba.fastjson.JSONObject;
import com.dv16888.www.entity.Questions;
import com.dv16888.www.service.QuestionsService;
import com.dv16888.www.service.QueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/questions")
public class QuestionController {

    @Autowired
    private QuestionsService questionsService;

    @GetMapping("/jsonlist")
    public String getAllQuestions(){
        List<Questions> questionsList = questionsService.listAll();
        return JSONObject.toJSONString(questionsList);
    }

}
