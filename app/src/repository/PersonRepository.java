package app.src.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import app.src.model.entity.Person;
import app.src.model.exceptions.NotFoundException;
import core.annotations.Component;
import core.lifecycle.DisposableBean;
import core.lifecycle.InitializingBean;

@Component
public class PersonRepository implements InitializingBean, DisposableBean {

    private Connection connection;

    @Override
    public void afterPropertiesSet() {
        System.out.println("PersonRepository: opening PostgreSQL connection...");
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/mydb",
                "postgres",
                "postgres"
            );
        } catch (Exception e) {
            throw new RuntimeException("Cannot connect to PostgreSQL", e);
        }
    }

    public Person save(Person person) {

        if (person.getId() == null) {
            person.setId(UUID.randomUUID());
            insert(person);
            return person;
        } else {
            throw new RuntimeException("Not realized person update");
        }
    }

    private void insert(Person person) {
        String sql = "INSERT INTO person (id, name) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, person.getId());
            stmt.setString(2, person.getName());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Insert failed", e);
        }
    }

    public Person getPersonById(UUID id) throws NotFoundException {
        String sql = "SELECT id, name FROM person WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, id);

            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) throw new NotFoundException();

            Person person = new Person(rs.getString("name"));
            person.setId((UUID) rs.getObject("id"));
            return person;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Person> getAll() {
        List<Person> list = new ArrayList<>();

        String sql = "SELECT id, name FROM person";

        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Person p = new Person(rs.getString("name"));
                p.setId((UUID) rs.getObject("id"));
                list.add(p);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return list;
    }

    public boolean delete(UUID id) {
        String sql = "DELETE FROM person WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, id);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Delete failed", e);
        }
    }

    @Override
    public void destroy() {
        System.out.println("PersonRepository: closing PostgreSQL connection...");
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
