package com.dv16888.www.command;

import com.dv16888.www.commandpattern.Command;
import com.dv16888.www.receiver.ChatMessageSocketFunction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChatMessageSocketCommand implements Command {

    @Autowired
    private ChatMessageSocketFunction chatMessageSocketFunction;

    public void executeCommand() {
        chatMessageSocketFunction.chatmessagesocket();
    }
}
