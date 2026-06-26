package com.dv16888.www.service;

import com.dv16888.www.entity.SystemTitle;
import com.dv16888.www.repository.SystemTitleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SystemTitleService {
    @Autowired
    private SystemTitleRepository systemTitleRepository;

    public SystemTitle createAndUpdateTitle(String title){
        SystemTitle systemTitle = systemTitleRepository.getOne(1);
        systemTitle.setTitle(title);
        SystemTitle sysTitle = systemTitleRepository.save(systemTitle);
        return sysTitle;
    }

    public SystemTitle getSystemTitle(){
        return  systemTitleRepository.getOne(1);
    }
}
