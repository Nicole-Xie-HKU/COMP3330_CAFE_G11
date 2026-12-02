const assert = require("node:assert/strict");
const { randomUUID, randomInt } = require("node:crypto");

const project = "demo-cafe-roles";
const authUrl = "http://127.0.0.1:19099/identitytoolkit.googleapis.com/v1";
const documents = `projects/${project}/databases/(default)/documents`;
const url = `http://127.0.0.1:18080/v1/${documents}`;
const run = randomUUID();
let checks = 0;

async function signUp(name, guest = false) {
  const email = name.toLowerCase() + run + "@example.test";
  const body = guest ? {} : { email, password: "example-password" };
  const response = await fetch(authUrl + "/accounts:signUp?key=demo", {
    method: "POST", headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ ...body, returnSecureToken: true })
  });
  assert.equal(response.status, 200);
  const { localId: uid, idToken: token } = await response.json();
  const user = { uid, name, token };
  if (!guest) {
    await check("register " + name, put(user, "users/" + uid, { id: uid, name, email, participantQrCode: "CAFE-" + uid }));
  }
  return user;
}

function fields(data) {
  return Object.fromEntries(Object.entries(data).map(([key, value]) => {
    const field = { string: "stringValue", number: "integerValue", boolean: "booleanValue" }[typeof value];
    return [key, { [field]: value }];
  }));
}

function write(path, data) {
  return { update: { name: documents + "/" + path, fields: fields(data) } };
}

function call(user, method, path, body) {
  return fetch(url + path, {
    method, headers: { Authorization: "Bearer " + user.token, "Content-Type": "application/json" },
    body: body === undefined ? undefined : JSON.stringify(body)
  });
}

const commit = (u, writes) => call(u, "POST", ":commit", { writes });
const get = (u, path) => call(u, "GET", "/" + path);
const put = (u, path, data) => commit(u, [write(path, data)]);
const remove = (u, path) => commit(u, [{ delete: documents + "/" + path }]);

function query(u, collection, filters = {}) {
  const matches = Object.entries(filters).map(([fieldPath, stringValue]) => ({
    fieldFilter: { field: { fieldPath }, op: "EQUAL", value: { stringValue } }
  }));
  const where = matches.length > 1 ? { compositeFilter: { op: "AND", filters: matches } } : matches[0];
  return call(u, "POST", ":runQuery", { structuredQuery: { from: [{ collectionId: collection }], where } });
}

async function check(label, request, status = 200) {
  const response = await request;
  const body = await response.json();
  assert.equal(response.status, status, label + ": " + JSON.stringify(body));
  checks++;
  return body;
}

function event(id, owner) {
  return { id, name: id, description: "Test event", date: "2026-12-04", organizerId: owner.uid, createdAt: 1, hostName: owner.name };
}
function membership(e, u, role, code = "") {
  return { eventId: e, userId: u.uid, name: u.name, role, code, teamName: "", joinedAt: 1 };
}
const memberPath = (e, u) => "eventMembers/" + e + "_" + u.uid;
function newCode() {
  const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  return Array.from({ length: 6 }, () => alphabet[randomInt(alphabet.length)]).join("");
}
function eventWrites(e, u, crew, participant) {
  return [
    write("events/" + e, event(e, u)),
    write(memberPath(e, u), membership(e, u, "Organizer")),
    write("eventCodes/" + crew, { eventId: e, role: "Crew" }),
    write("eventCodes/" + participant, { eventId: e, role: "Participant" })
  ];
}

