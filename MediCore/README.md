# MediCore – Integrated Hospital Management System

A console-based hospital management mini project (3rd-year BTech IT).
**Tech:** Core Java, JDBC, MySQL 8.0, Java Collections Framework, Eclipse IDE.

## 1. Features
| Module | Operations |
|---|---|
| Login | Admin login (SHA-256 hashed password), 3 attempts, logout |
| Patients | Register (auto ID), view all, search by ID, update, delete, waiting queue |
| Doctors | Add, view, search (name/specialization), update, delete |
| Appointments | Book, view, search, cancel, **duplicate slot prevention** |
| Medical Records | Add diagnosis, view history / search by Patient ID |
| Prescriptions | Add medicine + dosage + duration, view by record or patient |
| Billing | Generate bill (consultation fee from doctor + other charges), payment details, history |

**Default login:** `admin` / `admin123`

## 2. Data Structures Used
| Structure | Where | Purpose |
|---|---|---|
| `ArrayList` | `PatientService` | Holds all patients loaded from DB; sorted by name |
| `HashMap<Integer, Patient>` | `PatientService` | Fast search by Patient ID (`map.get(id)`) |
| `Queue` (LinkedList) | `PatientService` | Patient waiting order (FIFO: `offer`, `poll`) |
| `LinkedList` | `MedicalRecordService` | Visit history (`addLast`, `getFirst`, `getLast`) |
| `Stack` | `ActivityService` | Recent admin activities (`push`, `peek`, latest first) |

Each one is explained with a comment in the source code.

## 3. Project Structure
```
MediCore
├── src
│   ├── model     Patient, Doctor, Appointment, MedicalRecord, Prescription, Bill, User
│   ├── dao       JDBC code (PreparedStatement + try-with-resources)
│   ├── service   Menus and business logic + data structures
│   ├── util      DBConnection, InputUtil (validation), PasswordUtil
│   └── main      MediCoreApp (entry point)
├── database      SQL scripts (run in order)
├── lib           put the MySQL Connector/J jar here
├── db.properties JDBC settings (URL, user, password)
└── README.md
```

## 4. Database Setup (MySQL 8.0)
> **These scripts are safe. They never DROP a database or table and never delete data.**
> They use `CREATE ... IF NOT EXISTS` and sample data is inserted only if it does not already exist.

### If you already have a `medicore` database / `patients` table
1. **Back up first:** `mysqldump -u root -p medicore > medicore_backup.sql`
2. Look at your table: `USE medicore; DESCRIBE patients;`
3. Run the scripts in order (below). Script `02` skips tables that already exist, and `03` **only adds missing columns** to `patients` (name, age, gender, phone, address, created_at). Existing rows are kept.
4. The primary key must be named `patient_id`. If yours has another name, use the `ALTER TABLE ... CHANGE` lines at the bottom of `03_migrate_existing_patients.sql` (renames without losing data).

### Run the scripts
Command line:
```
mysql -u root -p < database/01_create_database.sql
mysql -u root -p < database/02_create_tables.sql
mysql -u root -p < database/03_migrate_existing_patients.sql   (only needed if `patients` already existed; harmless otherwise)
mysql -u root -p < database/04_sample_data.sql
```
MySQL Workbench: File → Open SQL Script → run each file in the same order (lightning icon).

Tables: `users, patients, doctors, appointments, medical_records, prescriptions, bills` (primary keys, AUTO_INCREMENT, foreign keys).

## 5. Eclipse Import and Run
1. Install **JDK 11 or later** and **MySQL 8.0**. Start the MySQL service.
2. Extract `MediCore_College_Project.zip`.
3. Eclipse → **File → Import → General → Existing Projects into Workspace** → *Select root directory* → choose the `MediCore` folder → Finish.
4. **Add the JDBC driver:** download *MySQL Connector/J* (https://dev.mysql.com/downloads/connector/j/), copy the `.jar` into the `lib` folder. In Eclipse: right-click project → **Build Path → Configure Build Path → Libraries → Classpath → Add JARs…** → select the jar in `MediCore/lib` → Apply and Close.
5. Edit **`db.properties`** (see Section 6) with your MySQL password.
6. Open `src/main/MediCoreApp.java` → right-click → **Run As → Java Application**. Use the *Console* view to type input.

## 6. JDBC Configuration (`db.properties`, project root)
```
db.url=jdbc:mysql://localhost:3306/medicore?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```
No Java code needs to change. Common errors:
* *Communications link failure* → MySQL service is not running / wrong port.
* *Access denied* → wrong user or password in `db.properties`.
* *ClassNotFoundException / No suitable driver* → Connector/J jar not added to the Build Path.
* *Unknown column* → run script `03_migrate_existing_patients.sql`.
* *Could not read db.properties* → run from Eclipse (working directory = project root).

## 7. Run from Command Line (optional)
```
cd MediCore
javac -d bin -cp "lib/*" $(find src -name "*.java")        (Windows: dir /s /b src\*.java > files.txt, then javac @files.txt)
java -cp "bin:lib/*" main.MediCoreApp                      (Windows uses ; instead of :)
```

## 8. Suggested Demo Flow
Login → register patient → add to waiting queue → add doctor → book appointment → try same slot again (rejected) → add diagnosis → add prescription → generate bill → view billing history → View Recent Activities (main menu option 8, shows the Stack) → Logout.

## 9. Test Summary
The project was compiled and an automated end-to-end run covered: login (wrong then correct password), patient register/view/search/update/delete (and FK-protected delete), waiting queue, doctor add/search/view, appointment book/duplicate-reject/search/cancel/rebook, medical record, prescriptions, billing (and duplicate-bill rejection), activity stack, logout. The migration script was tested on a pre-existing `patients` table: old rows were preserved. Testing was done on a MySQL-compatible server (MariaDB) in a sandbox; the same SQL and JDBC code is written for MySQL 8.0 with Connector/J.
