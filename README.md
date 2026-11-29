# Gym-Membership-System# Gym Membership Management System: Team Guide

Plain Java console app, built by a team of 6. Data is saved as CSV files in `data/`. Run with F6 in NetBeans (JDK 17+), main class `Main`. First run creates the login `admin` / `admin123`.

## Who does what
| Person | Module | Files |
|---|---|---|
| 1 (Omar, Team Lead) | Core | `model/`, `storage/`, `util/Csv`, `Main`, `ui/MainMenu`, `ui/BaseMenu`, final integration and testing |
| 2 | Administrative | `service/MemberService`, `TrainerService`, `PlanService`, `ui/AdminMenu` |
| 3 | Membership | `service/MembershipService`, `ui/MembershipMenu` |
| 4 | Training Schedule | `service/SessionService`, `ui/ScheduleMenu` |
| 5 | Reporting | `service/ReportService`, `ui/ReportMenu` |
| 6 | User + Security | `service/AuthService`, `util/PasswordUtil`, `ui/UserMenu` |

## Contents
- [Shared setup and rules (read first, everyone)](#setup-everyone)
- [Person 2: Administrative Module](#person-2-administrative-module)
- [Person 3: Membership Module](#person-3-membership-module)
- [Person 4: Training Schedule Module](#person-4-training-schedule-module)
- [Person 5: Reporting Module](#person-5-reporting-module)
- [Person 6: User Module and Security](#person-6-user-module-and-security)

---

## Setup (everyone)
1. Clone the repo and open it in NetBeans (see the main `README.md` for NetBeans steps, JDK 17+).
2. Create your own branch: `git checkout -b feature/<your-module>`. Never work directly on `main`.
3. Run once with F6 and log in with `admin` / `admin123` to confirm everything works before you start.
4. Commit small and often, `git pull origin main` every day, and open a pull request when a feature works. Omar (Team Lead) merges.

## What the Team Lead already built (do not edit these files)
| Class | What you use it for |
|---|---|
| `storage.DataStore` | Holds all data: `store.getMembers()`, `getTrainers()`, `getPlans()`, `getMemberships()`, `getPayments()`, `getSessions()`, `getUsers()` |
| `store.nextId(list)` | Gives the next free ID. Use it for every new object: `store.nextId(store.getMembers())` |
| `store.save()` | Writes everything to the CSV files. **Call it after every add, update or delete.** |
| `ui.BaseMenu` | Parent class of every menu. Gives you `in` (Scanner), `store`, `currentUser`, `readLine(prompt)`, `readInt(prompt)` |
| `model.Role` / `Feature` | `currentUser.getRole().canAccess(Feature.X)`. `MainMenu` already blocks screens the role may not open |
| `Membership.getEffectiveStatus()` | The real status. **Never trust `getStatus()` alone**, because an ended membership must count as EXPIRED |
| `TrainingSession.overlaps(start, end)` | True if the time range overlaps this session (cancelled sessions are ignored) |

## Team rules
- **Service = logic, Menu = input/output.** Menus only ask questions and print. All rules and validation live in the service class.
- **Constructor pattern:** a service takes the store: `public MemberService(DataStore store)`. Another module creates it with `new MemberService(store)`.
- **Errors:** when input is invalid, the service throws `IllegalArgumentException("clear message")`. The menu catches it and prints the message. Never let the program crash on bad input.
- **Other people's data:** call their service (`new MemberService(store).findMemberById(id)`), do not search their list yourself.
- **Keep the menu constructor exactly as it is in your stub** (`Scanner in, DataStore store, User currentUser`), because `MainMenu` calls it.
- **Dates:** `yyyy-MM-dd` for dates and `yyyy-MM-dd HH:mm` for date-time when typed by the user. Parse with `LocalDate.parse(...)` / `DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")` and catch `DateTimeParseException`.
- **Do not edit files you don't own.** If you need a change in `model/` or `storage/`, message Omar.

## Menu pattern (copy this)
```java
@Override
public void show() {
    while (true) {
        System.out.println("\n--- My Menu ---");
        System.out.println("1) Do something");
        System.out.println("0) Back");
        int choice = readInt("Choose: ");
        try {
            switch (choice) {
                case 1 -> doSomething();
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
```

## Timeline
| Days | What |
|---|---|
| 1-2 | Read this file, set up your branch, agree the method names below |
| 3-7 | Build your service first, then your menu |
| 8-9 | Merge into `main`, fix integration problems with the neighbouring modules |
| 10 | Test every role and prepare the demo |

---

## Person 2: Administrative Module

**Requirement:** Admins can add, update, delete, list and search members and trainers, and create and update membership plans (prices and durations).

### Your files
| File | Status |
|---|---|
| `src/service/MemberService.java` | create |
| `src/service/TrainerService.java` | create |
| `src/service/PlanService.java` | create |
| `src/ui/AdminMenu.java` | already exists as a stub, replace its `show()` |

### Method names (other people will call these, so use them exactly)
```java
// MemberService
Member       addMember(String name, String phone, String email)
void         updateMember(int id, String name, String phone, String email)
void         deleteMember(int id)
Member       findMemberById(int id)          // returns null if not found
List<Member> getAllMembers()
List<Member> searchMembers(String keyword)   // name, phone or email contains keyword, ignore case

// TrainerService
Trainer       addTrainer(String name, String specialty, String phone)
void          updateTrainer(int id, String name, String specialty, String phone)
void          deleteTrainer(int id)
Trainer       findTrainerById(int id)        // null if not found
List<Trainer> getAllTrainers()
List<Trainer> searchTrainers(String keyword) // name or specialty contains keyword

// PlanService
MembershipPlan       createPlan(String name, double price, int durationDays)
void                 updatePlan(int id, String name, double price, int durationDays)
MembershipPlan       findPlanById(int id)    // null if not found
List<MembershipPlan> getAllPlans()
```

### Rules to implement
- **New member:** `new Member(store.nextId(store.getMembers()), name, phone, email, LocalDate.now())`, add it to `store.getMembers()`, then `store.save()`.
- **Validation:** name must not be empty. Phone/email must not be empty. Plan price must be greater than 0 and duration at least 1 day.
- **Update:** find the object by ID, use its setters, `store.save()`. Throw `IllegalArgumentException("Member not found")` if the ID doesn't exist.
- **Delete member:** refuse if the member has an ACTIVE membership or a SCHEDULED session (check `store.getMemberships()` with `getEffectiveStatus()` and `store.getSessions()`). Message example: "Cannot delete: member has an active membership."
- **Delete trainer:** refuse if the trainer has SCHEDULED sessions.
- **Plans cannot be deleted** (the requirement only says create and update), so existing memberships never point at a missing plan.
- **Search:** case-insensitive `contains` on each field. Return an empty list when nothing matches, and the menu prints "No results".

### AdminMenu layout
Show a sub-menu: 1) Members 2) Trainers 3) Membership Plans 0) Back. Each sub-menu has Add / Update / Delete / List / Search (plans: Create / Update / List). Everything is available to ADMIN. STAFF also reaches this screen, so decide with Omar whether STAFF should only get list and search. If so, check `currentUser.getRole() == Role.ADMIN` before add, update and delete.

### Done checklist
- [ ] All CRUD works and survives closing and reopening the program (check the CSV files in `data/`)
- [ ] Empty input and wrong IDs show a message and do not crash
- [ ] Delete is blocked when the member or trainer is still in use
- [ ] Search finds partial, mixed-case text
- [ ] Persons 3 and 4 can call `findMemberById`, `findTrainerById` and `findPlanById` from their code

---

## Person 3: Membership Module

**Requirement:** Register members in plans, renew or cancel plans, track active / expired / cancelled status, and never treat an expired membership as active. Payments are recorded here too, because Person 5's payment report reads them.

### Your files
| File | Status |
|---|---|
| `src/service/MembershipService.java` | create |
| `src/ui/MembershipMenu.java` | already exists as a stub, replace its `show()` |

### Method names (Persons 4 and 5 will call these, so use them exactly)
```java
Membership       registerMembership(int memberId, int planId)
Membership       renewMembership(int membershipId)
void             cancelMembership(int membershipId)
Membership       findMembershipById(int id)               // null if not found
List<Membership> getMembershipsByMember(int memberId)
List<Membership> getAllMemberships()
boolean          hasActiveMembership(int memberId)        // used by Person 4 before booking a session
void             refreshStatuses()                        // stored ACTIVE -> EXPIRED when end date has passed, then save
```

### Rules to implement
- **Register:** member and plan must exist (ask `MemberService.findMemberById` and `PlanService.findPlanById` from Person 2). Reject if the member already has an active membership. Start = today, end = today + `plan.getDurationDays()`, status ACTIVE.
- **Payment:** every register and renew also creates a `Payment(store.nextId(store.getPayments()), membership.getId(), plan.getPrice(), LocalDate.now())` and adds it to `store.getPayments()`.
- **Renew:**
  - Expired (`getEffectiveStatus() == EXPIRED`): new start = today, new end = today + duration.
  - Still active: extend, new end = current end date + duration.
  - Cancelled: reject with "Cancelled memberships cannot be renewed, register a new one."
  - Set status back to ACTIVE and record a payment.
- **Cancel:** set status CANCELLED. Reject if it is already cancelled. Do not delete anything and do not refund (keep the payment history).
- **Status:** always use `membership.getEffectiveStatus()` when showing or deciding. `refreshStatuses()` just writes the real value back to the stored field. Call it from the top of `MembershipMenu.show()`.
- **Expiry validation:** `hasActiveMembership(memberId)` returns true only if one of the member's memberships has `getEffectiveStatus() == ACTIVE`.
- Call `store.save()` after every change.

### MembershipMenu layout
1) Register member in plan 2) Renew 3) Cancel 4) View a member's memberships 5) List all memberships with status 0) Back.
When registering, print the plans first (`PlanService.getAllPlans()`) so the user can pick an ID, and show the price and end date as confirmation.

