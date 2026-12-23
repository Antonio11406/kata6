package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.ListPeople;
import software.ulpgc.katas.architecture.PersonStore;

public class Main {

    public static void main(String[] args) {

        int minimumId = 3;

        PersonStore store = new SqlitePersonStore(
                "db/sqlite/people.db", minimumId
        );

        try {
            new ListPeople(store).execute();
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
        }
    }
}