package com.dv16888.www.controller;

import com.dv16888.www.entity.NoteBook;
import com.dv16888.www.entity.SystemTitle;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.service.NoteBookService;
import com.dv16888.www.service.SystemTitleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

@Controller
public class NoteBookController {

    @Autowired
    private SystemTitleService systemTitleService;

    @Autowired
    private NoteBookService noteBookService;

    @GetMapping("/notebook")
    public String noteBook(Model model, NoteBook noteBook){
        SystemTitle systemTitle = systemTitleService.getSystemTitle();
        model.addAttribute("title", systemTitle.getTitle());
        return "notebook/notebook";
    }

    @PostMapping("/notebook/create")
    public String createNotebook(@Valid NoteBook noteBook, BindingResult result){

        if(result.hasErrors()){
            return "notebook/notebook";
        }
        noteBookService.createUpdate(noteBook);
        return "redirect:/";
    }

    @GetMapping("/notebook-list")
    public String noteBookList(@RequestParam(value = "pageNumber", required = false, defaultValue = "1") int pageNumber,
                               @RequestParam(value = "size", required = false, defaultValue = "10") int size, Model model, @AuthenticationPrincipal CustomUserDetails customUserDetails){

                                
        String langvalue = customUserDetails.getIdentity().getLang();
        if(langvalue == null || langvalue.equals("zh")) {
            model.addAttribute("quickreplytitle", "在线客服系统");
            model.addAttribute("quickreply", "快速回复");
            model.addAttribute("qrusername", "客服用户名");
            model.addAttribute("systemtitle", "系统标题");
            model.addAttribute("messageboard", "留言板");
            model.addAttribute("record", "记录");
            model.addAttribute("welcomemessage", "欢迎语");
            model.addAttribute("logout", "登出");
            String username = "在线客服系统 " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);

        }
    	else if(langvalue.equals("mm")) {
           
            model.addAttribute("quickreplytitle", "အွန်လိုင်းဝန်ဆောင်မှုစနစ်");
            model.addAttribute("quickreply", "စာတိုများမြန်ဆန်စွာပို့ရန်");
            model.addAttribute("qrusername", "ဝန်ဆောင်မှုပေးသူနာမည်");
            model.addAttribute("systemtitle", "ဝန်ဆောင်မှုစနစ်ခေါင်းစဉ်");
            model.addAttribute("messageboard", "မက်ဆေ့ချ်");
            model.addAttribute("record", "မှတ်တမ်း");
            model.addAttribute("welcomemessage", "ကြိုဆိုပါ၏ မက်ဆေ့ချ်");
            model.addAttribute("logout", "ထွက်မည်");
            String username = "အွန်လိုင်းဝန်ဆောင်မှုစနစ် " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);
       
              
            }else if(langvalue.equals("stzh")) {
                model.addAttribute("quickreplytitle", "在线客服系统");
                model.addAttribute("quickreply", "快速回复");
                model.addAttribute("qrusername", "客服用户名");
                model.addAttribute("systemtitle", "系统标题");
                model.addAttribute("messageboard", "留言板");
                model.addAttribute("record", "记录");
                model.addAttribute("welcomemessage", "欢迎语");
                model.addAttribute("logout", "登出");
                String username = "在线客服系统 " + customUserDetails.getUsername(); 
                model.addAttribute("username", username);
    
            	
            }else if(langvalue.equals("ssozh")) {
                model.addAttribute("quickreplytitle", "在线客服系统");
                model.addAttribute("quickreply", "快速回复");
                model.addAttribute("qrusername", "客服用户名");
                model.addAttribute("systemtitle", "系统标题");
                model.addAttribute("messageboard", "留言板");
                model.addAttribute("record", "记录");
                model.addAttribute("welcomemessage", "欢迎语");
                model.addAttribute("logout", "登出");
                String username = "在线客服系统 " + customUserDetails.getUsername(); 
                model.addAttribute("username", username);
            }
    	else  {
            model.addAttribute("quickreplytitle", "Online customer service system");
            model.addAttribute("quickreply", "Quick Reply");
            model.addAttribute("qrusername", "Customer Service Username");
            model.addAttribute("systemtitle", "System Title");
            model.addAttribute("messageboard", "Message Board");
            model.addAttribute("record", "Record");
            model.addAttribute("welcomemessage", "Welcome Message");
            model.addAttribute("signout", "Sign Out");
            String username = "Online customer service system " + customUserDetails.getUsername(); 
            model.addAttribute("username", username);
            

        }
        String username = "在线客服系统 " + customUserDetails.getUsername(); 
        model.addAttribute("notebookList", noteBookService.getAllNoteBook(pageNumber, size));
        model.addAttribute("username", username);
        return "notebook/notebook_list";
    }

    @GetMapping("/notebook-delete/{id}")
    public String deleteNoteBook(@PathVariable("id") int id){
        noteBookService.deleteNoteBook(id);
        return "redirect:/notebook-list";
    }

    @GetMapping("/notebook-view/{id}")
    public String viewNoteBook(@PathVariable("id") int id, Model model){
        model.addAttribute("noteBook", noteBookService.getNoteBook(id));
        return "notebook/notebook-view";
    }

}
