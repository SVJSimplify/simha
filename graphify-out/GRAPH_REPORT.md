# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~107,537 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2856 nodes · 8571 edges · 212 communities (70 shown, 142 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 450 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `99eb173f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Host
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
- Test
- FallMachine
- jo
- MainActivity.kt
- Welcome.kt
- MainViewModel.kt
- SarvamConfig
- Sig
- Models.kt
- Refill
- Theme.kt
- .execute
- Weather.kt
- Situation
- .parse
- Squircle.kt
- Onboarding.kt
- Perm
- Voice.kt
- UpdateState.kt
- CareEngine
- FakeHost
- Reviewer.kt
- Runner.kt
- MsgRecorder
- .aux
- Scam
- .next
- .learn
- TalkMode
- MainViewModel
- TalkViewModel.kt
- ActivityService.kt
- .intake
- HealthHost
- LlmConfig
- .check
- Open
- PillButton
- WakeReq
- .envelope
- FallDetector.kt
- LlmStore
- GNode
- Agenda.kt
- .addMemory
- Motion.kt
- Hub
- Form
- DoseLog
- .run
- Home.kt
- ConversationPanel.kt
- coroutinescope
- Emergency.kt
- HomeScreen
- .pollFamily
- .chat
- .resolve
- zoneid
- PermissionsHub.kt
- LlmToolsTest.kt
- RecPhase
- Db.kt
- Caption
- Modifier
- StringsCompleteTest.kt
- AgendaStore
- Weather.kt
- NodeType
- Body
- CareTest
- TaskType
- RobustTest
- Components.kt
- Work
- StepName
- .onCreate
- SarvamHealthTest.kt
- SimhaApp.kt
- MedicinesScreen
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- LocationListener
- .appSettings
- HealthMemory
- Offer
- RefillTimingTest
- ContactMatch
- Notifier
- SlotKind
- LocaleCtx
- AppNav
- .pick
- .retrieve
- CareEngine.kt
- .check
- ScheduleTest
- UpdateInstallReceiver.kt
- Family.kt
- .readPhoto
- LlmToolsTest.kt
- Voice.kt

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 81 edges
2. `jo()` - 73 edges
3. `Wake` - 51 edges
4. `Repo` - 51 edges
5. `FakeHost` - 51 edges
6. `AgendaTest` - 45 edges
7. `TalkViewModel` - 43 edges
8. `ToolHost` - 39 edges
9. `Body()` - 38 edges
10. `LlmToolsTest` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Voice` --calls--> `SarvamClient`  [INFERRED]
  app/src/main/java/com/simha/app/voice/Voice.kt → app/src/main/java/com/simha/app/voice/SarvamClient.kt
- `CareEngine` --calls--> `FormStack`  [INFERRED]
  app/src/main/java/com/simha/app/care/CareEngine.kt → app/src/main/java/com/simha/app/care/Forms.kt
- `Promise()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Welcome.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `ChoiceCard()` --calls--> `Caption()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Onboarding.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `ChoiceCard()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Onboarding.kt → app/src/main/java/com/simha/app/ui/Kit.kt

## Import Cycles
- None detected.

## Communities (212 total, 142 thin omitted)

### Community 3 - "TalkViewModel"
Cohesion: 0.08
Nodes (10): FillerGate, ConversationPanel(), FadeWords(), RoundIcon(), TalkScreen(), AllergyCatch, ChatLine, RecentTalk (+2 more)

### Community 5 - "MedicalProfile"
Cohesion: 0.12
Nodes (16): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, WakeReason, Checkin (+8 more)

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.05
Nodes (36): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+28 more)

### Community 10 - "FamilyWatch.kt"
Cohesion: 0.14
Nodes (5): FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.07
Nodes (28): Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright, Call (+20 more)

### Community 15 - "Test"
Cohesion: 0.25
Nodes (6): Completer, Helper, LlmException, FakeCompleter, FakeHostForHelper, HelperTest

### Community 16 - "FallMachine"
Cohesion: 0.22
Nodes (7): FallMachine, Phase, Free, Idle, Impact, SafeMath, FallMachineTest

### Community 18 - "MainActivity.kt"
Cohesion: 0.08
Nodes (3): MainActivity, ScreenshotTest, Variant

### Community 19 - "Welcome.kt"
Cohesion: 0.12
Nodes (6): OrbState, Idle, Listening, Speaking, Thinking, Promise()

