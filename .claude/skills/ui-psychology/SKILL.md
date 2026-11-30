---
name: ui-psychology
description: Use when designing or reviewing any Simha flow, onboarding, success screen, list or choice screen, or when a screen "feels off". Applies goal gradient, peak-end, labor illusion, Von Restorff and choice-overload effects, adapted for a care app. Distilled from Wyatt Feaster "The psychology trick that makes any app feel 10x better" (MVOpq3WRnbo). Pairs with premium-feel, ui-video-lessons and senior-dark-patterns.
---

# UI psychology (Simha)

Source notes: D:\Claude\Simha\ref\video-MVOpq3WRnbo\principles.md

## Effects → how Simha uses them
| # | Effect | Rule | Simha example |
|---|---|---|---|
| 1 | Goal gradient | Show progress, not just the next task | Onboarding StepBar "Step 3 of 5"; "2 of 3 tablets taken today" on Home |
| 2 | Peak-end | Craft the success moment and the ending | TickMark + one warm line after check-in, dose taken, setup done; conversations end with a clear close |
| 3 | Fix broken peaks first | The worst moment is remembered most | Fix failed STT, long forms, permission dead ends before polishing average screens |
| 4 | Labor illusion | Show work only where real work or trust matters | Document reading, family invite, AI thinking: orb + ThinkingText. Never add fake delay to doses, help or emergency |
| 5 | Von Restorff | Make the one key item distinct | Next due medicine highlighted; Help button coral; one Primary per screen |
| 6 | Choice overload | Fewer visible choices | Max 3–4 options per screen; yes/no offers; pre-selected likely answer |
| 7 | Filter, group, remove | Narrow big sets; delete what isn't needed | "What Simha knows" grouped by type; hide empty sections |

## "Feels off" diagnosis
Walk the screen: missing progress? weak ending? a broken or long step? key action not distinct? too many options? Fix in that order.

## Guardrails
- Progress is never a streak or score (see senior-dark-patterns).
- No artificial delay in care, safety or emergency flows; reduced motion respected (`animMs() == 0`).
- Endings are calm: no confetti, points or upsells.

## Review checklist (0–2 each; ship ≥ 10/14)
progress shown · success moment · ending · broken peaks fixed · honest waits · key item distinct · ≤ 4 choices
