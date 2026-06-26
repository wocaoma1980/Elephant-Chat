package com.dv16888.www.command;

import org.springframework.beans.factory.annotation.Autowired;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.BackendSocketFunction;
import com.dv16888.www.receiver.ChatMessageSocketFunction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class BackendSocketCommand implements Command{
	@Autowired
    private BackendSocketFunction backendSocketFunction;

    public void executeCommand() {
    	backendSocketFunction.sendBackend();
    }
}
