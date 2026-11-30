# Plan: Round 6, pill refill + all-in-one medical assistant

Status: DRAFT for owner review. Nothing starts until the owner says "start".

## Goal
Simha becomes a personal medical assistant for anyone (not only older people living alone). The large, accessible design stays.

---

## Part A: Pill count and refill reminder (build first, no new keys)

### A1. Set the pill count
- Voice: "I have 30 tablets of Metformin", "I bought 2 strips of 10" → stock = 30 / 20.
- Typed: a "Pills left" field on the medicine edit screen.
- Parser handles numbers in all 5 languages, plus "strip(s) of N".
- Read-back before saving: "Metformin: 30 tablets. Correct?"

### A2. Count down
- Every "Taken" (tap or voice) subtracts the dose amount from `stock`.
- "I took 2", "I lost 5" → adjust the count, with read-back.
- Stock never goes below 0. Unknown stock = feature off for that medicine (no guessing).

### A3. Days left and refill reminder
- Pills per day = sum of dose amounts in the medicine schedule.
- Days left = floor(stock ÷ pills per day).
- At 2 days left: one spoken reminder through Wake at the next normal reminder time (respects quiet hours):
  "Your Metformin will finish in 2 days. Shall I remind you tomorrow morning to buy more?" → yes/no offer (existing Offers pattern).
- At 0: "Metformin is finished." Once only, no nagging.
- Pure Kotlin calculator (`care/Refill.kt`), unit-tested.

### A4. Restock
- "I bought Metformin" → "How many tablets?" → stock resets.
- Health page: "Bought more" button on each medicine.

### A5. Health page chip
- Each medicine: "About 12 days left". Gold under 3 days. Hidden when stock unknown.

### A6. Family view (optional, off by default)
- If shared: "Metformin finished. Refill needed." in the family status.

### Part A: final decisions (owner, 2026-11-30)
| Topic | Decision |
|---|---|
| Forms | Tablets + capsules only at first. Syrups, inhalers, insulin later as "uses left". |
| Set count | Voice ("30 tablets", "2 strips of 10") + typed field; read-back before saving. Photo count comes with Part C (Sarvam vision). |
| Count down | Each "Taken" subtracts the dose; "I took 2" / "I lost 5" adjust with read-back; never below 0; unknown stock = off. |
| Reminder | Default 2 days before running out, adjustable 1–7 days per medicine. Spoken at the next normal medicine time, never at night. Several medicines due together → one combined line. |
| Restock | "I bought it" → "How many?" → reset; "Bought more" button on Health. |
| Health chip | "About 12 days left"; gold under 3 days. |
| Family (sharing on) | Early warning ("finishes in 2 days") + "finished". |
| Buying | During onboarding, Simha asks once whether to add a usual chemist's number (optional, skippable, editable in People). Refill reminder then offers "Call the chemist?" (free dial). Paid AI calling later (Part E). No pharmacy app links for now. |
| As-needed medicines (confirmed) | No days-left; show count only; remind at 3 left. |
| Drift check (confirmed) | Gentle weekly "Do you still have about 12?" only if count may be off. |
| Wording | Part B: drop elderly / living-alone assumptions; keep large accessible design. |

### Part A deliverables
| Item | Where |
|---|---|
| Refill maths | `care/Refill.kt` + `RefillTest.kt` |
| Voice stock/restock | Parser, Runner, CareEngine "stock" form |
| Decrement on Taken | `MainViewModel.logDose`, Talk "taken" path |
| Reminder scheduling | Wake / agenda daily check |
| UI | Health chip + "Bought more"; edit field |
| Strings | 5 languages |
| Release | CI green → `dev:main` |

Estimate: 1 round.

---

## Part B: Wording for everyone (with Part A)
- Simha introduces itself as **"your personal health assistant"** (any age).
- Onboarding and spoken lines: remove "living alone" / elderly assumptions.
- Persona stays: calm personal health assistant.
- Large text and targets stay (they help everyone).