### Done checklist
- [ ] Register creates a membership and a payment in the CSV files
- [ ] Renewing an expired membership starts from today, and renewing an active one extends from the old end date
- [ ] A cancelled or expired membership is never shown as ACTIVE
- [ ] Cannot register the same member twice while active
- [ ] `hasActiveMembership` works for Person 4
- [ ] Test with a membership whose end date is in the past (edit `memberships.csv` by hand to create one)

---

## Person 4: Training Schedule Module

**Requirement:** Book training sessions with trainers, update or cancel sessions, and never let a trainer be assigned two overlapping sessions.

### Your files
| File | Status |
|---|---|
| `src/service/SessionService.java` | create |
| `src/ui/ScheduleMenu.java` | already exists as a stub, replace its `show()` |

### Method names (Person 5 reads your data, so keep these)
```java
TrainingSession       bookSession(int memberId, int trainerId, LocalDateTime start, LocalDateTime end)
void                  updateSession(int sessionId, int trainerId, LocalDateTime start, LocalDateTime end)
void                  cancelSession(int sessionId)
TrainingSession       findSessionById(int id)               // null if not found
List<TrainingSession> getSessionsByTrainer(int trainerId)
List<TrainingSession> getSessionsByMember(int memberId)
List<TrainingSession> getAllSessions()
boolean               isTrainerAvailable(int trainerId, LocalDateTime start, LocalDateTime end, Integer ignoreSessionId)
```

