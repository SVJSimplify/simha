# Round 9 plan: talk quality (wording, repeat questions, memory)

Evidence: phone screenshot at 22:04. The person said "uh, can you also remind me to take apples five p.m.?" and Simha replied "I will remind you to can you also take apples at 5:00 PM on Thursday 3 December."

## Problem 1: the reminder text is the raw sentence, and every reminder is one-time
Causes:
- The text slot `what` keeps the person's words with only "remind me to" removed. Fillers stay ("uh", "can you also", "please", "?"). `Slots.value` (care/CareEngine.kt) accepts any reply of 12 words or fewer; the quick-reply path (`intent/`) strips only the trigger phrase.
- `cf_done_rem` places that raw text inside "I will remind you to %1$s", so the grammar breaks.
- The repeat rule defaults to `ONCE`. 5 PM had already passed, so the reminder went to tomorrow only, but "take almonds" is usually every day.
- When the reminder goes off, Simha speaks the stored `what` exactly as it was saved.

Fix:
1. `Phrase.clean(text, lang)` removes fillers and polite words (uh, um, can you, could you, also, please, remind me to, I want to, plus the same in hi/te/kn/ta), question marks, and time and date words, leaving "take apples" or "almonds". Apply it wherever `what` is saved: note_task, the quick-reply path, remind_after, change_reminder and add_appointment.
2. The note_task schema tells the AI: `what` = 2 to 5 words, no time, no "remind me". The code still cleans it.
3. New wording: "Okay. Take apples, 5 PM, every day." A one-time reminder: "Okay. Take apples, tomorrow 5 PM. Say 'every day' to repeat it." The reminder itself says only "Take apples".
4. If no repeat was said and the item is a habit (take, eat, drink, walk, medicine-like, or already daily), ask once: "Every day, or only tomorrow?"
5. Tests: cleaning in 5 languages, the wording, and the default repeat.

## Problem 2: Simha asks for a time it was already told
Causes:
- The open form takes slots only from the current reply. A time said in an earlier sentence is lost when the AI calls note_task without `time`.
- `Clock.resolveAll` misses spoken forms ("five p.m.", "evening 7", "after dinner"), so the slot stays empty.
- `reAsk` can ask the same question again.

Fix:
1. Before asking for a slot, search the last 6 user messages and the AI's tool arguments for it. Ask only if none is found.
2. `Clock` learns number words in 5 languages, "a.m./p.m." with dots, "morning/evening/night N", and meal words (mapped to the learned routine times).
3. Never ask the same slot twice. If still unclear, read back a best guess: "5 PM, right?"
4. Tests: time said first in a two-sentence conversation, spoken number words, no double ask.

## Problem 3: short-term memory loss mid-conversation
Causes:
- `TalkViewModel.reset()` runs whenever the talk screen closes (screen off, back). It clears history, forms and care state. The resume buffer keeps `takeLast(16)` raw messages; tool messages count, so that can be only 3 to 4 turns, and it can start with an orphan tool message.
- `care.reset()` drops half-filled forms, so the pending question is forgotten.
- Facts from earlier in the talk live only in the messages, which get trimmed.

Fix:
1. Keep the talk 30 minutes across screen closes: full history trimmed by user turns at a clean user-message boundary, plus open forms. `care.reset()` runs only for a new conversation or after the timeout.
2. Add a "Said in this talk" list (up to 10 facts: items, times, names, actions) to the situation brief each turn. The code fills it from tool calls.
3. History never starts with a tool or assistant-call message.
4. Tests: close and reopen the screen mid-form and the question resumes; the trim boundary; the fact list survives the trim.

## Order (one go, no stops)
1. Phrase cleaning and wording. 2. Repeat question. 3. Slot search and Clock. 4. Memory keep and fact list. 5. Strings in 5 languages, tests, review, one commit, push `dev`, CI until green.

## ASD-STE100 summary
- Simha keeps the full sentence as the reminder text. We will remove the extra words. Simha will keep only the item, for example "Take apples".
- Simha makes one-time reminders when you do not say "every day". For daily things, Simha will ask one question: "Every day, or only tomorrow?"
- Simha asks for a time that you already said. Simha will look at your last sentences before it asks. Simha will understand more ways to say a time.
- Simha forgets the talk when the screen closes. Simha will keep the talk for 30 minutes. Simha will keep a short list of the facts from the talk.

## ELI5
Simha was like a parrot: it repeated your whole sentence back, "uh can you also" and all. Now it writes only the important part on its sticky note: "Take apples". It asks once if the note is for every day. It looks back at what you just said before asking again. And when you put the phone down for a moment, it doesn't throw the sticky notes away.
