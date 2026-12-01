# Round 7 plan: task memory, UI rework, Telugu voice

Status: draft for owner review. Nothing in Parts 1 or 2 starts until the owner says so. Part 3 (Telugu voice) is already done in the working tree, not committed.

---

## Part 1. Tool architecture and task memory

### What is wrong today (found in code)

| # | Problem | Where | Effect the owner sees |
|---|---|---|---|
| 1 | Three different ways to make a reminder: `note_task` (type reminder), `set_reminder` (minutes from now), `phone_action` ("remind me every day…") | `CareEngine.execute`, `SimhaTools` L123/327, `intent/Runner` | The AI picks one at random. Only `phone_action` reminders show on the Reminders screen |
| 2 | `note_task` and `set_reminder` reminders are only an alarm (`Wake.scheduleFollowUp`). They are never saved to the Agenda table | `CareEngine.kt` L148–157 | Simha "forgets" them. They can't be listed, edited or cancelled |
| 3 | No tools to list, change or delete a reminder | `SimhaTools` | "Move my 5 pm reminder to 6" fails or makes a second one |
| 4 | Alarm id = `7000 + minute % 900`. Two follow-ups at the same minute (or 15 h apart) share an id | `Wake.kt` L109 | A new reminder silently overwrites an old one |
| 5 | `repeat` slot is captured but ignored | `CareEngine.note` / `execute` | "Every day at 9" becomes once |
| 6 | Half-filled forms live in memory with a 20-minute expiry | `FormStack` | If the app is closed mid-question, the task is lost |
| 7 | Tools are loaded by trigger words. "Change it to 6" has no trigger word | `ToolIndex.toolsFor` | The AI does not even have the reminder tools on that turn |
| 8 | Tool results return no id. The AI can't say "that one" next turn | all task tools | Follow-up edits guess by text |

### Target design: one task store, one set of verbs

1. **One source of truth.** Every reminder, follow-up and medicine reminder is an `AgendaItem` row (Room). Alarms are rebuilt from the table (`Wake.scheduleAll`). Nothing schedules an alarm without a row.
2. **Four task tools, replacing `set_reminder` and the reminder half of `note_task`:**
   - `task_create(what, when, repeat?)` returns `{id, what, when_spoken}`
   - `task_list(filter?)` returns the next 10 with short ids (`r1`, `r2`…)
   - `task_update(ref, what?, when?, repeat?, active?)`
   - `task_delete(ref)` needs read-back and an explicit yes (`confirmed: true`), and can be undone
   `ref` accepts an id, "last", or words ("sugar tablet", "5 pm"). A pure-Kotlin `TaskResolver` matches it. Several matches: it asks "Which one: A or B?" (code-composed, no AI).
3. **Working memory per conversation.** `CareEngine` keeps `lastTouched` (last 3 task ids). The situation brief always lists today's upcoming tasks and the last touched one, so "change it to 6" resolves.
4. **Always-on task tools.** While any agenda item exists, `task_*` are in the core tool set (they are small). This removes the trigger-word gap.
5. **Stable alarm ids.** Request code = hash of the `AgendaItem.id`. No more clashes.
6. **Repeat works.** `Clock` and `Recur` parse "every day / weekdays / every Monday / every 2 hours" in 5 languages.
7. **Forms survive restarts.** Open forms are stored in DataStore with the 20-minute expiry kept.
8. **Medicine edits.** Add `update_medicine(name, times?, dose?)` and `remove_medicine(name, confirmed)`. Today `add_medicine` only adds times.
9. **Tests (JVM, CI):** resolver ("it", "the 5 pm one", Telugu/Hindi words), create→update→delete round-trip, alarm id uniqueness, repeat parse, a 20-turn scripted conversation replayed against a fake LLM.

Files: `agenda/Agenda.kt`, `care/CareEngine.kt`, `care/Forms.kt`, `care/ToolIndex.kt`, new `care/TaskResolver.kt`, `llm/SimhaTools.kt`, `llm/Guardian.kt` (prompt: "use task tools; always use the id you got back"), `wake/Wake.kt`, `ui/talk/TalkViewModel.kt` (host), strings ×5.

---

## Part 2. UI/UX review of current screens

Principles used: genre-first, one signature moment, time-to-first-value, designed empty/error/win states, recovery over perfection, gifts not receipts, squircle, calm hierarchy (ui-video-lessons, ui-psychology, G2).

### Ratings

