package pmvf;

import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// SQLite: one file (pmvf.db) is created next to pom.xml. On the first run it is filled from the two data files.
public class Database {
    private final Connection con;

    public Database() throws Exception {
        con = DriverManager.getConnection("jdbc:sqlite:pmvf.db");
        boolean empty;
        try (Statement s = con.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS citizens(nid TEXT PRIMARY KEY, name TEXT, father TEXT, dob TEXT, address TEXT, occupation TEXT, phone TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS marriages(nid TEXT, spouse TEXT, marriage_date TEXT, status TEXT, kabin INTEGER, notice_date TEXT, divorce_date TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS logs(requester TEXT, target TEXT, action TEXT, at TEXT)");
            ResultSet r = s.executeQuery("SELECT COUNT(*) FROM citizens");
            empty = r.next() && r.getInt(1) == 0;
        }
        if (empty) load();   // first run only: fill the tables from the two data files
    }

    private void load() throws Exception {
        for (String line : read("citizens.txt")) {
            String[] p = line.split("\\|");
            run("INSERT INTO citizens VALUES(?,?,?,?,?,?,?)", p[1], p[0], p[2], p[3], p[4], p[5], p[6]);
        }
        for (String line : read("marriages.txt")) {
            String[] p = line.split("\\|");
            run("INSERT INTO marriages VALUES(?,?,?,?,?,?,?)", p[0], p[1], p[2], p[3], p[4],
                    p[5].equals("-") ? null : p[5], p[6].equals("-") ? null : p[6]);
        }
    }

    private List<String> read(String file) throws Exception {
        try (var in = Database.class.getResourceAsStream(file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(l -> !l.isBlank() && !l.startsWith("#")).toList();
        }
    }

    private void run(String sql, String... values) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setString(i + 1, values[i]);
            ps.executeUpdate();
        }
    }

    public Citizen find(String nid) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM citizens WHERE nid=?")) {
            ps.setString(1, nid);
            ResultSet r = ps.executeQuery();
            if (!r.next()) return null;
            Citizen c = new Citizen(r.getString("name"), nid, r.getString("father"),
                    LocalDate.parse(r.getString("dob")), r.getString("address"),
                    r.getString("occupation"), r.getString("phone"));
            try (PreparedStatement ms = con.prepareStatement("SELECT * FROM marriages WHERE nid=?")) {
                ms.setString(1, nid);
                ResultSet m = ms.executeQuery();
                while (m.next())
                    c.addMarriage(new MarriageRecord(m.getString("spouse"),
                            LocalDate.parse(m.getString("marriage_date")),
                            m.getString("status").equals("ACTIVE"), m.getLong("kabin"),
                            date(m.getString("notice_date")), date(m.getString("divorce_date"))));
            }
            return c;
        }
    }

    public void log(String requester, String target, String action) throws SQLException {
        run("INSERT INTO logs VALUES(?,?,?,?)", requester, target, action, LocalDateTime.now().toString());
    }

    private static LocalDate date(String s) { return s == null ? null : LocalDate.parse(s); }
}
