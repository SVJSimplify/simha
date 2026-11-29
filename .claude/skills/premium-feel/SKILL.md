---
name: premium-feel
description: Use when designing, polishing or reviewing any Simha screen, flow, empty/error state or animation, to make it feel premium ("expensive") instead of vibe-coded. Distilled from Wyatt Feaster, "The Reason Why Some Apps Feel Expensive, But Most Don't" (SAxKK5fbjbc), adapted for seniors. Pairs with ui-video-lessons.
---

# Premium feel (Simha)

Premium = many small, consistent, anticipatory details. Not decoration.
Source notes: D:\Claude\Simha\ref\video-SAxKK5fbjbc\principles.md

## Rules
1. **Anticipate the next step.** Pre-fill from routine, pre-select the likely answer, offer one next action. The person confirms; they don't instruct. (Offers, prefilled times, auto-add picked contact.)
2. **Pace transitions on purpose.** Waits carry mood: orb breathes while thinking, ~200 ms pause before Simha speaks, page moves 380–450 ms with EmphasizedEasing. Never a blank or frozen moment.
3. **Delight at completion, small.** Soft TickMark + one warm line on done (check-in, dose taken, account created). No confetti, points or streaks.
4. **Know when NOT to animate.** No playful motion on emergency, dial, consent, permission or money screens; only plain fades. Respect `animMs() == 0`.
5. **Extreme consistency.** One icon family (Material Rounded), Dusk/Hue tokens only, 4 dp grid, PillButton/HeroCard/Group/OptionRow only, type scale 34/30/24/20/17. Any near-miss variant is a bug.
6. **No dead ends.** Every empty state = one sentence + one large action ("Add your first medicine"). Every finish state names what happens next.
7. **Prescriptive errors.** Say what to do, in their language: "I did not catch that. Say it once more, or tap the big button." Never only "Error" or a code.
8. **Sum of small fixes.** Before release check: text ≥ 20 sp, targets ≥ 56 dp (64 at fontScale > 1.3), no clipped text at fontScale 1.3, every state animated, every string in 5 languages.

## Rejected for seniors
- Gamified "treasure hunts", surprise rewards, streak receipts. Allowed only: a calm monthly memory card, no streaks.
- Upselling from empty states, Home or spoken replies. Never sell inside care flows.

## Review checklist (score each 0–2; ship at ≥ 14/16)
anticipation · pacing · completion moment · calm critical screens · consistency · empty states · error copy · small details
