# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~107,527 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2856 nodes · 8569 edges · 211 communities (71 shown, 140 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 448 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a98b25b9`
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
- FadeWords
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
- TalkViewModel.kt
- MainViewModel
- Wake.kt
- ActivityService.kt
- .intake
- HealthHost
- LlmToolsTest.kt
- SafeArea.kt
- Open
- Cards.kt
- WakeReq
- .envelope
- FallDetector.kt
- LlmStore
- GNode
- Agenda.kt
- .addMemory
- Components.kt
- Hub
- Form
- DoseLog
- .run
- Oem
- coroutinescope
- Emergency.kt
- Composable
- ScreenshotTest
- .pollFamily
- .chat
- .resolve
- PermissionsHub.kt
- LlmToolsTest.kt
- RecPhase
- Db.kt
- Body
- .aux
- StringsCompleteTest.kt
- AgendaStore
- Weather.kt
- NodeType
- LlmParse.kt
- CareTest
- TaskType
- RobustTest
- Kind
- MainViewModel.kt
- FillerGate
- .onCreate
- .listenSarvam
- .show
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- RecognitionListener
- FamilyLink.kt
- Offer
- RefillTimingTest
- ContactMatch
- Notifier
- LocaleCtx
- AppNav
- .pick
- WakeReason
- .check
- localdate
- UpdateInstallReceiver.kt
- ChipTone
- iconOf
- Answer
- LlmConfig
- JsonArray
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
10. `Caption()` - 37 edges

