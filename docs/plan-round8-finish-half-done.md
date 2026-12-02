# Round 8 plan: finish the half-done features

Status: plan only. Starts when the owner says "start round 8".
Run mode: all phases back to back in one go. No stopping to ask between phases. One review pass, then one commit, one push and one CI watch at the end. If CI fails, fix it and push again until it passes.

Rules that apply to every phase: strings in all 5 languages, no hardcoded text, targets 56dp or more, body text 20sp or more, no exclamation marks, every change undoable where it edits data, and every new pure function gets a unit test.

---

## Phase 1: Medicines on the Reminders screen

Problem: medicine reminders live in the medicines table, so the Reminders screen does not show them.

Work:
1. The Reminders screen gets a "Medicines" section above the reminders: one row per medicine time (name, dose, time), read from `vm.medicines`.
2. Tapping a row opens the medicine editor (times, dose) and saves through the same path as `update_medicine`, with undo.
3. A switch per medicine row pauses and resumes the medicine (sets `active`).
4. `find_items` with kind "all" already lists medicines. No change needed.

Files: `ui/Reminders.kt`, `ui/meds/MedicinesScreen.kt` (reuse the editor), strings.
Test: a screenshot of the Reminders list with a medicine section.

## Phase 2: Appointments screen and "New appointment" button

Problem: appointments can only be added by voice.

Work:
1. The Reminders screen gets a second bottom button, "New appointment", which opens a form: what, date picker, time picker, remind-before chips (30 min, 1 h, 1 day) and an "Add to phone calendar" switch.
2. Save uses `Appointments.item`, the same as `add_appointment`, plus the calendar intent when the switch is on.
3. Appointment rows show the date as a weekday and short date, not the ISO string.
4. Home "Next up" shows the next appointment when it is today or tomorrow.

Files: new `ui/Appointments.kt`, `ui/Reminders.kt`, `ui/Home.kt`, strings.
Tests: `Appointments.item` edge cases (lead longer than time left, midnight) and a screenshot of the form.

## Phase 3: Notes screen

Problem: notes exist only by voice.

Work:
1. Health > "What Simha knows" gets a "Notes" section: list (newest first), tap to edit the text, swipe to delete with undo, and an "Add note" field.
2. Uses `sl.notes` (the `note` table, already migrated).

Files: `ui/Knows.kt`, strings.
Test: a screenshot of the notes section, empty and filled.

## Phase 4: Event reminders, fully editable

Problem: after-event reminders cannot change their event or minutes, and the no-reply trigger is missing.

Work:
1. A new tool `change_after(ref, after?, minutes?)` rebuilds the `event:` rule through `Triggers.rule`. The reminder editor on the Reminders screen gets event chips (each medicine, breakfast, lunch, dinner, any meal) and minute chips (0, 15, 30, 60).
2. A no-reply trigger, `event:noreply:<minutes>`. When a Simha check-in or reminder gets no reply in N minutes, speak the follow-up once. This hooks the existing Wake retry path (`WakeRequest` retry), not the escalation `RulesEngine`, so it can never escalate.
3. Medicine triggers also fire from the notification "Taken" button. This is already covered through `GuardianRepo.logDose`; add a test that proves it.

Files: `care/Assist.kt`, `care/CareEngine.kt`, `llm/SimhaTools.kt`, `care/ToolIndex.kt`, `wake/Wake.kt`, `ui/Reminders.kt`, strings.
Tests: Triggers rule rebuild, noreply parse, and no escalation from noreply.

## Phase 5: Meals and routines

Problem: meal triggers fire only when the person tells Simha they ate, and routine hints are only suggested.

Work:
1. The evening and lunch check-ins ask "Have you had lunch?" (and the same for other meals) when an active meal trigger exists. A yes logs the meal and fires the trigger.
2. Routine hint follow-through: when the person agrees, `update_medicine` moves the time. Add a guard so the hint is offered once per medicine per 14 days (stored in CareStore).
3. Wake-time learning (`Routine.learn`) already exists. Surface it in the brief as "usually wakes at HH:MM".

Files: `care/CareEngine.kt`, `care/Assist.kt`, `llm/Guardian.kt` (reason text), `wake/Wake.kt`.
Tests: hint cooldown and meal-ask only when a trigger exists.