async function main() {
  const a = await signUp("A"), b = await signUp("B"), g = await signUp("Guest", true), c = await signUp("C");
  const e = "E-" + run, f = "F-" + run;
  const codes = new Set();
  while (codes.size < 4) codes.add(newCode());
  const [crew, participant, fCrew, fParticipant] = codes;
  await check("event and membership are atomic", put(a, "events/" + e, event(e, a)), 403);
  await check("create E and codes", commit(a, eventWrites(e, a, crew, participant)));
  await check("guest cannot create an event", commit(g, eventWrites(f, g, fCrew, fParticipant)), 403);
  await check("account Discover", query(b, "events"));
  await check("guest cannot discover", query(g, "events"), 403);
  await check("guest cannot open unjoined event", get(g, "events/" + e), 403);
  await check("owner lists E codes", query(a, "eventCodes", { eventId: e }));
  await check("outsider cannot list codes", query(b, "eventCodes", { eventId: e }), 403);
  await check("outsider cannot make codes", put(b, "eventCodes/" + fCrew, { eventId: e, role: "Crew" }), 403);
  await check("signed in guest looks up code", get(g, "eventCodes/" + participant));
  await check("join transaction can read absent membership", get(b, memberPath(e, b)), 404);
  const bMember = membership(e, b, "Crew", crew), gMember = membership(e, g, "Participant", participant);
  await check("role must match code", put(b, memberPath(e, b), { ...bMember, code: participant }), 403);
  await check("guest cannot join crew", put(g, memberPath(e, g), membership(e, g, "Crew", crew)), 403);
  await check("guest requires participant code", put(g, memberPath(e, g), { ...gMember, code: "" }), 403);
  await check("B joins crew", put(b, memberPath(e, b), bMember));
  await check("B owns F", commit(b, eventWrites(f, b, fCrew, fParticipant)));
  await check("code is specific to E", put(g, memberPath(f, g), { ...gMember, eventId: f }), 403);
  await check("G joins E", put(g, memberPath(e, g), gMember));
  await check("guest can now open E", get(g, "events/" + e));
  assert.equal((await check("B home memberships", query(b, "eventMembers", { userId: b.uid }))).length, 2);
  await check("crew cannot promote themselves", put(b, memberPath(e, b), { ...bMember, role: "Organizer" }), 403);
  await check("guest cannot become staff", put(a, memberPath(e, g), { ...gMember, role: "Crew" }), 403);
  await check("participant self join from Discover", put(c, memberPath(e, c), membership(e, c, "Participant")));
  await check("participant can leave", remove(c, memberPath(e, c)));
  await check("owner cannot leave", remove(a, memberPath(e, a)), 403);

  const sid = "S-" + run, tid = "T-" + run;
  const session = { id: sid, eventId: e, title: "Welcome", location: "Hall", startTime: "09:00", endTime: "10:00", fixedTime: false, movedMinutes: 0 };
  await check("create session", put(a, "sessions/" + sid, session));
  await check("guest schedule", query(g, "sessions", { eventId: e }));
  await check("crew cannot shift sessions", put(b, "sessions/" + sid, { ...session, startTime: "09:30" }), 403);
  await check("other event owner cannot edit E", put(b, "events/" + e, { ...event(e, a), name: "Edit" }), 403);
  const task = { id: tid, eventId: e, sessionId: sid, title: "Set up", crewId: b.uid, crewName: b.name, done: false, completed: false };
  await check("assign B", put(a, "tasks/" + tid, task));
  await check("cannot assign guest", put(a, "tasks/" + tid, { ...task, crewId: g.uid }), 403);
  await check("assigned tasks query", query(b, "tasks", { eventId: e, crewId: b.uid }));
  await check("only the assignee ticks a task", put(a, "tasks/" + tid, { ...task, done: true, completed: true }), 403);
  await check("B ticks own task", put(b, "tasks/" + tid, { ...task, done: true, completed: true }));
  await check("crew cannot rename task", put(b, "tasks/" + tid, { ...task, title: "Changed" }), 403);
  await check("guest cannot list tasks", query(g, "tasks", { eventId: e }), 403);
  await check("crew attendance roster", query(b, "eventMembers", { eventId: e, role: "Participant" }));
  await check("scanner can read stranger as missing", get(b, memberPath(e, c)), 404);

  function scan(target) {
    const id = [e, sid, target.uid].join("_");
    const record = write("attendance/" + id, { id, eventId: e, sessionId: sid, participantId: target.uid, participantName: target.name, checkedInBy: b.uid });
    record.updateTransforms = [{ fieldPath: "checkedInAt", setToServerValue: "REQUEST_TIME" }];
    return commit(b, [record]);
  }
  await check("scanner reads absent attendance", get(b, "attendance/" + [e,sid,g.uid].join("_")), 404);
  await check("scan G", scan(g));
  await check("reject duplicate attendance write", scan(g), 403);
  await check("reject stranger", scan(c), 403);
  await check("per-session attendance", query(b, "attendance", { eventId: e, sessionId: sid }));

  const help = { id: run, eventId: e, requesterId: g.uid, requesterName: g.name, status: "open", note: "", place: "Hall", crewName: "", createdAt: 1 };
  await check("guest asks for help", put(g, "helpRequests/" + run, help));
  await check("guest reads own requests", query(g, "helpRequests", { eventId: e, requesterId: g.uid }));
  await check("guest cannot list everyone's requests", query(g, "helpRequests", { eventId: e }), 403);
  const claimed = { ...help, crewName: b.name, status: "claimed" };
  await check("crew claims help", put(b, "helpRequests/" + run, claimed));
  await check("crew finishes help", put(b, "helpRequests/" + run, { ...claimed, status: "done" }));
  await check("crew lists all help for the event", query(b, "helpRequests", { eventId: e }));
  await check("crew lists own tasks for the event", query(b, "tasks", { eventId: e, crewId: b.uid }));

  const promoted = { ...bMember, role: "Organizer", teamName: "Stage" };
  await check("A appoints another organizer", put(a, memberPath(e, b), promoted));
  await check("appointed organizer edits E", put(b, "events/" + e, { ...event(e, a), name: "Edited" }));
  await check("appointed organizer sees codes", query(b, "eventCodes", { eventId: e }));
  await check("appointed organizer cannot delete E", remove(b, "events/" + e), 403);
  await check("appointed organizer cannot demote owner", put(b, memberPath(e, a), membership(e, a, "Participant")), 403);
  await check("appointed organizer cannot remove owner", remove(b, memberPath(e, a)), 403);
  const post = { id: run, eventId: e, text: "Doors open", createdAt: 1 };
  await check("appointed organizer posts", put(b, "announcements/" + run, post));
  await check("guest reads announcements", query(g, "announcements", { eventId: e }));
  await check("demote B", put(a, memberPath(e, b), { ...promoted, role: "Participant" }));
  await check("old crew code cannot update membership", put(b, memberPath(e, b), bMember), 403);
  await check("demoted B cannot tick tasks", put(b, "tasks/" + tid, task), 403);
  await check("demoted B cannot read attendance", query(b, "attendance", { eventId: e }), 403);
  await check("demoted B cannot scan", scan(a), 403);
  await check("B still organizer of F", query(b, "eventCodes", { eventId: f }));
  await check("remove G", remove(a, memberPath(e, g)));
  await check("removed guest loses schedule", get(g, "sessions/" + sid), 403);
  await check("removed guest loses event", get(g, "events/" + e), 403);
  await check("owner deletes F and its owner membership and codes", commit(b, [
    "events/" + f, memberPath(f, b), "eventCodes/" + fCrew, "eventCodes/" + fParticipant
  ].map(path => ({ delete: documents + "/" + path }))));
  console.log(`Passed ${checks} Auth and Firestore emulator checks.`);
}

main().catch(error => { console.error(error.message); process.exitCode = 1; });