---

## Part C: Medical history intake
- Voice: "I had a knee operation in 2019" → memory graph (condition/procedure/date).
- Document upload: photo or PDF of a prescription, discharge summary or lab report.
  - A vision AI reads the doctor's written text only (no reading raw X-rays or scans).
  - Simha reads back what it found; the person confirms each item before saving.
  - Extracts: diagnoses, medicines (name, dose, timing), doctor, advice, follow-up date.
- Photo pill count (blister strips) uses the same key.
- Consent screen first (once, plain words): photos go to Sarvam for reading, then are deleted; the person can say no and type instead.
- Images are deleted after reading; only confirmed facts are stored, locally.
- **Models (Sarvam, same key):** Sarvam Vision for documents (Indic + handwriting); Gemma 4 31B (`gemma4`, beta, needs key whitelisting) for pill-strip photos. ~1,024 tokens per image.
- **Needs from owner:** ask Sarvam to whitelist the key for Gemma 4.

## Part D: Doctors and finding care
- Doctor directory: name, speciality, hospital, phone, usual timings.
- "I need a neurologist" → "Dr. Ramarao as usual, or someone new?"
- Tiers:
  1. Free: nearby hospitals + phone number.
  2. Free: doctors and timings from the hospital website, when published.
  3. Paid: Simha calls the hospital (Part E).
- **Needs from owner:** Google Places API key. Location permission asked only when used.

### D0. "Which specialist?" suggestion (before finding care)
- Flow: Simha asks how they feel (existing check-in / symptom form) → suggests a general specialist type → checks the person's own doctors list → offers to look up appointments (tiers below).
- Fixed symptom-group → specialist table in code (e.g. headache/numbness → neurologist, rash → dermatologist, joint pain → orthopaedic, unclear → general physician). The AI only picks from this table; it never invents a specialist.
- Danger signs first: chest pain, stroke signs, breathing trouble, etc. go to the existing emergency screen via the danger-word check and `RulesEngine`, never to "find a specialist".
- Wording is general, never a diagnosis: "For this, people usually see a neurologist. Shall I look at your doctors?"
- Own doctors first: if one of that type exists, "Dr. Ramarao as usual, or someone new?"
- If the person already names the specialist, skip the suggestion and go straight to their list / appointment lookup.
- Unit-tested table, 5 languages.

### Part D: decisions (owner, 2026-11-30)
- Built for all of India; owner tests first in one city.
- Doctor/timing lookup = **Tavily** web search API (key in Settings) + AI extraction; always show source + date and offer to call to confirm.
- Nearby hospitals, clinics, pharmacies: **Mappls** (key in Settings), behind a `PlacesProvider` interface.
- **ABDM** HPR (doctors) / HFR (hospitals) verify that results are registered ("✓ Registered doctor"). Sandbox first; ABDM secret stays on a Supabase Edge Function, never in the app.
- Queries contain only doctor/specialty/area, never symptoms. 7-day cache on the phone. Practo/Justdial only via search snippets/links, never scraped.

## Part E: Subscriptions + paid calling
- Payment gateway and pricing: **later** (owner decides before Part E). Options: Razorpay, Cashfree, PhonePe PG, or Google Play Billing (required if sold through Play Store as an in-app digital subscription). Must support subscriptions + UPI Autopay.
- Pricing only on a user-opened screen (never spoken, never in care flows).
- AI calling agent: Exotel or Twilio + Sarvam voice; result read back; fully audited.
- **Needs from owner:** payment gateway account (KYC), telephony account, phone-OTP login backend.

## Part F: Lifestyle coach
- Advice only from what the doctor wrote (Part C) plus fixed checks in `care/Checks.kt`.
- No invented diet or exercise advice.

---

