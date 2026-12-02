# Context for reviewing this branch (for a coding agent)

## The app
**CAFE (Cool App For Events)**: HKU COMP3330 group project (Group 11), due Fri 4 Dec 2026.
One live timeline for a student event:
- organizers run the programme;
- crew get tasks linked to sessions and check people in;
- participants follow the schedule and ask for help.

The headline feature is **"running late or early"**: shifting a session moves every later non-fixed session, and the crew tasks linked to them follow automatically. Tasks store `offsetMinutes` from their session's start, not a clock time.

The lecturer marks innovation, techniques used (sensors, camera, multimedia, etc.) and user experience, and does **not** expect professional code. Keep changes simple and lecture-level.

## Stack
- Kotlin, Jetpack Compose (Material 3, BOM 2026.02), Navigation-Compose 2.8.
- Firebase Auth (email/password + anonymous guests) and Cloud Firestore (snapshot listeners, offline cache).
- CameraX + ML Kit barcode scanning, ZXing for QR passes.
- minSdk 28, targetSdk 37, AGP 9.4.
- Package `com.group11.cafe`. Structure: `data/model`, `data/repository` (callback style), `viewmodel` (thin), `ui/*` screens, `navigation/` (`AppNavigation.kt` + `routes/`), `utils/` (pure logic with unit tests).

## What this branch changes (on top of the UI redesign already in main)
1. **Per-event roles.** Role is no longer a property of the account.
   - `eventMembers/{eventId}_{userId}` holds `role` = `Organizer | Crew | Participant`, plus `name`, `teamName`, `code` and `joinedAt`.
   - Each event has two join codes in `eventCodes/{code}` = `{eventId, role}`.
   - The creator becomes Organizer and owner (`events.organizerId`). Organizers can promote, demote and remove members, but not the owner.
   - Old `organizationMembers`, `signups`, invite codes and the three role dashboards were removed.
2. **One Home for everyone** (`ui/dashboard/HomePage.kt`): pass QR (`CAFE-<uid>`), an "On shift" card for crew/organizers (`CrewNowCard.kt`), your events with role chips, **New event** and **Join with code**.
   - Guests (anonymous auth) give a display name and can only join with a participant code.
   - Bottom bar: Home · Discover · My tasks · Settings (guests: Home · Settings).
3. **Role-aware event page** (`ui/event/EventDetailsScreen.kt`): Join / Leave, tiles per role, Members & codes (`ui/organizer/MembersPage.kt`), and the Edit/Delete menu (Delete is owner only).
   - New: host line (`events.hostName`, set at creation), **Share** and **Add to calendar** (`utils/EventIntents.kt`, `ui/components/EventActions.kt`).
4. **Scoped crew work:** the task assignee picker lists only that event's Crew/Organizers. The scanner accepts only passes of that event's members ("Not registered for this event" otherwise). Attendance "not checked in" = the event's Participant members.
5. **Shift picker** (`ui/event/ShiftSchedulePage.kt`): any amount from −120 to +240 min in 5-minute steps plus quick chips, and scope "From <session>" or "Whole day". Logic stays in `utils/ShiftUtils.kt`; the new `utils/ShiftAmount.kt` has tests.
6. **My tasks:** overdue tasks are marked.
7. **Security rules** in `firestore.rules`, with emulator tests in `firebase/rules.test.cjs` (71 checks, all passing). The rules must be **published in the Firebase console** for the app to work. Old data is not compatible: wipe it.

## How to build and test
```bash
./gradlew assembleDebug testDebugUnitTest              # 65 unit tests
npx -y firebase-tools emulators:exec --only auth,firestore --project demo-cafe-roles "node firebase/rules.test.cjs"
```
Manual phone test script: `docs/TEST_PERSONAS.md` (six fake people, about 1 hour).

**Already tested end to end** (app on an Android emulator against local Auth + Firestore emulators with these rules; data seeded through the rules):
- crew Home with the On shift card (overdue task, open-help count);
- My tasks tick and progress ring; claiming a help request;
- crew session page (Scan / Attendance / Tasks, no shift);
- organizer Members & codes, including promoting crew to organizer;
- the shift picker (+5 steps, chips, Whole day, preview, fixed-session clash blocking, move, Late chip);
- guests: crew code refused, participant code accepted, help page, participant schedule, session tiles, announcements, leave;
- a stranger joining from Discover;
- creating an event in the UI (codes + host line) and owner delete.

No crashes. **Not tested:** the camera scan itself (the check-in rules are covered by the rules test), shake, calendar/share apps, dark mode on a real device.

## Where to look hardest
- `firestore.rules` vs every query in `data/repository/*`. A query the rules can't prove safe is refused as a whole (e.g. listing `helpRequests` needs `eventId`, plus `requesterId` for participants). Run the emulator test after any change.
- `navigation/AppNavigation.kt` `eventPage(...)` gate: which roles reach which screens, and what happens when a membership is removed while the screen is open.
- `EventMemberRepository.joinWithCode`: code lookup, role from code, guest restrictions.
- `AttendanceRepository` check-in transaction (no duplicate check-ins, refusal for non-members).
- Event delete (`utils/EventDeleteSteps.kt`): what's left behind (other members' memberships, codes).
- Edge cases: a guest who later registers (not linked; they start fresh), the owner leaving (blocked), and demotion while on the scanner screen.

## Known limits (fine for this deadline; mention them in the report rather than fix)
- No push notifications. The Firebase paid plan would be needed. Reminders are local alarms.
- No floor plans. Guests are not upgraded to accounts.
- Some screens create repositories directly instead of going through a view model.

## House rules for changes
- Small commits, each building and passing tests. Short imperative messages with no trailers.
- Simple code, reusing `ui/components/*` (PressableCard, ActionTile, StatusChip, ChoiceMenu, OverflowMenu, EmptyState, RollingText…) and the theme colours. No new libraries.
- Don't change stored field names without updating `firestore.rules` and its test.
