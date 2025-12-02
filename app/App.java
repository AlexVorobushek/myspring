package app;

import app.src.controller.Client;
import core.context.ApplicationContext;

public class App {
    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext("app");

        Client client = context.getBean(Client.class);
        client.startConsole();
    }
}