## Phase 6: Pill-count parsing

Problem: spoken numbers that run together in Kannada, Telugu and Tamil are not understood, and half tablets are rounded up.

Work:
1. `care/Counts.kt` gets number words for kn/te/ta (1–100, compound forms) using the same normalize approach as `Clock`.
2. Half and quarter tablets ("half", "आधा", "అర", "ಅರ್ಧ", "அரை") are stored as tenths in the existing Int fields, so no migration is needed. Stock subtracts 5 tenths for half a tablet.
3. Fix the round-up in `Refill.stateOf`.

Files: `care/Counts.kt`, `care/Refill.kt`, `care/StockFlow.kt`.
Tests: `CountsTest` gets 20 new cases across kn/te/ta and the half-tablet maths.

## Phase 7: Pre-update reminders

Problem: voice reminders set before beta-83 (bare 7000-range alarms) cannot be listed or cancelled.

Work: Android cannot list alarms, so on first launch after the update record the install time. Show a one-time line in Reminders, "Older voice reminders will still ring once." After 48 hours, cancel codes 7000–7899 so no old alarm repeats.

Files: `wake/Wake.kt`, `ui/Reminders.kt`, strings.
Test: the cancel window logic.

## Phase 8: Telugu voice check

Work:
1. The Voice page gets a "Voice status" line: on preview, show whether v4 (Kavitha) answered or the v3 fallback was used. `SarvamClient` reports which voice was used.
2. Audit each fallback (`tts_fallback`) so it is visible in Privacy > Activity.
3. Owner action: add the GitHub secrets `SIMHA_EVAL_BASE`, `SIMHA_EVAL_KEY` and `SIMHA_EVAL_MODEL` for the nightly real-model eval.

Files: `voice/SarvamClient.kt`, `ui/Settings.kt`, strings.

## Phase 9: Screenshot verification

Problem: Paparazzi only records goldens, so UI changes are never caught.

Work:
1. CI: after `recordPaparazziDebug`, commit the goldens to `app/src/test/snapshots/images` (bot commit on dev only), so the next runs use `verifyPaparazziDebug`.
2. Add screenshots for the new screens from Phases 1–3 at font 1.0 and 1.3, in en and te, light and dark.

Files: `.github/workflows/android.yml`, `test/shots/ScreenshotTest.kt`.

## Phase 10: Review, commit, push, CI

1. One adversarial review workflow over the whole diff (compile, tests, behaviour), then verify each finding.
2. Fix the confirmed findings.
3. One commit, then push to `dev`. Watch CI and fix until it passes. This publishes the next `beta-N`.
4. Update the statement of work and the memory state.
5. No push to `main` until the owner approves after a phone test.

---

## Not in this round (need the owner's decisions or keys)

| Item | Blocked on |
|---|---|
| Part C: medical history from documents | Sarvam Vision access |
| Part D: doctors, timings, ABDM | Mappls key, Tavily key, ABDM sandbox |
| Part E: payments, paid calling | Gateway and price |
| Part F: lifestyle coach | Part C |
| Caregiver mode, OTP login, family relay, backups | Backend go-ahead |
| Release to `main` | Owner phone test of beta |

## Summary in ASD-STE100

1. Show medicines on the Reminders screen. You can change and pause them there.
2. Add a form to make an appointment by hand.
3. Add a Notes list. You can add, change and delete notes.
4. You can change the event and the minutes of an "after" reminder. Simha can remind you again if you do not reply.
5. Simha asks about meals when a meal reminder exists. Simha offers a better medicine time, once every 14 days.
6. Simha understands spoken numbers in Kannada, Telugu and Tamil. Simha counts half tablets correctly.
7. Old reminders from before beta-83 ring one time. Then they stop.
8. The Voice page shows which voice is in use.
9. Tests compare screen images. A change to a screen that you did not intend stops the build.
10. Do all phases in sequence without a stop. Then review, commit, push and check CI.

## Summary like you are 5

We finish the jobs we started. Medicines show up in the reminder list. You can add doctor visits and notes by tapping, not only by talking. "After lunch" reminders can be changed. Simha counts half tablets right and understands numbers in more languages. Old reminders stop bugging you. A robot takes pictures of every screen so nothing breaks by accident. Then it all gets built in one go.
