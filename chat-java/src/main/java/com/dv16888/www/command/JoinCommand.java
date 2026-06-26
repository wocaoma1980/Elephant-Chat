package com.dv16888.www.command;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.JoinFunction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class JoinCommand implements Command{

	@Autowired
	private JoinFunction joinFunction;
	@Override
	public void executeCommand() {
		joinFunction.join();
		
	}

}
