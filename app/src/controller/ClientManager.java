package app.src.controller;

import core.annotations.ApplicationContextAware;
import core.annotations.Component;
import core.context.ApplicationContext;
import app.src.Mediator;

@Component
public class ClientManager implements Mediator<Client, String>, ApplicationContextAware {
    private Client client;
    private ApplicationContext context;

    @Override
    public void notify(Client sender, String message) {
        if ("change".equals(message)) {
            client = context.getBean(Client.class);
            client.startConsole();
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext ctx) {
        this.context = ctx;
    }

}