## Part G: UI psychology pass (with Part A, skill `ui-psychology`)
1. Goal gradient: show progress, e.g. "2 of 3 tablets taken today" on Home; StepBar in onboarding.
2. Peak-end: make success moments and endings feel good (TickMark + one warm line; calm conversation close).
3. Fix the worst moments first: failed speech recognition, long forms, permission dead ends.
4. Labor illusion: show work only where real work happens, like reading a document. Never add fake delay to doses, help or emergency.
5. Von Restorff: make the one key item stand out, like the next medicine due.
6. Choice overload: at most 3–4 options per screen.
7. Filter, group, remove: e.g. group "What Simha knows" by type and hide empty sections.
8. Squircle corners (Apple-style continuous corners, ~60% smoothing): replace plain RoundedCornerShape on cards, buttons, chips, sheets and the tab pill with one shared smooth-corner Shape token (Compose has no built-in; custom Path shape or AndroidX graphics-shapes). One shape token everywhere; no visual change in size or spacing. Source: David Zedan short yJ-dOg7qGDs.

9. Small text (tab labels, chips, captions) raised from 17sp to 20sp per the body-text rule; tab bar checked for wrapping at fontScale 1.3.

Squircle (item 8) confirmed for Round 6.
10. Add on-emergency / on-success text color tokens; replace Color.White in Components.kt.

### G2. "Gift, not receipt" moments (Tim Gabe, uoLpH_20qKw; filtered by senior-dark-patterns)
Adopted:
1. Results feel like a gift, not a receipt: refill done, doctor found, check-in done get a warm line + TickMark, not a plain "Saved".
2. Reveal in sequence when there is real content: doctor results appear one card at a time (nearest/own doctor first), ~150 ms apart.
3. Completion = visual + light haptic together (no sound unless voice is already on).
4. Scale the moment to the outcome: tiny for "Taken", warmer for "all tablets today" or "first week set up", none for routine taps.
5. Afterglow, calm only: optional "Share with family" after setup or a doctor visit summary; no badges, no shareable scores.
6. Let it breathe: after a success, pause ~1 s before any next prompt or offer.
7. Audit: list the gift moments Simha already has (check-in, dose, restock, family link) and polish those first.
8. Every ceremony passes the harm check: no ceremony on money, emergency, consent or bad news.
Rejected (dark patterns): fake anticipation/delays before results, animated payouts, escalating rewards, streaks/collections as identity.

Done when every screen scores ≥ 10/14 on the ui-psychology checklist.

---

## AI models: main + helper (decided 2026-11-30; ships with Round 6 A+B+G, photo use with Part C)
| Model | Role |
|---|---|
| Sarvam 105B | Main. The only model that talks to the person; does every job by default. |
| Gemma 4 31B (`gemma4`, key whitelisted) | Helper, called by code only in tough cases: (1) photos (pill strips, boxes, rash/wound), (2) long or messy web pages for timings, (3) fact questions needing a grounded second check. |
| Sarvam Vision | Prescriptions and reports (Part C). |
- Fallback: if Gemma fails or takes > ~8 s, Sarvam does the job alone. Photos have no Sarvam fallback → "I couldn't read the photo. Shall I count by voice instead?"
- Normal conversation, reminders, check-ins and emergencies never use Gemma.
- **Wikipedia grounding** (`wiki_grounding`): only for general "what is / why" questions, only when the provider is Sarvam; never for dosing, stopping medicines or diagnosis; doctor's instructions override it.

## Quality and release (decided 2026-11-30)
- Unit tests: Refill, count parsing (5 languages), reminder timing, Gemma fallback (fake client), grounding routing, safety unchanged.
- String completeness test (all keys in en/hi/te/kn/ta).
- **Paparazzi screenshot tests in CI**: key screens, light/dark, font 1.0/1.3, English/Telugu.
- `/code-review` high on the round; design scores premium-feel ≥ 14/16, ui-psychology ≥ 10/14, dark-patterns gate.
- **Beta channel**: Settings → About "Get test builds"; dev builds publish as beta releases; owner tests on phone (15-min script) before `dev:main`.
- Grounded answers say the source briefly: "In general, from Wikipedia: …".
- Completion haptics on by default; Settings → Me → Vibration to turn off.