### The overlap rule (the most important part of your module)
Two sessions overlap when `newStart < existingEnd AND newEnd > existingStart`. The model already does this for you:

```java
public boolean isTrainerAvailable(int trainerId, LocalDateTime start, LocalDateTime end, Integer ignoreSessionId) {
    for (TrainingSession s : store.getSessions()) {
        if (s.getTrainerId() != trainerId) continue;
        if (ignoreSessionId != null && s.getId() == ignoreSessionId) continue; // the session being edited
        if (s.overlaps(start, end)) return false;                              // ignores cancelled sessions
    }
    return true;
}
```
Use it in **both** `bookSession` (pass `null`) and `updateSession` (pass the session's own ID, or you will conflict with yourself).

### Rules to implement
- **Validation:** `start` must be before `end` and in the future. The member and trainer must exist (use Person 2's `findMemberById` and `findTrainerById`).
- **Active membership:** the member must have one. Call `new MembershipService(store).hasActiveMembership(memberId)` from Person 3 and throw "Member has no active membership" if false. Agree this rule with the team.
- **Book:** new `TrainingSession(store.nextId(store.getSessions()), memberId, trainerId, start, end, SessionStatus.SCHEDULED)`.
- **Update:** only SCHEDULED sessions can be changed. Re-run the overlap check with the new times and trainer.
- **Cancel:** set status `CANCELLED` (keep the record, Person 5 reports on it). Reject if it is already cancelled or completed.
- Call `store.save()` after every change.
- **Trainer logins:** right now every role that can open this screen sees all sessions. If the team wants TRAINER users to see only their own sessions, ask Omar, since it needs a link between a user and a trainer record.

### ScheduleMenu layout
1) Book a session 2) Change a session 3) Cancel a session 4) List sessions by trainer 5) List sessions by member 6) List all 0) Back.
Ask for date-time as `yyyy-MM-dd HH:mm`. Catch `DateTimeParseException` and tell the user the right format.

