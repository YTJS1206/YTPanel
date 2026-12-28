package net.ytpanel.paper_helper;

public interface TaskRunner {
    void runTask(Runnable task);
    void runTaskSync(Runnable task);
}
