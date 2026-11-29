---
name: senior-dark-patterns
description: Use when designing or reviewing any Simha feature, copy, notification, reward, monetization, retention or engagement idea, to block manipulative patterns that are unsafe for elderly users. Lists rejected techniques (from the App Breakdown "addictive app" video NHIq3HnokOI and Wyatt Feaster "apps feel expensive" video SAxKK5fbjbc) and the safe alternative for each. Pairs with premium-feel and ui-video-lessons.
---

# Senior dark patterns: never ship these

Simha's users may be elderly, alone, unwell or confused. Engagement is not the goal; well-being is. If a feature works by exploiting attention, fear, guilt or confusion, it is rejected.

## Rejected → safe alternative

| # | Rejected pattern | Why harmful for seniors | Do instead |
|---|---|---|---|
| 1 | Variable / random rewards (slot-machine reinforcement) | Builds compulsion; confusing | Predictable, same acknowledgement every time |
| 2 | Streaks, streak loss, "don't break your chain" | Guilt, anxiety, shame after illness or hospital stays | No streaks. Missed day = no message, or a kind "welcome back" |
| 3 | Surprise "treasure hunt" rewards, gamified receipts, badges, points, confetti | Noise, cognitive load, childish | Optional calm monthly memory card, no scores |
| 4 | Hidden or hard exits, no close/stop | Traps the person; erodes trust | Every screen has a clear back/stop; voice "stop" always works |
| 5 | Lock-in, hostage data, "you'll lose everything" | Fear-based retention | Data viewable, deletable, exportable; say so plainly |
| 6 | Upsells in empty states, Home, check-ins, emergencies or spoken replies | Exploits trust and vulnerability | Pricing only on a dedicated, user-opened screen; never spoken by Simha |
| 7 | Guilt / fear notification copy ("We miss you", "Your family is worried") | Emotional manipulation | Neutral, specific, useful: "Your 8 pm tablet is due" |
| 8 | Artificial urgency, countdown pressure to buy or agree | Panic decisions | Countdowns only for safety actions, always with a big Cancel |
| 9 | Pre-ticked consent, confirm-shaming ("No, I don't care about my health") | Tricks consent | Neutral yes/no, nothing pre-selected for consent, data or money |
| 10 | Infinite feeds, autoplay, attention maximizing | Wastes energy; isolates | Finite screens; conversations end naturally |
| 11 | Notification spam / re-engagement pings | Disturbs rest; alarm fatigue | Only care-relevant reminders; quiet hours respected |
| 12 | Business-serving defaults (sharing on, silent auto-renew) | Exploits inertia | Defaults favor privacy and safety; renewals announced clearly in advance |
| 13 | Anthropomorphic dependence ("I'll be sad if you leave") | Emotional exploitation of loneliness | Simha encourages real family and social contact |
| 14 | Collecting extra personal data "for engagement" | Privacy risk | Collect only what care needs; local-first |

## Review gate
Before shipping any feature, answer:
1. Would this still be fine if the user were my own grandparent, tired and alone at night?
2. Does it work without guilt, fear, randomness or hidden exits?
3. Can they stop, undo, delete and leave easily?
Any "no" → redesign with the alternative above.
