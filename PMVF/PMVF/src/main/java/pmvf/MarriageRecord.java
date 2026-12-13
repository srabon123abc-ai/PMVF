package pmvf;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// ENCAPSULATION: the kabin amount has NO getter, so it can never be shown.
public class MarriageRecord {
    private final String spouse;
    private final LocalDate marriageDate;
    private final boolean active;
    private final long kabin;
    private final LocalDate noticeDate;    // null = document missing
    private final LocalDate divorceDate;

    public MarriageRecord(String spouse, LocalDate marriageDate, boolean active,
                          long kabin, LocalDate noticeDate, LocalDate divorceDate) {
        this.spouse = spouse;
        this.marriageDate = marriageDate;
        this.active = active;
        this.kabin = kabin;
        this.noticeDate = noticeDate;
        this.divorceDate = divorceDate;
    }

    public String getSpouse() { return spouse; }
    public LocalDate getMarriageDate() { return marriageDate; }
    public LocalDate getDivorceDate() { return divorceDate; }
    public boolean isActive() { return active; }
    public boolean hasNotice() { return noticeDate != null; }

    public long noticeDays() {
        return ChronoUnit.DAYS.between(noticeDate, divorceDate);
    }
}