### Done checklist
- [ ] Booking the same trainer 10:00-11:00 twice is refused
- [ ] 11:00-12:00 right after 10:00-11:00 is **allowed** (touching is not overlapping)
- [ ] Editing a session to its own time does not conflict with itself
- [ ] A cancelled session frees the trainer's time slot
- [ ] Wrong date format shows a message and does not crash

---

## Person 5: Reporting Module

**Requirement:** Admins can generate membership reports (active / expired / cancelled), view recorded payments by date, and see the number of sessions assigned to each trainer.

### Your files
| File | Status |
|---|---|
| `src/service/ReportService.java` | create |
| `src/ui/ReportMenu.java` | already exists as a stub, replace its `show()` |

### Method names
Reports are read-only. **Never change data in your module.**
```java
List<String> membershipReport(MembershipStatus status)       // one formatted line per membership; status null = all
List<String> paymentReport(LocalDate from, LocalDate to)     // payments with from <= date <= to, last line is the total
List<String> trainerSessionsReport()                         // one line per trainer with the session count
```
Returning `List<String>` lines keeps the menu simple: it just prints each line.

### Rules to implement
- **Membership report:** filter with `membership.getEffectiveStatus()`, **not** `getStatus()`, so expired memberships are not shown as active. Show the member's **name** and the plan **name**, not just IDs (look them up with `MemberService.findMemberById` and `PlanService.findPlanById`, and handle `null` safely). Print the count at the end, e.g. `Total: 4 ACTIVE memberships`.
- **Payment report:** include both dates, sort by date, and finish with `Total: 1250.00`. Reject `from` after `to` with `IllegalArgumentException`.
- **Trainer report:** count sessions per trainer. State your rule clearly in the report header, for example "Sessions counted: SCHEDULED and COMPLETED (cancelled excluded)". Include trainers with 0 sessions.
- **Access:** reports are for ADMIN only. `MainMenu` already hides the option for other roles through `Feature.REPORTS`.
- No `store.save()` is needed, because you never modify data.

