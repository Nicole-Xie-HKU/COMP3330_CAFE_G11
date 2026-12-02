# CAFE phone test: step by step with fake people

This walks one tester through every feature by playing six fake people in turn. You keep logging out and in as different people, and you write down the codes as you go.

**Time:** about 60–75 minutes.
**You need:** two Android phones with the app installed (Phone 1 and Phone 2), or one phone plus the Android Studio emulator as Phone 2. Phone 2 mostly shows QR passes for Phone 1 to scan.
**Before you start (Rig):** wipe the Firestore data, and publish `firestore.rules` from this branch in the Firebase console (Firestore → Rules → paste → Publish).

**How to log out:** bottom bar **Settings** → **Log out** → confirm **Log out**.
**How to log in:** Login screen → Email + Password → **Login**.
**Password for every account:** `Cafe1234!`

## The cast
| Person | Email | Role in Robotics Showcase | Role in Board Game Night |
|---|---|---|---|
| Olivia Tan | olivia.tan@example.com | **Owner / Organizer** | – |
| Marcus Lee | marcus.lee@example.com | Crew, later **Organizer** | **Owner / Organizer** |
| Priya Nair | priya.nair@example.com | Crew | – |
| Sofia Chan | sofia.chan@example.com | Participant (joins from Discover) | Participant (joins with a code) |
| Leo (guest, no account) | – | Participant (joins with a code) | – |
| Ben Ho | ben.ho@example.com | **Not a member** (the stranger) | – |

## Write these down as you go
| Thing | Value |
|---|---|
| Robotics crew code | ______ |
| Robotics participant code | ______ |
| Board Game participant code | ______ |

Mark each step ✅ or ❌. If ❌, write what you saw (a screenshot helps) in the results table at the end.

---

## Round 1: Olivia creates the event (Phone 1)
1. Open the app → **Register**. Name `Olivia Tan`, email `olivia.tan@example.com`, password `Cafe1234!` → **Create account**.
   ✅ Home shows "Good …, Olivia Tan", the **Your CAFE pass** card, the **New event** and **Join with code** buttons, and "You haven't joined an event yet."
   ✅ There is **no** role picker on sign-up.
2. Tap **New event**. Event Name `HKU Robotics Showcase`, Description `Robots, demos and a judging panel`, **Choose date** = today → **Create Event**.
   ✅ The event page opens: a coloured cover with the date and name, "Hosted by Olivia Tan", **Share** and **Add to calendar** buttons, an **Organizer** chip, and tiles Schedule, Announcements, Help requests, Members & codes. There is no "Leave event" (she's the owner).
3. Tap **Members & codes**.
   ✅ Two codes are shown: **Crew code** and **Participant code**. ➜ **Write both down.**
   ✅ Olivia is listed with an "Owner" label.
   Tap **Copy** on one code. ✅ It copies (paste it into any text box to check). Tap **Share** → ✅ the share sheet opens with "Join my CAFE event as … with code …". Cancel it.
4. Back → **Schedule** → **Add Session**. Add these 4 sessions. For each, set the times with the **Choose start time** / **Choose end time** pickers → **Create Session**.
   | Title | Location | Start | End | Fixed time |
   |---|---|---|---|---|
   | Doors open | Main Hall | 1 hour from now | +30 min | off |
   | Robot demos | Lab 2 | +30 min after that | +60 min | off |
   | Lunch | Canteen | after demos | +45 min | **on** |
   | Judging | Main Hall | after lunch | +60 min | off |
   ✅ The Sessions screen shows a timeline: times on the left, a line with dots, and cards. Lunch has a 🔒 **Fixed** chip. One card says **Next**.
5. Back to the event page → **Announcements** → type `Welcome! Doors open at Main Hall.` → send (paper-plane button).
   ✅ The message appears as a card.
6. Event page → **Share**. ✅ The share sheet shows the event name, date, the first start time and the description. Cancel.
   Tap **Add to calendar**. ✅ The phone's calendar app opens a new entry for the event (don't save it unless you want to).
7. **Log out.**

## Round 2: Marcus joins as crew, then makes his own event (Phone 1)
1. **Register** Marcus Lee (`marcus.lee@example.com`).
2. Home → **Join with code** → type the **Robotics crew code** → **Join**.
   ✅ The event page opens with a **Crew** chip. Tiles: Schedule, Announcements, Help requests. **No** Members & codes, **no** Edit menu, and a **Leave event** button.
