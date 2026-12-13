package pmvf;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// INHERITANCE: Citizen extends Person.  POLYMORPHISM: overrides getRole().
public class Citizen extends Person {
    private final String fatherName;
    private final LocalDate dob;
    private final String address;
    private final String occupation;
    private final String phone;
    private final List<MarriageRecord> marriages = new ArrayList<>();

    public Citizen(String name, String nid, String fatherName, LocalDate dob,
                   String address, String occupation, String phone) {
        super(name, nid);
        this.fatherName = fatherName;
        this.dob = dob;
        this.address = address;
        this.occupation = occupation;
        this.phone = phone;
    }

    public void addMarriage(MarriageRecord m) { marriages.add(m); }
    public List<MarriageRecord> getMarriages() { return List.copyOf(marriages); }   // list cannot be changed from outside

    public String getFatherName() { return fatherName; }
    public LocalDate getDob() { return dob; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }

    @Override
    public String getRole() { return occupation; }

    public long activeCount() {
        return marriages.stream().filter(MarriageRecord::isActive).count();
    }

    public String maritalStatus() {
        if (activeCount() > 0) return "CURRENTLY MARRIED";
        return marriages.isEmpty() ? "NEVER MARRIED" : "DIVORCED";
    }
}