## Safety rules (every part)
- Escalation stays in `RulesEngine`, never the AI.
- Every medical fact from voice or documents is read back and confirmed before saving.
- Simha never changes a dose or says to stop a medicine; it says "ask your doctor".
- No dark patterns: no streaks, guilt copy or upsells in care flows.
- Local-first; nothing personal synced unless the person shares it.

## Order
A + B + G + AI helper/grounding → C → D → E → F. Each part ships on its own with CI green.

## Open questions
1. Should the refill reminder also offer "open pharmacy app"? Which one (1mg, PharmEasy, Apollo)?
2. OK to send document photos to Sarvam (leaves the phone briefly, deleted after)?
3. Monthly price for the paid tier?

---

## Later integration: Scaling plan (not in Round 6; do only when metrics say so)
Simha is local-first, so servers carry only family status, logins, payments, AI and calls. Scale when a trigger is hit, not before.

| Trigger | Action |
|---|---|
| ~10k users or slow queries | Add indexes on hot queries; Supabase connection pooling; bigger instance |
| ~10–50k users | Replace 15-min FamilyWatch polling with FCM push (needs Firebase keys) |
| 8 am / 8 pm load spikes | Jitter scheduled jobs; queue heavy work (document reading, calls) |
| AI cost per active user rising | Cache repeat answers; cheaper model for simple turns; paid tiers cover vision + calling |
| ~1M users | Read replicas; split hot tables; second region for failover |

Always: measure first, stateless servers, backups + alerts + rate limits, offline mode keeps reminders and 112 working, personal health data stays on the phone (DPDP).

---

## Later integration: CI/CD hardening (not in Round 6)
| # | Item | Why | Cost |
|---|---|---|---|
| 1 | Branch protection on `main` (merge only with green CI) | Makes "release only when green" a hard rule | Free, GitHub settings |
| 2 | Crash reporting (Crashlytics or Sentry) | See failures on users' phones | Free tier; needs Firebase/Sentry keys |
| 3 | Staged rollout (Play Store 1% → 100%) / "beta" channel in in-app updater | Bad builds reach few people | Free |
| 4 | Staging Supabase project (separate keys) | Test migrations, payments, family flows safely | ~$0–25/mo |
| 5 | Dependabot + secret scanning | Vulnerable dependencies and leaked keys caught automatically | Free |
| 6 | Remote feature flags (Firebase Remote Config) | Turn features off without a new release | Free |
| 7 | UI tests on virtual devices in CI | Catch broken screens before release | CI minutes |

---

## Later integration: Monitoring and security (not in Round 6)
| # | Item | When | Cost |
|---|---|---|---|
| 1 | MFA on GitHub, Supabase, Google, payment accounts | Now (owner, 10 min) | Free |
| 2 | Crash reporting + uptime pings | With CI/CD item 2 | Free tier |
| 3 | Safety-signals dashboard: reminders fired vs due, help/family alerts delivered, AI failure rate, AI cost per user | Before public launch | Free (Supabase) |
| 4 | SLO: 99.9% of help/family alerts delivered within 1 min; alert on symptoms, not CPU | With FCM push | Free |
| 5 | Play Integrity API + R8 obfuscation | Before payments | Free |
| 6 | Retention: auto-delete document photos after reading; tested backup restores | With Part C | Free |
| 7 | Incident plan (first hour, CERT-In 6 h reporting) + DPDP privacy notice | Before public launch | Free |
| 8 | Penetration test | Before paid features | Paid |
| 9 | ISO 27001 / SOC 2 | Only for hospital/enterprise deals | Paid |
