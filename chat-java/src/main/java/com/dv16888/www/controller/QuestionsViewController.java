package com.dv16888.www.controller;

import com.dv16888.www.entity.Questions;
import com.dv16888.www.service.QuestionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/questions")
public class QuestionsViewController {

    @Autowired
    private QuestionsService service;

    @GetMapping("/list")
    public String viewHomePage(Model model){
        List<Questions> questionsList = service.listAll();
        model.addAttribute("questionsList", questionsList);
        return "question/list_questions";
    }

    @GetMapping("/new")
    public String add(Model model){
        model.addAttribute("questions", new Questions());
        return "question/new_questions";
    }
    

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String saveQuestions(@ModelAttribute("questions") Questions questions){
        service.save(questions);
        return "redirect:/questions/list";
    }

    @RequestMapping(value = "/edit/{qid}", method = RequestMethod.GET)
    public ModelAndView editQuestions(@PathVariable(name = "qid") int qid){
        ModelAndView mav = new ModelAndView("question/new_questions");
        Questions ques = service.getById(qid);
        mav.addObject("questions", ques);
        return mav;
    }

    @RequestMapping("/delete/{qid}")
    public String deleteQuestions(@PathVariable(name = "qid") int qid){
        service.delete(qid);
        return "redirect:/questions/list";
    }
}