| Screen | Score | Works | Breaks |
|---|---|---|---|
| Home | 6/10 | Strong orb as signature; clear Tap to talk / Get help | Status chip and warning card text cut off ("just no…", "fix in Settings" clipped); the orb takes ~35% of the screen and does nothing until tapped; the warning is a dead end with no button; tiles "Call Vicky" / "Reminders" show no state (when is the next reminder?) |
| Health | 5/10 | Clear grouping; "I don't feel well" is easy to find | "No doses due today" and "Nothing yet today" are receipts, not gifts: two empty cards in a row; "Get help now" duplicates Home; no progress or streak; the red card competes with the real emergency button |
| Settings | 7/10 | Permission banner plus one gold fix-all button is right; grouped list is clean | Two warnings stacked (banner + gold button) push content down; "AI and voice" doesn't show which voice is on; no voice preview |

### Changes

**Home**
1. The status line wraps to 2 lines max with no ellipsis. Move "last talked" under the greeting as a caption.
2. Replace the "can't speak" card with a recovery card: one line of cause plus a **Fix now** button that opens the exact setting. It disappears when fixed (the win state shows a small tick for 2 s).
3. Make the orb 25% smaller. Below it, a **Next up** card: "Next: Metformin at 8:00 pm · Water check at 6:00 pm", tap to see the agenda. This gives value in the first second.
4. Tiles show live state: "Reminders · 3 today", "Call Vicky · last call Sunday".
5. Keep Tap to talk / Get help now as the only two bottom actions (current layout is right).

**Health**
1. Merge "Medicines" and "Today so far" into one **Today** card: dose ring (taken/total), water, mood. With no data it shows a designed empty state with one action: "Tell Simha how your day went".
2. "I don't feel well" becomes a calm outlined card (not filled red). Red is reserved for emergency.
3. Remove the duplicate "Get help now" from Health. It stays on Home and in the emergency flow.
4. Win state: when all doses are taken, a small completion moment (G2 gift, haptic if on).

**Settings**
1. One combined permission card: title, one line, gold button inside the card.
2. The "AI and voice" row shows a subtitle with the current voice ("Kavitha · Telugu"), plus a **Voice** page with a preview button per language (the voice picker from the round 6 backlog).

**Everywhere**
- No clipped text at fontScale 1.3. Add Paparazzi shots at fontScale 1.3 for Home, Health and Settings.
- Agenda screen gets edit (tap → time/what/repeat sheet) and swipe-to-delete with undo. Same verbs as the voice tools, same table.

---

## Part 3. Telugu voice (done, awaiting commit)

Cause: Telugu used bulbul:v3 speaker `neha`, a general voice. Sarvam's docs list a purpose-built Telugu conversational persona in the newer model.

Change:
- Telugu (`te-IN`) now uses `bulbul:v4-flash` + `kavitha_te_conversation` with `enable_preprocessing: true` (numbers and English words read naturally).
- If that call fails (model or speaker rejected), the same text is retried once with bulbul:v3 `priya`, so the user always hears a voice.
- Other languages unchanged. Kannada stays `neha`.
- Test added in `SarvamHealthTest.ttsBodyShape`.

Next: if Kavitha still sounds wrong, try `pooja_te_conversation` (one-line change), then the Settings voice picker from Part 2.

Files changed: `voice/Sarvam.kt`, `voice/SarvamClient.kt`, `test/SarvamHealthTest.kt`.

---

## Part 4. Personal-assistant-level tools

Goal: Simha manages **things**, not one-off actions. Part 1 is the base. Part 4 widens it to every kind of item.

### Building blocks

| # | Block | What it means | Unlocks |
|---|---|---|---|
| 1 | One store of things | Reminders, medicines, appointments, contacts and notes are Room rows with ids. Alarms and notifications are rebuilt from rows | "What do I have tomorrow?" gives one full answer |
| 2 | Same verbs for everything | `item_create`, `item_find`, `item_update`, `item_delete`, `undo`, with `kind` as a parameter, instead of many special tools | Editing works the same for every kind |
| 3 | Working memory | Last 3 touched items plus today's agenda in every turn. `TaskResolver` (Kotlin) resolves "it", "that one", "the 5 pm one" before the AI | "Change it to 6", "cancel the second one" |
| 4 | AI plans, code acts | The AI proposes a call. Code validates it, confirms risky calls, executes, and writes an undo entry to the journal. The AI never touches alarms or the DB directly | No silent errors; "undo that" always works |
| 5 | Multi-step plans | Up to 4 chained tool steps per request; each step can use ids and times from the step before | "After my doctor visit, remind me to buy the new tablets and tell my son what the doctor said" |
| 6 | Event triggers | Triggers beyond clock time: "after lunch", "when I take my BP tablet", "2 days before refill", "if I don't reply in 30 min" | Routine-based reminders |
| 7 | Proactive | Morning briefing (meds, appointments, heat), evening wrap-up, missed-item nudges, routines learned from the memory graph ("you usually walk at 6") | Simha speaks first |
| 8 | Phone integrations | Calendar (CalendarProvider), contacts, SMS and WhatsApp share intents, maps, camera for prescriptions, notes. All local, nothing synced | "Add my eye checkup on Friday at 10 to my calendar" |

