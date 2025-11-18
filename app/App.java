package app;

import app.src.service.PersonService;
import core.ApplicationContext;

public class App {
    public static void main(String[] args) {
        ApplicationContext context = new ApplicationContext("app");

        System.out.println(context);

        PersonService personService = context.getBean(PersonService.class);
        personService.createWithName("阿明");
        System.out.println(personService.getAllPersonsWichNameStartWithSubstring("阿"));
    }
}
