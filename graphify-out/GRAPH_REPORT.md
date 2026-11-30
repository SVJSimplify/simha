# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~108,480 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2865 nodes · 8597 edges · 210 communities (69 shown, 141 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 451 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `672962f9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .check
- ContactInfo
- TalkViewModel
- Actions
- MedicalProfile
- PlansTest
- jo
- .decide
- with
- FamilyWatch.kt
- Wake.kt
- GuardianRepo
- Cmd
- Db.kt
- FallMachine
- jo
- MainActivity.kt
- .envelope
- Components.kt
- SarvamConfig
- Sig
- Models.kt
- Refill
- Theme.kt
- .execute
- WakeMathTest
- Situation
- .parse
- asserttrue
- ConversationPanel.kt
- Perm
- Voice.kt
- UpdateState.kt
- CareEngine
- FakeHost
- Reviewer.kt
- Monitor.kt
- MsgRecorder
- .aux
- parseTime
- .next
- Body
- nextOccurrence
- Work
- MainViewModel.kt
- CaregiverStats.kt
- .intake
- LlmConfig
- SafeArea.kt
- Open
- Components.kt
- WakeReq
- Agenda.kt
- LlmStore
- GNode
- FadeWords
- .addMemory
- Hub
- Form
- .run
- Host
- coroutinescope
- Form
- Kit.kt
- .pollFamily
- Kind
- .resolve
- .check
- CareTest
- LlmToolsTest.kt
- RecPhase
- Db.kt
- MainViewModel
- ScreenshotTest.kt
- AgendaStore
- NodeType
- UpdateInstallReceiver.kt
- JsonArray
- HelperTest.kt
- Settings.kt
- .run
- Welcome.kt
- Wake.kt
- PrimaryButton
- SarvamHealthTest.kt
- SimhaShape
- LlmToolsTest.kt
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- ActivityService.kt
- MedicalId.kt
- HealthMemory
- Composable
- Offer
- RefillTimingTest
- .shouldGround
- Notifier
- .toSig
- LocaleCtx
- LlmStore
- Onboarding.kt
- LocaleCtx.kt
- .pick
- Scam
- TalkViewModel.kt
- Remote
- Weather.kt
- .respond
- Voice.kt

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 81 edges
2. `jo()` - 73 edges
3. `Wake` - 51 edges
4. `Repo` - 51 edges
5. `FakeHost` - 51 edges
6. `AgendaTest` - 45 edges
7. `TalkViewModel` - 43 edges
8. `ToolHost` - 41 edges
9. `Body()` - 38 edges
10. `LlmToolsTest` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Voice` --calls--> `SarvamClient`  [INFERRED]
  app/src/main/java/com/simha/app/voice/Voice.kt → app/src/main/java/com/simha/app/voice/SarvamClient.kt
- `CareEngine` --calls--> `FormStack`  [INFERRED]
  app/src/main/java/com/simha/app/care/CareEngine.kt → app/src/main/java/com/simha/app/care/Forms.kt
- `Promise()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Welcome.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `AppNav()` --calls--> `HomeScreen()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Home.kt
- `HomeScreen()` --calls--> `agoText()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Home.kt → app/src/main/java/com/simha/app/ui/Components.kt

## Import Cycles
- None detected.

## Communities (210 total, 141 thin omitted)

### Community 0 - ".check"
Cohesion: 0.39
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 3 - "TalkViewModel"
Cohesion: 0.12
Nodes (5): ConversationPanel(), TalkScreen(), ChatLine, TalkViewModel, UiMsg

### Community 4 - "Actions"
Cohesion: 0.14
Nodes (4): Actions, Oem, openMaps(), PickPhone

### Community 5 - "MedicalProfile"
Cohesion: 0.11
Nodes (16): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, WakeReason, Checkin (+8 more)

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 8 - ".decide"
Cohesion: 0.09
Nodes (12): NightState, Routine, Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin (+4 more)

### Community 9 - "with"
Cohesion: 0.05
Nodes (36): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+28 more)

### Community 10 - "FamilyWatch.kt"
Cohesion: 0.14
Nodes (6): forLang(), FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.07
Nodes (29): Rule, Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright (+21 more)

