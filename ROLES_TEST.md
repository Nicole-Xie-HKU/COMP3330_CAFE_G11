# Per-event roles

## Automated checks

From the worktree root, run the Android build and unit suite, then the rules checks. The second command starts disposable Auth and Firestore emulators for the demo project. It uses Node's built-in HTTP client and needs no test libraries.

```sh
./gradlew --offline assembleDebug testDebugUnitTest
npx --offline firebase-tools emulators:exec --only auth,firestore --project demo-cafe-roles "node firebase/rules.test.cjs"
```

## Android walkthrough

Use a fresh test Firebase project with Email/Password and Anonymous sign-in enabled, the project's Android configuration, and the rules from this branch. Keep the guest signed in on a second device so the scanner can read its pass.

1. Register A with a name, email and password. On Home, create E. Open **Members & codes**, copy the crew and participant codes, and confirm A is the owner.
2. Register B. Use **Join with code** and E's crew code, then create F. Home should show **Crew** on E and **Organizer** on F.
3. On another device choose **Continue as Guest** and enter G's display name. Try E's crew code and check the account-required message. Join with E's participant code. Open **Your CAFE pass**. G should have Home and Settings tabs.
4. As A, add a session to E. Open the session's **Tasks**, give B a task, then sign in as B and tick it in **My tasks**. Open E's session scanner and scan G's pass. Check that G moves from **Not yet** to **Arrived**. Scan again to check duplicate handling. A pass from an account outside E should show **Not registered for this event**.
5. With B viewing E, have A change B to Participant. Verify B can read E's schedule, announcements and own help requests. E's staff tools and assigned tasks should disappear. B should still manage F.
6. From Discover, open an unjoined event as an account, tap **Join**, verify Participant on Home, then **Leave event**. Check that an appointed organizer can manage another member's role and team, and only the owner has **Delete**.

The automated suite covers the backend role changes and check-ins. The Android walkthrough and physical QR scan still need device verification.
