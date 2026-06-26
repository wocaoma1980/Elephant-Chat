package com.dv16888.www.command;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.BackendSocketFunction;
import com.dv16888.www.receiver.FrontendSocketFunction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor

@NoArgsConstructor
@Data
public class FrontendSocketCommand implements Command{
	private FrontendSocketFunction frontendSocketFunction;
	public void executeCommand() {
		frontendSocketFunction.sendFromFrontend();
    }
}