### Community 15 - "Db.kt"
Cohesion: 0.18
Nodes (8): ContactEntity, DailySignalEntity, FactEntity, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDb, WeeklySignalEntity

### Community 16 - "FallMachine"
Cohesion: 0.07
Nodes (15): FallDetector, FallMachine, Phase, Free, Idle, Impact, Tone, Danger (+7 more)

### Community 20 - "Components.kt"
Cohesion: 0.07
Nodes (3): Layout, UndoBar, UndoMsg

### Community 21 - "SarvamConfig"
Cohesion: 0.20
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.20
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.36
Nodes (10): AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow, FamilyMessage, RecordingRow, UserRow (+2 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 29 - ".execute"
Cohesion: 0.04
Nodes (3): SimhaTools, ToolHost, HealthHost

### Community 31 - "Situation"
Cohesion: 0.08
Nodes (20): FirstAid, Guide, Situation, Allergy, Anaphylaxis, Bleeding, Breathless, Burn (+12 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 35 - "Perm"
Cohesion: 0.19
Nodes (11): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+3 more)

### Community 36 - "Voice.kt"
Cohesion: 0.07
Nodes (8): Patience, Recorder, SpeakItem, Voice, VoiceIssue, LangMissing, None, Unavailable

### Community 41 - "Reviewer.kt"
Cohesion: 0.22
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Monitor.kt"
Cohesion: 0.10
Nodes (7): FamilyStatus, InviteRow, LinkRow, CallResult, Called, Dialer, Failed

### Community 45 - "parseTime"
Cohesion: 0.24
Nodes (6): DoseLog, DoseSlots, DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 47 - "Body"
Cohesion: 0.13
Nodes (22): AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard(), BigButton() (+14 more)

### Community 48 - "nextOccurrence"
Cohesion: 0.16
Nodes (11): isDuplicateMemory(), nextOccurrence(), parseTime(), Slot, SlotKind, Checkin, Evening, Heat (+3 more)

### Community 50 - "MainViewModel.kt"
Cohesion: 0.06
Nodes (11): K, Prefs, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings, WakeWord (+3 more)

### Community 51 - "CaregiverStats.kt"
Cohesion: 0.24
Nodes (9): Diary, Weekly, TimeUtil, dayOf(), DayStats, dayStats(), WeekStats, weekStats() (+1 more)

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 55 - "LlmConfig"
Cohesion: 0.21
Nodes (5): HelperText, LlmClient, Caps, LlmConfig, ParsedReply

### Community 56 - "SafeArea.kt"
Cohesion: 0.11
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "Components.kt"
Cohesion: 0.09
Nodes (45): Stroke, BottomBar(), CardSurface(), ChipTone, Neutral, Ok, Warm, ConsentCard() (+37 more)

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 60 - "Agenda.kt"
Cohesion: 0.24
Nodes (3): AgendaDao, AgendaItem, Recur

### Community 62 - "LlmStore"
Cohesion: 0.20
Nodes (5): Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 64 - "GNode"
Cohesion: 0.13
Nodes (6): GEdge, GNode, GraphDao, GraphRank, GraphText, MemoryGraph

### Community 67 - ".addMemory"
Cohesion: 0.40
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.14
Nodes (8): Slots, TaskType, Intake, Medicine, Reminder, Symptom, ToolIndex, Entry

### Community 72 - ".run"
Cohesion: 0.07
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 82 - "Form"
Cohesion: 0.27
Nodes (5): Form, FormStack, Step, Ask, Done

### Community 83 - "Kit.kt"
Cohesion: 0.14
Nodes (20): agoText(), TabFrame(), agoLabel(), agoMs(), FamilyAuthScreen(), FamilyHomeScreen(), Look, Segmented() (+12 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, Emergency, Primary, Secondary, Success

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.09
Nodes (6): History, SentenceSplitter, EpState, Done, Timeout, Waiting

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 94 - "MainViewModel"
Cohesion: 0.14
Nodes (18): Snap, MainViewModel, AppNav(), tabSwitch(), SectionTitle(), SwitchRow(), OnboardingScreen(), StepName() (+10 more)

### Community 97 - "ScreenshotTest.kt"
Cohesion: 0.15
Nodes (5): SimhaRoot(), ProvideLayout(), rememberLayout(), ScreenshotTest, Variant

### Community 104 - "NodeType"
Cohesion: 0.18
Nodes (11): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+3 more)

### Community 106 - "JsonArray"
Cohesion: 0.32
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 109 - "HelperTest.kt"
Cohesion: 0.19
Nodes (8): Completer, Helper, PhotoResult, Failed, Ok, LlmException, FakeCompleter, HelperTest

### Community 115 - ".run"
Cohesion: 0.15
Nodes (6): Agent, ChatApi, Msg, FakeHostForHelper, ChatApi, ChatApi

### Community 120 - "Welcome.kt"
Cohesion: 0.11
Nodes (6): OrbState, Idle, Listening, Speaking, Thinking, Promise()

### Community 127 - "PrimaryButton"
Cohesion: 0.19
Nodes (10): PrimaryButton(), SecondaryButton(), RoleScreen(), doseStatusText(), MedicineForm(), MedicinesScreen(), TimeDialog(), TimeTag() (+2 more)

### Community 130 - "SarvamHealthTest.kt"
Cohesion: 0.23
Nodes (3): Endpointer, Wav, SarvamHealthTest

### Community 136 - "SimhaShape"
Cohesion: 0.15
Nodes (10): TextLink(), CountdownCard(), HeroCard(), UndoHost(), ChoiceCard(), fadeUp(), Progress(), StepWho() (+2 more)

### Community 137 - "LlmToolsTest.kt"
Cohesion: 0.23
Nodes (4): LlmParse, StreamAcc, CallAcc, ToolCall

### Community 138 - ".run"
Cohesion: 0.28
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 142 - "TextTools.kt"
Cohesion: 0.15
Nodes (4): Compat, Speakable, TextTools, RobustTest

### Community 145 - "MedicalId.kt"
Cohesion: 0.24
Nodes (6): LabeledField(), roleLabel(), line(), MedicalIdNotif, MedicalIdScreen(), medLine()

### Community 148 - "Composable"
Cohesion: 0.22
Nodes (7): TodayItem, TodayState, Hairline(), ListRow(), QuickTile(), SmallPill(), todayText()

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 165 - "Onboarding.kt"
Cohesion: 0.07
Nodes (3): openMaps(), PermText, permText()

### Community 170 - "Scam"
Cohesion: 0.50
Nodes (3): Scam, Sig, ScamReport

### Community 171 - "TalkViewModel.kt"
Cohesion: 0.11
Nodes (10): AllergyCatch, RecentTalk, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening (+2 more)

### Community 202 - "Voice.kt"
Cohesion: 0.16
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Checkin`, `Medicine`, `Morning`, `Evening`, `Fall` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 538 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **141 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `TalkViewModel`, `Actions`, `jo`, `.decide`, `.run`, `Wake.kt`, `Medicine`, `GuardianRepo`, `FallMachine`, `Models.kt`, `.execute`, `ConversationPanel.kt`, `Onboarding.kt`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `TalkViewModel.kt`, `.aux`, `Body`, `Work`, `MainViewModel.kt`, `SafeArea.kt`, `LlmStore`, `.addMemory`, `Host`, `Db.kt`, `MainViewModel`, `Wake.kt`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checkin`, `Medicine`, `Morning` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `TalkViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.11960132890365449 - nodes in this community are weakly interconnected._
- **Why does `ContactInfo` connect `ContactInfo` to `.run`, `LlmToolsTest.kt`, `Monitor.kt`, `TalkViewModel.kt`, `Host`, `FakeHost`, `LlmToolsTest.kt`, `.execute`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **Should `Actions` be split into smaller, more focused modules?**
  _Cohesion score 0.13911290322580644 - nodes in this community are weakly interconnected._
- **Why does `ServiceLocator` connect `.run` to `Voice.kt`, `CareEngine`, `.run`, `Reviewer.kt`, `Monitor.kt`, `jo`, `Remote`, `Medicine`, `GuardianRepo`, `Db.kt`, `Work`, `MainViewModel.kt`, `jo`, `LlmConfig`, `Wake.kt`, `Db.kt`, `Refill`, `LlmStore`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._