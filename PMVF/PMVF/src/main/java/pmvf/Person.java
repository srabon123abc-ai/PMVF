package pmvf;

// ABSTRACTION: abstract parent class.  ENCAPSULATION: private fields + getters only.
public abstract class Person {
    private final String name;
    private final String nid;

    public Person(String name, String nid) {
        this.name = name;
        this.nid = nid;
    }

    public String getName() { return name; }
    public String getNid() { return nid; }

    public abstract String getRole();   // every child class defines it
}
