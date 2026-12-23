package software.ulpgc.katas.architecture;

public class ListPeople {
    private final PersonStore store;

    public ListPeople(PersonStore store) {
        this.store = store;
    }

    public void execute() {
        store.people().forEach(System.out::println);
    }
}