### Community 20 - "MainViewModel.kt"
Cohesion: 0.07
Nodes (9): Prefs, setVibrate(), vibrateFlow(), UiKeys, WakeWord, WakeWordEngine, RecognitionListener, WakeWordMatcher (+1 more)

### Community 21 - "SarvamConfig"
Cohesion: 0.22
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.14
Nodes (13): Diary, EventRow, TimeUtil, Rollup, Sig, Signal, dayOf(), DayStats (+5 more)

### Community 23 - "Models.kt"
Cohesion: 0.23
Nodes (11): AuditRow, CallRow, CaregiverRow, DailySignalRow, FamilyMessage, Memory, RecordingRow, UserRow (+3 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 30 - "Weather.kt"
Cohesion: 0.25
Nodes (3): Slot, WakeMath, WakeMathTest

### Community 31 - "Situation"
Cohesion: 0.08
Nodes (19): FirstAid, Guide, Situation, Allergy, Anaphylaxis, Bleeding, Breathless, Burn (+11 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 33 - "Squircle.kt"
Cohesion: 0.13
Nodes (10): Tone, Danger, Gold, Outline, Primary, Tonal, rad(), SimhaShape() (+2 more)

### Community 34 - "Onboarding.kt"
Cohesion: 0.06
Nodes (5): UndoBar, UndoMsg, openMaps(), PermText, permText()

### Community 35 - "Perm"
Cohesion: 0.19
Nodes (11): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+3 more)

### Community 36 - "Voice.kt"
Cohesion: 0.10
Nodes (4): Patience, Recorder, SpeakItem, Voice

### Community 41 - "Reviewer.kt"
Cohesion: 0.23
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Runner.kt"
Cohesion: 0.13
Nodes (7): FamilyStatus, InviteRow, LinkRow, CallResult, Called, Dialer, Failed

### Community 45 - "Scam"
Cohesion: 0.50
Nodes (3): Scam, Sig, ScamReport

### Community 47 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 48 - "TalkMode"
Cohesion: 0.40
Nodes (5): TalkMode, Idle, Listening, Speaking, Thinking

### Community 49 - "MainViewModel"
Cohesion: 0.15
Nodes (4): MainViewModel, CheckinsPage(), hoursText(), minutesText()

### Community 50 - "TalkViewModel.kt"
Cohesion: 0.06
Nodes (9): forLang(), K, SimhaApp, toUi(), UiSettings, TalkEvent, Done, OpenEmergency (+1 more)

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 55 - "LlmConfig"
Cohesion: 0.27
Nodes (4): Grounding, LlmClient, Caps, LlmConfig

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "PillButton"
Cohesion: 0.16
Nodes (15): CardSurface(), ChipTone, Neutral, Ok, Warm, ConsentCard(), DoctorCard(), InfoChip() (+7 more)

### Community 59 - "WakeReq"
Cohesion: 0.19
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 62 - "LlmStore"
Cohesion: 0.18
Nodes (5): LlmStore, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 64 - "GNode"
Cohesion: 0.15
Nodes (5): GEdge, GNode, GraphDao, GraphRank, MemoryGraph

### Community 65 - "Agenda.kt"
Cohesion: 0.15
Nodes (5): AgendaDao, AgendaItem, Recur, Rule, Slots

### Community 67 - ".addMemory"
Cohesion: 0.36
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.27
Nodes (5): Form, FormStack, Step, Ask, Done

### Community 71 - "DoseLog"
Cohesion: 0.16
Nodes (6): DoseLog, DoseSlots, DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - ".run"
Cohesion: 0.06
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 76 - "ConversationPanel.kt"
Cohesion: 0.09
Nodes (3): OBK, openMaps(), PickPhone

### Community 83 - "HomeScreen"
Cohesion: 0.12
Nodes (24): TodayItem, TodayState, agoText(), AnimatedEntrance(), TabFrame(), agoLabel(), agoMs(), FamilyHomeScreen() (+16 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - ".chat"
Cohesion: 0.25
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 88 - "zoneid"
Cohesion: 0.20
Nodes (3): isDuplicateMemory(), nextOccurrence(), parseTime()

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.16
Nodes (5): Agent, ChatApi, History, Msg, SentenceSplitter

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 93 - "Db.kt"
Cohesion: 0.09
Nodes (10): ContactEntity, DailySignalEntity, FactEntity, GuardianDao, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao (+2 more)

### Community 94 - "Caption"
Cohesion: 0.09
Nodes (28): Snap, AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard() (+20 more)

### Community 96 - "Modifier"
Cohesion: 0.14
Nodes (31): Stroke, animMs(), ButtonCore(), Chip(), ChipGroup(), EmergencyButton(), Grid(), OptionRow() (+23 more)

### Community 104 - "NodeType"
Cohesion: 0.18
Nodes (11): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+3 more)

### Community 105 - "Body"
Cohesion: 0.22
Nodes (17): Body(), NavRow(), PrimaryButton(), SecondaryButton(), SectionTitle(), SwitchRow(), RoleScreen(), PermissionsHub() (+9 more)

### Community 109 - "TaskType"
Cohesion: 0.19
Nodes (7): TaskType, Intake, Medicine, Reminder, Symptom, ToolIndex, Entry

### Community 120 - "Components.kt"
Cohesion: 0.08
Nodes (6): Kind, Emergency, Primary, Secondary, Success, Layout

### Community 127 - "StepName"
Cohesion: 0.33
Nodes (7): ChoiceCard(), fadeUp(), OnboardingScreen(), Progress(), StepName(), StepWho(), Up()

### Community 130 - "SarvamHealthTest.kt"
Cohesion: 0.13
Nodes (7): Endpointer, EpState, Done, Timeout, Waiting, Wav, SarvamHealthTest

### Community 137 - "MedicinesScreen"
Cohesion: 0.39
Nodes (5): doseStatusText(), MedicineForm(), MedicinesScreen(), TimeDialog(), TimeTag()

### Community 138 - ".run"
Cohesion: 0.29
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 157 - "SlotKind"
Cohesion: 0.33
Nodes (6): SlotKind, Checkin, Evening, Heat, Medicine, Morning

### Community 165 - "AppNav"
Cohesion: 0.23
Nodes (7): AppNav(), BottomBar(), SimhaRoot(), tabSwitch(), ProvideLayout(), rememberLayout(), UndoHost()

### Community 172 - ".check"
Cohesion: 0.26
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 193 - ".readPhoto"
Cohesion: 0.26
Nodes (4): HelperText, PhotoResult, Failed, Ok

### Community 194 - "LlmToolsTest.kt"
Cohesion: 0.15
Nodes (8): LlmParse, ParsedReply, StreamAcc, CallAcc, ToolCall, ChatApi, ChatApi, ChatApi

### Community 202 - "Voice.kt"
Cohesion: 0.09
Nodes (10): RecognitionListener, VoiceFail, VoiceIssue, LangMissing, None, Unavailable, VoiceKind, Failed (+2 more)

## Knowledge Gaps
- **171 isolated node(s):** `Waiting`, `Done`, `Timeout`, `None`, `LangMissing` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 534 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **142 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `Host`, `ContactInfo`, `TalkViewModel`, `Actions`, `jo`, `.run`, `FamilyWatch.kt`, `Wake.kt`, `Medicine`, `GuardianRepo`, `Models.kt`, `.execute`, `Onboarding.kt`, `CareEngine`, `Reviewer.kt`, `CareEngine.kt`, `.aux`, `MainViewModel`, `TalkViewModel.kt`, `HealthHost`, `.check`, `FallDetector.kt`, `LlmStore`, `.addMemory`, `ConversationPanel.kt`, `Emergency.kt`, `Db.kt`, `Caption`, `StepName`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Waiting`, `Done`, `Timeout` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `Host` be split into smaller, more focused modules?**
  _Cohesion score 0.08307692307692308 - nodes in this community are weakly interconnected._
- **Why does `Repo` connect `jo` to `Onboarding.kt`, `Voice.kt`, `jo`, `SimhaApp.kt`, `Home.kt`, `Runner.kt`, `.run`, `ConversationPanel.kt`, `GuardianRepo`, `Voice.kt`, `Emergency.kt`, `TalkViewModel.kt`, `MainViewModel.kt`, `Db.kt`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `TalkViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.07853107344632769 - nodes in this community are weakly interconnected._
- **Why does `Medicine` connect `Medicine` to `.addMedicine`, `CareEngine`, `DoseLog`, `Home.kt`, `.run`, `CareEngine.kt`, `ConversationPanel.kt`, `GuardianRepo`, `MedicinesScreen`, `jo`, `TalkViewModel.kt`, `Models.kt`, `zoneid`, `Refill`, `Situation`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._