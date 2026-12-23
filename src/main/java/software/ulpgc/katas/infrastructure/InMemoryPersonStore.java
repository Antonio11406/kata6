package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.util.List;

public class InMemoryPersonStore implements PersonStore {

    private final int minimumId;

    public InMemoryPersonStore(int minimumId) {
        this.minimumId = minimumId;
    }

    @Override
    public List<Person> people() {
        return List.of(
                        new Person(1, "jose", null),
                        new Person(2, "luisa", 13540),
                        new Person(3, "carlos", 50030),
                        new Person(4, "carlos", 50030),
                        new Person(5, "carlos", 50030),
                        new Person(6, "carlos", 50030)
                ).stream()
                .filter(person -> person.id() >= minimumId)
                .toList();
    }
}