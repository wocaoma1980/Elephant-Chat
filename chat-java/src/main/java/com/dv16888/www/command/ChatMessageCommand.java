package com.dv16888.www.command;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.ChatMessageFunction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ChatMessageCommand implements Command {


    private ChatMessageFunction chatFunction;

    @Override
    public void executeCommand() {
    	chatFunction.sendmessage();
    }
}
