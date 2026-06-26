package com.dv16888.www.command;

import org.springframework.beans.factory.annotation.Autowired;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.LeaveFunction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveCommand implements Command {
	@Autowired
    private LeaveFunction leaveFunction;
    @Override
    public void executeCommand() {
        leaveFunction.leave();
    }
}
