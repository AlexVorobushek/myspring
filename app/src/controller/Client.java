package app.src.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.UUID;

import app.src.Mediator;
import app.src.service.Drawer;
import app.src.service.PersonService;
import core.annotations.Autowired;
import core.annotations.Component;
import core.annotations.PostConstruct;
import core.annotations.Scope;

@Component
@Scope("prototype")
public class Client{
    private final UUID id = UUID.randomUUID();
    @Autowired
    private Mediator mediator;

    @Autowired
    PersonService service;
    @Autowired
    private Drawer drawer;

    BufferedReader reader;

    public void startConsole() {
        while (true) {
            try {
            System.out.print("> ");
            String line = reader.readLine();
            if (line == null) continue;
            else if (line.equalsIgnoreCase("exit")) break;
            else if (line.equalsIgnoreCase("help")) System.out.println("""
                    Commands:
                    exit to exit
                    get all to get all
                    start with go get all with starting as
                    new <name> to create new
                    delete <uuid> to delete
                    whoami to get client id
                    change to change client bean
                    """);
            else if (line.startsWith("get all")) drawer.drawTable(service.getAll());
            else if (line.startsWith("new")) System.out.println(service.createWithName(line.substring(4)));
            else if (line.startsWith("delete")) System.out.println(service.delete(service.getById(UUID.fromString(line.substring(7)))));
            else if (line.startsWith("start with")) drawer.drawTable(service.getAllWichNameStartWithSubstring(line.substring(11)));
            else if (line.startsWith("whoami")) System.out.println("client id: "+id);
            else if (line.startsWith("change")) mediator.notify(this, "change");
            else System.out.println("no such command");
            } catch (Exception e) {System.out.println(e.getMessage());}
        } 
         
    }

    @PostConstruct
    public void initBufferReader() {
        reader = new BufferedReader(new InputStreamReader(System.in));
    }
}
