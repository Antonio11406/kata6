package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.ListPeople;
import software.ulpgc.katas.architecture.PersonStore;

public class Main {
    public static void main(String[] args) {
        PersonStore store = args.length > 0
                && args[0].equalsIgnoreCase("memory")
                ? new InMemoryPersonStore()
                : new SqlitePersonStore("db/sqlite/people.db");

        try {
            new ListPeople(store).execute();
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }
}