### Reliability rules

- **Tools per turn:** at most ~12. The `item_*` verbs are always on; the rest come through `find_tool`.
- **Tool result shape:** `{id, status, spoken, next_hint}`. Errors tell the AI how to recover ("time missing, ask: what time?").
- **Confirmation:** delete, call, money and contacts need read-back and a yes. Everything else runs directly and can be undone.
- **Model routing:** Sarvam 105B handles normal turns. Requests needing 3 or more steps are planned by the Gemma helper; code still executes them.
- **Conversation evals:** about 150 scripted conversations in 5 languages (create, edit, "it", cancel, multi-step, mixed language). Fast checks run on every CI build against a fake LLM. Nightly runs use the real model with scores, and a drop blocks the `main` release.

### Steps

1. Part 1 (one store, task verbs, resolver, unique alarm ids).
2. Generalize to `item_*` for medicines, appointments, notes and contacts, plus `undo`. New `Appointment` and `Note` kinds in Room (DB migration).
3. Multi-step plans plus event triggers (`Trigger` table: time, event, after-item, no-reply).
4. Morning briefing, evening wrap-up, learned routines (Reviewer proposes; the person accepts once by voice).
5. Calendar and messaging integrations (each behind its own permission and audit entry).
6. Eval suite grows from step 1; nightly real-model run from step 2.

Files: `agenda/`, new `items/` (store, verbs, resolver, journal), `care/CareEngine.kt`, `care/ToolIndex.kt`, `care/Reviewer.kt`, `llm/SimhaTools.kt`, `llm/Agent.kt` (step cap 4, plan via helper), `llm/Helper.kt`, `wake/Wake.kt`, `phone/` (calendar, share), `.github/workflows/` (nightly evals), strings ×5.

---

## Order of work

1. Commit and push Part 3, then test beta on the phone (Telugu). (Done: cf70d45.)
2. Part 1, steps 1–5 (store, tools, resolver, ids), then CI.
3. Part 1, steps 6–9 (repeat, persisted forms, medicine edit, tests).
4. Part 2, Home, then Health, then Settings + Voice page.
5. Part 4, steps 2–6, one step per beta.
6. Beta, then owner phone test, then `main` on approval.

---

## Summary in ASD-STE100 (Simplified Technical English)

1. Simha has three procedures to make a reminder. Only one procedure keeps a record. Thus, Simha cannot find, change or delete most reminders.
2. We will keep all reminders in one table. We will give Simha four tools: create, list, change and delete. Each tool gives back a reference number.
3. Simha will use the reference number to change the correct reminder. If two reminders agree with the request, Simha will ask which one.
4. We will make the alarm numbers unique. Then, a new reminder cannot erase an old reminder.
5. On the Home screen, text is cut off. We will make the text fit. We will show the next task below the orb.
6. On the Health screen, two cards are empty. We will make one "Today" card. This card shows what you did today.
7. Red is for emergencies only. We will remove red from cards that are not emergencies.
8. The Telugu voice was not natural. We changed it to a Telugu conversation voice. If this voice fails, the system uses the old voice.
9. Simha will keep medicines, appointments, notes and contacts in the same way. Each item has a number. The same five commands operate all items.
10. Simha will do up to four steps for one request. The software does each step. The software asks for a "yes" before dangerous steps.
11. Simha will speak first in the morning and in the evening. Simha will tell you about missed items.
12. Each night, a test procedure runs 150 recorded conversations. If the result is worse, do not release.
13. Do the work in this sequence: voice, reminders, screens, assistant tools. Test each step on a phone before you continue.

## Summary like you are 5

- **Reminders:** Simha writes some reminders on sticky notes that fall off the fridge. We give Simha one notebook. Every reminder gets a number, so Simha can find it and fix it when you say "change that one".
- **Screens:** Some words on the screen get cut in half, and some boxes say "nothing here" without helping. We make the words fit, show what's coming next, and keep red only for real danger.
- **Assistant:** Simha gets one big notebook for everything (medicines, doctor visits, notes, people) and learns five words: add, find, change, remove, undo. It can do a few things in a row from one sentence, says good morning with your plan for the day, and every night a robot practises 150 chats with it to check it didn't get worse.
- **Telugu voice:** The old Telugu voice sounded like a robot reading. Now Simha uses a voice made for chatting in Telugu. If that one is busy, the old one fills in.
