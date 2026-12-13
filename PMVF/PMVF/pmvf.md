# PMVF - Privacy Preserving Marital Verification Framework

CSE222 OOP Lab · Java · JavaFX + FXML · SQLite · Maven

## ১. প্রজেক্ট কী করে

একজন মানুষ (Searcher) অন্য একজনের বৈবাহিক তথ্য যাচাই করতে চায়। তথ্য দেখানোর আগে দুইটা gate পার হতে হয়:

1. **Gate 1:** Searcher-এর নিজের নাম আর NID ডেটাবেসের সাথে মিলতে হবে। না মিললে `403 Access Denied`, কোনো তথ্য দেখাবে না।
2. **Gate 2:** যাকে যাচাই করা হচ্ছে তার ফোনে OTP যায় (SMS নকল, OTP স্ক্রিনেই দেখায়)। OTP ঠিকঠাক দিলে তবেই তথ্য দেখায়। ৩ বার ভুল হলে `403`।

দুই gate পার হলে প্রোফাইল, বিয়ের ইতিহাস আর Risk Flag (GREEN / YELLOW / RED) দেখায়। **কাবিনের পরিমাণ কখনো দেখানো হয় না।**

## ২. কীভাবে চালাবে

1. জিপ Extract করো → IntelliJ → File → Open → `pom.xml` সিলেক্ট → **Open as Project**
2. Maven লাইব্রেরি ডাউনলোড শেষ হওয়া পর্যন্ত অপেক্ষা করো (প্রথমবার ইন্টারনেট লাগবে)
3. `src/main/java/pmvf/Launcher.java` খুলে ▶ চাপো। একটা উইন্ডো খুলবে।

ডেটা নতুন করে লোড করতে: অ্যাপ বন্ধ করো, প্রজেক্ট ফোল্ডার থেকে `pmvf.db` ডিলিট করো, আবার Run দাও।

## ৩. ফাইল তালিকা

| ফাইল | কাজ |
|---|---|
| `Launcher.java` | অ্যাপ শুরু করে (এটাই Run করতে হয়) |
| `App.java` | `main.fxml` লোড করে উইন্ডো দেখায় |
| `Controller.java` | বাটনের কাজ: Gate 1, OTP, Gate 2, প্রোফাইল দেখানো |
| `Database.java` | SQLite সংযোগ, টেবিল তৈরি, ডেটা লোড, খোঁজা, লগ |
| `Person.java` | abstract parent class (name, nid) |
| `Citizen.java` | Person-এর child, নাগরিকের সব তথ্য |
| `MarriageRecord.java` | একটা বিয়ের রেকর্ড (কাবিন লুকানো) |
| `RiskFlag.java` | GREEN, YELLOW, RED enum |
| `RiskRule.java` | নিয়মের interface |
| `OverlappingMarriageRule.java` | একাধিক active বিয়ের নিয়ম |
| `DivorceRule.java` | ডিভোর্স নোটিশ নিয়ম |
| `RiskEngine.java` | সব নিয়ম আলাদা thread-এ চালায় |
| `AccessDeniedException.java` | নিজের তৈরি exception (403) |
| `main.fxml` | স্ক্রিনের ডিজাইন (JavaFX) |
| `citizens.txt` | ৫ জন নাগরিকের ডেটা |
| `marriages.txt` | বিয়ের ডেটা |

## ৪. OOP-এর ৪ পিলার

| পিলার | কোথায় আছে | কীভাবে |
|---|---|---|
| **Encapsulation** | `Person`, `MarriageRecord`, `Citizen`, `Controller` | সব field `private`। `MarriageRecord`-এ `kabin` private আর কোনো getter নেই, তাই কাবিন বাইরে যায় না। `Citizen.getMarriages()` list-এর কপি (`List.copyOf`) দেয়। |
| **Inheritance** | `Citizen extends Person` | Citizen পেয়ে যায় `name`, `nid`, `getName()`, `getNid()`। এছাড়া `AccessDeniedException extends RuntimeException`, `App extends Application`। |
| **Polymorphism** | `Citizen.getRole()` (overriding), `RiskRule` rules | `OverlappingMarriageRule` আর `DivorceRule` একই `check()` method আলাদা ভাবে করে। `RiskEngine` শুধু `r.check(c)` ডাকে, কোন rule তা জানে না। |
| **Abstraction** | `Person` (abstract class), `RiskRule` (interface) | `Person`-এর `getRole()` শুধু ঘোষণা করা, কাজ child করে। `RiskRule`-এ শুধু "কী করবে" বলা, "কীভাবে" না। নতুন নিয়ম যোগ করতে শুধু interface implement করলেই হয়। |

