package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.util.List;

public class InMemoryPersonStore implements PersonStore {
    @Override
    public List<Person> people() {
        return List.of(
                new Person(1, "Carlos", 50030),
                new Person(2, "Mario", 209403)
        );
    }
}