### ReportMenu layout
1) Memberships: pick Active / Expired / Cancelled / All 2) Payments: ask for from and to dates (`yyyy-MM-dd`) 3) Trainer sessions 0) Back.
If a report has no rows, print "No data for this report."

### Working before the others finish
You depend on Persons 2, 3 and 4. While they build, create test data by editing the CSV files in `data/` by hand, or write a small temporary method that adds fake members, plans, memberships, payments and sessions to the store. Do not commit that test code.

### Done checklist
- [ ] An expired membership appears under Expired, not Active
- [ ] Payment report totals match the payments in `payments.csv`
- [ ] A trainer with no sessions shows 0
- [ ] Wrong date format or `from` after `to` shows a message and does not crash
- [ ] Output is readable: aligned columns or clear separators

---

## Person 6: User Module and Security

**Requirement:** Login and logout, profile management (users can update their personal information except their ID), and role-based access so features are restricted by each user's role.

### Your files
| File | Status |
|---|---|
| `src/service/AuthService.java` | exists with a basic `login`, extend it |
| `src/util/PasswordUtil.java` | exists with plain SHA-256, upgrade it |
| `src/ui/UserMenu.java` | already exists as a stub, replace its `show()` |

### What already works
- `Main` handles the login screen (3 attempts) and logout (returning from `MainMenu`).
- `MainMenu` already hides and blocks screens using `Role.canAccess(Feature)`. The permissions table lives in `model/Role.java` (owned by Omar, so ask him if the roles should change).
- First run creates `admin` / `admin123`.

### Method names
```java
// AuthService
User login(String username, String password)             // exists, returns null on failure
User addUser(String username, String password, Role role, String fullName, String phone, String email)
void deleteUser(int userId)
void updateProfile(User user, String fullName, String phone, String email)
void changePassword(User user, String oldPassword, String newPassword)
List<User> getAllUsers()

// PasswordUtil
String  hash(String password)                            // keep this name, Main uses it for the first admin
boolean verify(String password, String storedHash)
```

### Rules to implement
- **Profile:** a user can change `fullName`, `phone` and `email`. **They cannot change their ID** (there is no setter for it) and cannot change their own role. Call `store.save()` after every update.
- **Change password:** check the old password with `verify`, require a new password of at least 6 characters, store only the hash. Never store or print the plain password.
- **Add user (ADMIN only):** the username must be unique (ignore case) and not empty, the password at least 6 characters, then `new User(store.nextId(store.getUsers()), ...)` with `PasswordUtil.hash(password)`.
- **Delete user (ADMIN only):** refuse to delete the logged-in user and refuse to delete the last ADMIN.
- **Role-based access:** the screen-level check is already in `MainMenu`. Your part is the **action-level check** inside the user menu: only `Role.ADMIN` may add or delete users. Write one helper, for example `requireAdmin(User user)` that throws `IllegalArgumentException("Access denied")`, and use it.
- **Better hashing (optional but recommended):** use a random salt. Store it as `salt:hash` in the same `passwordHash` field. `hash(password)` generates a new salt and returns the combined string, and `verify` splits it and recomputes. Use `SecureRandom` for the salt and keep using `MessageDigest` SHA-256. Because `Main` calls `PasswordUtil.hash("admin123")`, the first admin keeps working. If you change the format, delete the `data/` folder to reset test data, and tell the team.
- Update `login` to call `PasswordUtil.verify(...)`.

### UserMenu layout
Everyone: 1) View my profile 2) Update my profile 3) Change my password 0) Back.
ADMIN only (hide for others): 4) List users 5) Add user 6) Delete user.
Never print password hashes.

### Done checklist
- [ ] Login fails with a wrong password and works with the right one, also after restarting
- [ ] `users.csv` contains hashes, never plain passwords
- [ ] Profile update works and the ID can't be changed
- [ ] A STAFF or TRAINER user cannot add or delete users (test by logging in as each role)
- [ ] Cannot delete yourself or the last admin
- [ ] Usernames are unique