3. Home → **New event**: Name `Board Game Night`, any description, date tomorrow → **Create Event**.
   ✅ Marcus is **Organizer** of Board Game Night.
   Home ✅ shows **both** events: Robotics with a Crew chip, Board Game Night with an Organizer chip.
4. Board Game Night → **Members & codes**. ➜ **Write down the Board Game participant code.** (Tip: on the New event screen, tap **Choose date**, tap a day, then **OK**; the date shows under the description.)
5. **Log out.**

## Round 3: Priya joins as crew (Phone 1)
1. **Register** Priya Nair. Home → **Join with code** → Robotics **crew** code → **Join**. ✅ Crew chip.
2. **Log out.**

## Round 4: Sofia, a participant with an account (Phone 2)
1. **Register** Sofia Chan.
2. Bottom bar **Discover**. ✅ Both events are listed. Try the search box (type `robot`) ✅ the list filters. Try **Sort: Newest** chip → **A-Z** ✅ the order changes.
3. Open **HKU Robotics Showcase**. ✅ A **Join** button (she isn't a member yet). Tap **Join**.
   ✅ The page now shows a **Participant** chip; tiles Schedule, Announcements, **Need help**; and **Leave event**.
4. Home → **Join with code** → the **Board Game participant code** → **Join**. ✅ Participant in Board Game Night too.
5. Home → tap **Your CAFE pass**. ✅ The card opens with a QR code and the screen gets brighter. **Leave this showing**; Phone 1 will scan it in Round 7.

## Round 5: Leo, a guest with no account (Phone 2, after Round 7, or a third phone)
*If you only have two phones, do this after Round 7, with Sofia logged out of Phone 2.*
1. Login screen → **Continue as Guest**. ✅ It asks for your display name: type `Leo` → **Save**.
2. ✅ Home shows the pass, **Join with code** and **no** New event button. The bottom bar is only **Home** and **Settings**.
3. **Join with code** → the Robotics **crew** code → **Join**. ✅ Refused with "Create an account to join as crew". Delete the code.
   Now the Robotics **participant** code → **Join**. ✅ Participant chip.
4. Open the event → **Need help**. Where are you? `Lab 2 door`. What do you need? `Can't find the demo room` → **Send**.
   ✅ Your request shows "Waiting for crew".
5. Open **Your CAFE pass** and leave the QR showing for the scan in Round 7.

## Round 6: Olivia gives out tasks and moves the schedule (Phone 1)
1. Log in as Olivia → Robotics → **Schedule** → **Doors open** → **Tasks**.
   - Task `Set up registration desk`, **When ▾** → `30 min before start`, **Give it to ▾** → **Marcus Lee** → **Add task**.
   - Task `Print name badges`, `15 min before start`, **Priya Nair** → **Add task**.
   ✅ Both tasks appear with their computed times. The crew list holds **only** Marcus, Priya and Olivia (not Sofia or Leo).
2. **Preview only:** back to Sessions → open **Doors open** → tap the **Running late or early?** card.
   - Tap **+** (Plus 5 minutes) four times. ✅ The amount reads **+20 min**.
   - Try the quick chips (−15 / +10 / +15 / +30).
   - Switch the scope between **From Doors open** and **Whole day**. ✅ The preview lists each session as old time → new time, ✅ "Lunch stays at …" (fixed), and ✅ "Overlaps with Lunch." in red with **no** Move button, because the fixed lunch is in the way. This is correct.
3. **A real move:** go back to Sessions → open **Judging** (after lunch) → **Running late or early?** → **+30 min**.
   ✅ The button reads **Move 1 sessions by +30 min**. Tap it. ✅ A beep, "Schedule moved.", and an **Undo last shift** button.
   Tap **Undo last shift** ✅ it goes back, then do **+30** again so the schedule ends up late.
4. Back to the Sessions timeline. ✅ Judging shows the new times and a **Late +30** chip.
5. **Linked tasks follow:** add a task to **Judging** (Tasks → `Print score sheets`, `20 min before start`, Marcus), note its time, shift Judging **+15**, then reopen its Tasks. ✅ The task time moved +15 too.
6. Event page → **Members & codes** → Marcus's **Crew ▾** → **Organizer**. ✅ Marcus is now listed as an organizer.
7. **Log out.**

## Round 7: Marcus on shift: tasks, scanning, help (Phone 1 scans Phone 2)
1. Log in as Marcus.
   ✅ Home has an **On shift** card showing his next task ("Set up registration desk") with a countdown (or **Overdue**), and "1 open help request" if Leo has already asked.
2. Bottom bar **My tasks**. ✅ A progress ring "0/1", the task card with its time.
   Tap the task card. ✅ It ticks green, the text is struck through, and the ring shows 1/1. Tap again to untick, then tick it again.
3. Robotics → event page. ✅ Marcus is now **Organizer**: Members & codes and the Edit menu are visible, but **no Delete** (only Olivia, the owner, can delete).
4. Schedule → **Doors open** → **Scan check-ins** → allow the camera.
   ✅ A viewfinder with white corners and a moving green line.
   Point it at **Sofia's QR** on Phone 2. ✅ A green tick card, "Sofia Chan checked in", a beep and a buzz. Tap **Scan Next**.
5. Scan **Leo's QR** (guest) the same way. ✅ Accepted.
6. **Stranger test:** on Phone 2, log out, **Register** `Ben Ho`, and open his pass. Scan it with Phone 1.
   ✅ **Refused**: "Not registered for this event".
7. Back → **Attendance**. ✅ The ring shows the number checked in. The **Not yet / Arrived** tabs list the right people.
8. Event → **Help requests**. ✅ Leo's request shows "Waiting for crew". Tap **I will go**.
   ✅ It changes to "Marcus Lee is coming". (If Leo is logged in on Phone 2, his request page updates by itself.) Tap **Done**. ✅ "Done".
9. **Log out.**

## Round 8: Priya, crew who gets demoted (Phone 1)
1. Log in as Priya → **My tasks** → tick "Print name badges".
2. Log out → log in as **Olivia** → Members & codes → Priya → role **Participant**. Log out.
3. Log in as **Priya** → Robotics. ✅ Participant chip. Help requests is gone and Need help is shown instead. In Schedule → a session, ✅ no Scan or Tasks.
4. **Log out.**

## Round 9: Sofia as participant (Phone 2)
1. Log in as Sofia → Robotics → **Schedule**.
   ✅ Read-only timeline: Late chips, the live session highlighted with a pulsing dot if the time is right.
   Tap a session → ✅ the time, location, and **Directions / Calendar / Share** tiles (try each).
2. **Announcements** ✅ shows Olivia's welcome message. ✅ No text box (participants can't post).
3. **Need help** via the **shake**: open the event schedule and shake the phone firmly. ✅ The help page opens with a beep and a buzz.
4. Event page → **Leave event** → ✅ the event disappears from Home. Rejoin it from **Discover**.
5. **Settings** → Appearance **Dark**. ✅ The whole app turns dark brown/green. Close and reopen the app ✅ it stays dark. Switch back to **System**.
   **About** → ✅ the credits dialog.
6. **Offline:** turn on airplane mode → open Robotics → Schedule. ✅ The saved schedule still shows with the "Offline" banner. Turn airplane mode off.
7. **Log out.**

## Round 10: Owner-only actions (Phone 1)
1. Log in as Olivia → Robotics → ⋮ menu → **Edit** → change the description → save. ✅ Updated, and still "Hosted by Olivia Tan".
2. Log in as Marcus → Board Game Night → ⋮ → **Delete** → confirm.
   ✅ The event is gone from his Home. Sofia's Home no longer lists it either (check on Phone 2).
3. Log in as Olivia → Members & codes → **Remove** Leo → confirm.
   ✅ On Phone 2, as Leo (guest), the event disappears from Home.

---

## Results
| Round | Step | ✅/❌ | What went wrong |
|---|---|---|---|
| | | | |
| | | | |
| | | | |

**Most important checks** (tell Rig first if any fail):
- Crew code joins as crew; guests can't use it.
- Linked tasks move with the shift.
- A stranger's QR is refused.
- A demoted crew member loses scan and tasks.
- Only the owner can delete.
