package net.ytpanel.task;

import net.ytpanel.common.YTPanelServer;
import net.ytpanel.exception.TaskExecutionFailureException;
import net.ytpanel.utils.Utils;

import java.util.function.BiConsumer;

public enum TaskBuiltinOperation {
    SLEEP("sleep", (args, server) -> {
        if(args.length < 1) {
            throw new TaskExecutionFailureException("Missing sleep millisecond parameter.");
        }

        String msStr = args[0];
        if(!Utils.isNumeric(msStr)) {
            throw new TaskExecutionFailureException("Invalid sleep millisecond parameter.");
        }

        long ms = Long.parseLong(msStr);
        if(ms <= 0) {
            throw new TaskExecutionFailureException("Invalid sleep millisecond parameter.");
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }),
    RESTART_SERVER("restart", (args, server) -> {
        server.sendServerCommand("ytpanel restart-server");
    });

    private final String name;
    private final BiConsumer<String[], YTPanelServer> operation;

    TaskBuiltinOperation(String name, BiConsumer<String[], YTPanelServer> operation) {
        this.name = name;
        this.operation = operation;
    }

    public void execute(String[] args, YTPanelServer server) {
        operation.accept(args, server);
    }

    @Override
    public String toString() {
        return name;
    }

    public static TaskBuiltinOperation fromString(String name) throws IllegalArgumentException {
        switch(name) {
            case "sleep" -> { return SLEEP; }
            case "restart" -> { return RESTART_SERVER; }
        }
        throw new IllegalArgumentException("Unknown builtin operation '"+ name +"'.");
    }
}