### অতিরিক্ত OOP / Java অংশ

- **Multi-threading:** `RiskEngine`-এ `ExecutorService` দিয়ে প্রতিটা rule আলাদা thread-এ চলে, `Future.get()` দিয়ে ফল নেওয়া হয়।
- **Exception Handling:** `AccessDeniedException` (custom), `try / catch / finally`, `Controller`-এ error মেসেজ স্ক্রিনে দেখানো।
- **Enum:** `RiskFlag` (`worst()` method সহ)।
- **Collections:** `List`, `ArrayList`, `Map`-এর বদলে ডেটাবেস থেকে খোঁজা হয়।
- **Lambda / Stream:** `marriages.stream().filter(MarriageRecord::isActive).count()`।

## ৫. ফর্মুলা ও নিয়ম

**Risk Flag:**

| শর্ত | ফলাফল |
|---|---|
| একাধিক (১টার বেশি) active বিয়ে | RED |
| ঠিক ১টা active বিয়ে | YELLOW |
| ডিভোর্স হয়েছে কিন্তু নোটিশের কাগজ নেই | RED |
| ডিভোর্সের নোটিশ ৯০ দিনের কম | RED |
| বাকি সব | GREEN |

- **নোটিশের দিন** = `divorceDate - noticeDate` (`ChronoUnit.DAYS.between`)। ৯০ দিনের কম হলে RED।
- **চূড়ান্ত flag** = সব rule-এর মধ্যে সবচেয়ে খারাপটা (`RiskFlag.worst`: GREEN < YELLOW < RED)।
- **Marital status:** active বিয়ে থাকলে `CURRENTLY MARRIED`, না থাকলে আর বিয়ের ইতিহাস থাকলে `DIVORCED`, কিছুই না থাকলে `NEVER MARRIED`।
- **OTP:** `String.format("%06d", new Random().nextInt(1_000_000))` মানে ৬ digit সংখ্যা। সর্বোচ্চ ৩ বার চেষ্টা।
- **ফোন মাস্ক:** প্রথম ৩ digit + `****` + শেষ ৩ digit (যেমন `017****001`)।

## ৬. ডেটাবেস (SQLite)

SQLite-এ আলাদা সার্ভার লাগে না। অ্যাপ প্রথমবার চললে প্রজেক্ট ফোল্ডারে `pmvf.db` ফাইল বানায় আর `citizens.txt`, `marriages.txt` থেকে ডেটা ভরে।

**তিনটা টেবিল:**

| টেবিল | কলাম |
|---|---|
| `citizens` | nid (PRIMARY KEY), name, father, dob, address, occupation, phone |
| `marriages` | nid, spouse, marriage_date, status (ACTIVE / DIVORCED), kabin, notice_date, divorce_date |
| `logs` | requester, target, action, at (সময়) |

**JDBC-এর যে অংশগুলো ব্যবহার হয়েছে:**

- `DriverManager.getConnection("jdbc:sqlite:pmvf.db")` : ডেটাবেসে সংযোগ
- `Statement` : `CREATE TABLE IF NOT EXISTS` চালাতে
- `PreparedStatement` + `?` : `INSERT` আর `SELECT ... WHERE nid=?` (SQL injection থেকে নিরাপদ)
- `ResultSet` : `next()`, `getString()`, `getLong()` দিয়ে ফল পড়া
- `try-with-resources` : সংযোগ/statement নিজে থেকে বন্ধ হয়

**logs-এ যে action সেভ হয়:** `REJECTED_REQUESTER`, `CONSENT_REQUESTED`, `CONSENT_DENIED`, `VERIFIED`।

## ৭. টেস্ট ডেটা (তুমি: Nusrat Jahan, NID 1995111222333)

| যাকে verify করবে | NID | ফলাফল |
|---|---|---|
| Rahim Uddin | 1990123456789 | GREEN |
| Karim Hossain | 1985987654321 | RED (২টা active বিয়ে) |
| Tania Akter | 1992444555666 | RED (৪৫ দিনে ডিভোর্স) |
| Sadia Islam | 2000555666777 | GREEN (বিয়ে নেই) |
| ভুল নাম/NID নিজের | - | 403 Access Denied |
| ৩ বার ভুল OTP | - | 403 Access Denied |

## ৮. সীমাবদ্ধতা

- SMS নকল: OTP একই স্ক্রিনে দেখায়।
- লগইন নেই, তাই Searcher যে NID দিয়েছে সেটা সত্যিই তার কিনা প্রমাণ করা যায় না।
- সব ডেটা কাল্পনিক (fictional)।
