package com.dv16888.www.commandpattern;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Component
public class InvokerImplementor implements Invoker {

    public InvokerImplementor(Command command ) {
        super();
    }
    @Override
    public void invokerCommand(Command cmd) {
        cmd.executeCommand();
    }
}