## Surprising Connections (you probably didn't know these)
- `AppNav()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `HomeScreen()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Home.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `UndoHost()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Kit.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `fadeUp()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Onboarding.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `OnboardingScreen()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Onboarding.kt → app/src/main/java/com/simha/app/ui/Components.kt

## Import Cycles
- None detected.

## Communities (211 total, 140 thin omitted)

### Community 3 - "TalkViewModel"
Cohesion: 0.11
Nodes (7): ConversationPanel(), RoundIcon(), TalkScreen(), ChatLine, RecentTalk, TalkViewModel, UiMsg

### Community 5 - "MedicalProfile"
Cohesion: 0.17
Nodes (7): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, OpeningFillerTest

### Community 6 - "PlansTest"
Cohesion: 0.09
Nodes (20): Ago, Days, Hours, Minutes, Never, Now, EmergencyPlan, Step (+12 more)

### Community 7 - "jo"
Cohesion: 0.12
Nodes (3): FamilyLink, Remote, safe()

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.05
Nodes (36): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+28 more)

### Community 10 - "FamilyWatch.kt"
Cohesion: 0.13
Nodes (6): forLang(), FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.07
Nodes (28): Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright, Call (+20 more)

### Community 15 - "Test"
Cohesion: 0.19
Nodes (8): Completer, Helper, PhotoResult, Failed, Ok, FakeCompleter, FakeHostForHelper, HelperTest

### Community 16 - "FallMachine"
Cohesion: 0.29
Nodes (6): FallMachine, Phase, Free, Idle, Impact, FallMachineTest

### Community 20 - "MainViewModel.kt"
Cohesion: 0.06
Nodes (11): K, Prefs, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings, WakeWord (+3 more)

### Community 21 - "SarvamConfig"
Cohesion: 0.20
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.20
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.16
Nodes (19): AuditRow, CallRow, CaregiverRow, DailySignalRow, Diary, EventRow, FamilyMessage, RecordingRow (+11 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.10
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 31 - "Situation"
Cohesion: 0.07
Nodes (21): DiaryMerge, FirstAid, Guide, Situation, Allergy, Anaphylaxis, Bleeding, Breathless (+13 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 33 - "Squircle.kt"
Cohesion: 0.12
Nodes (8): Tone, Danger, Gold, Outline, Primary, Tonal, rad(), squirclePath()

### Community 34 - "Onboarding.kt"
Cohesion: 0.05
Nodes (6): OBK, tabSwitch(), openMaps(), hoursText(), minutesText(), permRes()

### Community 35 - "Perm"
Cohesion: 0.18
Nodes (12): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+4 more)

### Community 36 - "Voice.kt"
Cohesion: 0.15
Nodes (3): Recorder, SpeakItem, Voice

### Community 40 - "FakeHost"
Cohesion: 0.16
Nodes (3): ToolCall, FakeHost, LlmToolsTest

### Community 41 - "Reviewer.kt"
Cohesion: 0.16
Nodes (8): GraphText, Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Runner.kt"
Cohesion: 0.14
Nodes (4): CallResult, Called, Dialer, Failed

### Community 45 - "Scam"
Cohesion: 0.50
Nodes (3): Scam, Sig, ScamReport

### Community 47 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 48 - "TalkViewModel.kt"
Cohesion: 0.12
Nodes (9): AllergyCatch, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening, Speaking (+1 more)

### Community 49 - "MainViewModel"
Cohesion: 0.09
Nodes (13): MainViewModel, doseStatusText(), showTime(), TimeDialog(), TimeTag(), ChoiceCard(), fadeUp(), OnboardingScreen() (+5 more)

### Community 50 - "Wake.kt"
Cohesion: 0.10
Nodes (5): Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 54 - "HealthHost"
Cohesion: 0.13
Nodes (3): HealthMemory, HealthHost, SarvamHealthTest

### Community 55 - "LlmToolsTest.kt"
Cohesion: 0.25
Nodes (6): LlmClient, Caps, LlmException, ParsedReply, StreamAcc, CallAcc

### Community 56 - "SafeArea.kt"
Cohesion: 0.11
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "Cards.kt"
Cohesion: 0.15
Nodes (8): CardSurface(), ConsentCard(), DoctorCard(), InfoChip(), MedicineCard(), SlotsRow(), SimhaShape(), SquircleShape

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 64 - "GNode"
Cohesion: 0.15
Nodes (5): GEdge, GNode, GraphDao, GraphRank, MemoryGraph

### Community 65 - "Agenda.kt"
Cohesion: 0.20
Nodes (3): AgendaDao, AgendaItem, Rule

### Community 67 - ".addMemory"
Cohesion: 0.36
Nodes (3): Fact, Facts, FactsResult

### Community 68 - "Components.kt"
Cohesion: 0.04
Nodes (34): Stroke, BottomBar(), AnimatedEntrance(), animMs(), Chip(), ChipGroup(), Grid(), pressClick() (+26 more)

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.27
Nodes (5): Form, FormStack, Step, Ask, Done

### Community 71 - "DoseLog"
Cohesion: 0.24
Nodes (6): DoseLog, DoseSlots, DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - ".run"
Cohesion: 0.07
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 83 - "Composable"
Cohesion: 0.22
Nodes (7): TodayItem, TodayState, Hairline(), ListRow(), QuickTile(), SmallPill(), todayText()

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - ".chat"
Cohesion: 0.29
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.19
Nodes (3): Agent, ChatApi, Msg

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 93 - "Db.kt"
Cohesion: 0.09
Nodes (10): ContactEntity, DailySignalEntity, FactEntity, GuardianDao, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao (+2 more)

### Community 94 - "Body"
Cohesion: 0.07
Nodes (76): Snap, AppNav(), AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail() (+68 more)

### Community 104 - "NodeType"
Cohesion: 0.20
Nodes (10): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+2 more)

### Community 105 - "LlmParse.kt"
Cohesion: 0.27
Nodes (3): History, LlmParse, SentenceSplitter

### Community 109 - "TaskType"
Cohesion: 0.14
Nodes (8): Slots, TaskType, Intake, Medicine, Reminder, Symptom, ToolIndex, Entry

### Community 120 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, Emergency, Primary, Secondary, Success

### Community 130 - ".listenSarvam"
Cohesion: 0.21
Nodes (6): Endpointer, EpState, Done, Timeout, Waiting, Wav

### Community 138 - ".run"
Cohesion: 0.28
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 144 - "RecognitionListener"
Cohesion: 0.15
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

### Community 145 - "FamilyLink.kt"
Cohesion: 0.46
Nodes (3): FamilyStatus, InviteRow, LinkRow

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 165 - "AppNav"
Cohesion: 0.23
Nodes (4): SimhaRoot(), Layout, ProvideLayout(), rememberLayout()

### Community 170 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 172 - ".check"
Cohesion: 0.23
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 173 - "localdate"
Cohesion: 0.13
Nodes (11): isDuplicateMemory(), nextOccurrence(), parseTime(), Slot, SlotKind, Checkin, Evening, Heat (+3 more)

### Community 176 - "ChipTone"
Cohesion: 0.50
Nodes (4): ChipTone, Neutral, Ok, Warm

### Community 178 - "Answer"
Cohesion: 0.31
Nodes (5): Answer, Fine, Help, Unknown, Reply

### Community 193 - "LlmConfig"
Cohesion: 0.28
Nodes (3): Grounding, HelperText, LlmConfig

### Community 194 - "JsonArray"
Cohesion: 0.32
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 202 - "Voice.kt"
Cohesion: 0.12
Nodes (4): VoiceIssue, LangMissing, None, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Primary`, `Emergency`, `Secondary`, `Success`, `Primary` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 532 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **140 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `Host`, `ContactInfo`, `TalkViewModel`, `Actions`, `jo`, `.run`, `FamilyWatch.kt`, `Wake.kt`, `Medicine`, `GuardianRepo`, `MainViewModel.kt`, `Models.kt`, `.execute`, `.openEmergencyScreen`, `Onboarding.kt`, `CareEngine`, `Reviewer.kt`, `CareEngine.kt`, `TalkViewModel.kt`, `MainViewModel`, `Wake.kt`, `SafeArea.kt`, `FallDetector.kt`, `.addMemory`, `.addMedicine`, `Emergency.kt`, `Db.kt`, `Body`, `.aux`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Primary`, `Emergency`, `Secondary` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `Host` be split into smaller, more focused modules?**
  _Cohesion score 0.07389162561576355 - nodes in this community are weakly interconnected._
- **Why does `ServiceLocator` connect `.run` to `MainViewModel.kt`, `Voice.kt`, `CareEngine`, `.run`, `Reviewer.kt`, `Runner.kt`, `CareEngine.kt`, `jo`, `Medicine`, `GuardianRepo`, `jo`, `Emergency.kt`, `MainViewModel.kt`, `LlmToolsTest.kt`, `Refill`, `Db.kt`, `LlmStore`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `ContactInfo` be split into smaller, more focused modules?**
  _Cohesion score 0.14761904761904762 - nodes in this community are weakly interconnected._
- **Why does `Runner` connect `.run` to `Onboarding.kt`, `Runner.kt`, `.run`, `Medicine`, `Cmd`, `Body`?**
  _High betweenness centrality (0.043) - this node is a cross-community bridge._