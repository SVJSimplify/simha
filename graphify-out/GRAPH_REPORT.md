# Graph Report - Simha  (2026-11-29)

## Corpus Check
- 120 files · ~90,794 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 235 files seen (44%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2513 nodes · 7417 edges · 150 communities (57 shown, 93 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 416 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6516809e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Body
- ContactInfo
- TalkViewModel
- Actions
- MedicalProfile
- PlansTest
- jo
- .decide
- with
- UpdateWorker.kt
- Wake.kt
- GuardianRepo
- Cmd
- Onboarding.kt
- Query
- MainActivity.kt
- Uri
- WakeWord.kt
- SarvamConfig
- Sig
- Models.kt
- .stream
- Theme.kt
- .execute
- WakeMathTest
- Situation
- MainViewModel
- ActivityService.kt
- .learn
- Perm
- Voice.kt
- .wrapped
- Updater.kt
- FakeHost
- Reviewer.kt
- Wake.kt
- MsgRecorder
- UsageReader.kt
- .next
- .finish
- TalkViewModel.kt
- Voice.kt
- LlmStore
- UpdateInstallReceiver.kt
- .intake
- LlmToolsTest.kt
- .run
- SafeArea.kt
- Open
- Host
- WakeReq
- .envelope
- ServiceLocator
- UpdateState.kt
- GNode
- CareEngine
- .uid
- .addMemory
- Motion.kt
- Hub
- WakeReason
- DoseLog
- .run
- Slots
- Oem
- Notifier.kt
- TaskType
- .pollFamily
- Agenda.kt
- .resolve
- parseTime
- .retrieve
- RecPhase
- TextTools.kt
- RobustTest
- HealthMemory
- .escalate
- AgendaStore
- AlarmReceiver.kt
- NodeType
- LlmStore
- CareTest
- HomeScreen
- Emergency.kt
- ContactMatch
- Components.kt
- SlotKind
- .handle
- Tone
- Test

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 77 edges
2. `jo()` - 67 edges
3. `FakeHost` - 51 edges
4. `Repo` - 51 edges
5. `Wake` - 49 edges
6. `AgendaTest` - 45 edges
7. `TalkViewModel` - 41 edges
8. `ToolHost` - 38 edges
9. `LlmToolsTest` - 37 edges
10. `HomeScreen()` - 35 edges

## Surprising Connections (you probably didn't know these)
- `CareEngine` --calls--> `FormStack`  [INFERRED]
  app/src/main/java/com/simha/app/care/CareEngine.kt → app/src/main/java/com/simha/app/care/Forms.kt
- `SimhaRoot()` --calls--> `ProvideLayout()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `BottomBar()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `AppNav()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `AppNav()` --calls--> `HealthScreen()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Health.kt

## Import Cycles
- None detected.

## Communities (150 total, 93 thin omitted)

### Community 0 - "Body"
Cohesion: 0.10
Nodes (56): Snap, AppNav(), AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail() (+48 more)

### Community 3 - "TalkViewModel"
Cohesion: 0.15
Nodes (5): ConversationPanel(), RoundIcon(), TalkScreen(), TalkViewModel, UiMsg

### Community 4 - "Actions"
Cohesion: 0.25
Nodes (3): Actions, forLang(), openMaps()

### Community 5 - "MedicalProfile"
Cohesion: 0.17
Nodes (7): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, OpeningFillerTest

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 8 - ".decide"
Cohesion: 0.16
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (33): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+25 more)

### Community 10 - "UpdateWorker.kt"
Cohesion: 0.11
Nodes (4): ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.07
Nodes (29): Rule, Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright (+21 more)

### Community 15 - "Onboarding.kt"
Cohesion: 0.04
Nodes (10): OBK, BottomBar(), tabSwitch(), showTime(), TimeDialog(), fadeUp(), hoursText(), HuePicker() (+2 more)

### Community 17 - "Query"
Cohesion: 0.09
Nodes (11): ContactEntity, DailySignalEntity, FactEntity, GuardianDao, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao (+3 more)

### Community 19 - "Uri"
Cohesion: 0.17
Nodes (5): findActivity(), PermissionsHub(), openMaps(), PickPhone, rememberPicker()

### Community 20 - "WakeWord.kt"
Cohesion: 0.06
Nodes (7): K, Prefs, UiKeys, WakeWord, WakeWordEngine, RecognitionListener, WakeWordPrefs

### Community 21 - "SarvamConfig"
Cohesion: 0.18
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.14
Nodes (11): Diary, TimeUtil, Sig, Signal, dayOf(), DayStats, dayStats(), WeekStats (+3 more)

### Community 23 - "Models.kt"
Cohesion: 0.29
Nodes (11): AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow, FamilyMessage, RecordingRow, UserRow (+3 more)

### Community 25 - ".stream"
Cohesion: 0.21
Nodes (7): LlmClient, Caps, LlmConfig, LlmException, LlmParse, StreamAcc, CallAcc

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 29 - ".execute"
Cohesion: 0.05
Nodes (4): SimhaTools, ToolHost, HealthHost, SarvamHealthTest

### Community 30 - "WakeMathTest"
Cohesion: 0.14
Nodes (5): Weather, WeatherReport, Slot, WakeMath, WakeMathTest

### Community 31 - "Situation"
Cohesion: 0.06
Nodes (24): DiaryMerge, Scam, Sig, ScamReport, FirstAid, Guide, Situation, Allergy (+16 more)

### Community 32 - "MainViewModel"
Cohesion: 0.10
Nodes (8): MainViewModel, ChoiceCard(), OnboardingScreen(), Progress(), StepName(), StepWho(), Up(), CheckinsPage()

### Community 33 - "ActivityService.kt"
Cohesion: 0.08
Nodes (8): ActivityService, FallDetector, FallMachine, Phase, Free, Idle, Impact, FallMachineTest

### Community 34 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 35 - "Perm"
Cohesion: 0.16
Nodes (13): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+5 more)

### Community 36 - "Voice.kt"
Cohesion: 0.11
Nodes (4): Patience, Recorder, SpeakItem, Voice

### Community 37 - ".wrapped"
Cohesion: 0.25
Nodes (3): LocaleCtx, LocalizedContext, SimhaRoot()

### Community 39 - "Updater.kt"
Cohesion: 0.38
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 41 - "Reviewer.kt"
Cohesion: 0.21
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Wake.kt"
Cohesion: 0.10
Nodes (7): CallResult, Called, Dialer, Failed, Rollup, toUi(), UiSettings

### Community 48 - "TalkViewModel.kt"
Cohesion: 0.11
Nodes (10): AllergyCatch, RecentTalk, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening (+2 more)

### Community 49 - "Voice.kt"
Cohesion: 0.09
Nodes (10): RecognitionListener, VoiceFail, VoiceIssue, LangMissing, None, Unavailable, VoiceKind, Failed (+2 more)

### Community 50 - "LlmStore"
Cohesion: 0.22
Nodes (5): Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 52 - ".intake"
Cohesion: 0.19
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 54 - "LlmToolsTest.kt"
Cohesion: 0.09
Nodes (6): History, SentenceSplitter, EpState, Done, Timeout, Waiting

### Community 55 - ".run"
Cohesion: 0.13
Nodes (9): Agent, ChatApi, Msg, ParsedReply, ToolCall, ChatApi, ChatApi, ChatApi (+1 more)

### Community 56 - "SafeArea.kt"
Cohesion: 0.10
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 61 - "ServiceLocator"
Cohesion: 0.15
Nodes (3): Work, ServiceLocator, SimhaApp

### Community 64 - "GNode"
Cohesion: 0.15
Nodes (5): GEdge, GNode, GraphDao, GraphRank, MemoryGraph

### Community 67 - ".addMemory"
Cohesion: 0.32
Nodes (3): Fact, Facts, FactsResult

### Community 68 - "Motion.kt"
Cohesion: 0.04
Nodes (6): OrbState, Idle, Listening, Speaking, Thinking, FadeWords()

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 71 - "DoseLog"
Cohesion: 0.21
Nodes (7): DoseLog, Medicine, DoseSlots, DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - ".run"
Cohesion: 0.07
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 82 - "TaskType"
Cohesion: 0.17
Nodes (11): Form, FormStack, Step, Ask, Done, TaskType, Intake, Medicine (+3 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - "Agenda.kt"
Cohesion: 0.19
Nodes (3): AgendaDao, AgendaItem, Lex

### Community 88 - "parseTime"
Cohesion: 0.32
Nodes (4): isDuplicateMemory(), nextOccurrence(), parseTime(), ScheduleTest

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 104 - "NodeType"
Cohesion: 0.20
Nodes (10): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+2 more)

### Community 109 - "HomeScreen"
Cohesion: 0.07
Nodes (37): Stroke, TodayItem, TodayState, AnimatedEntrance(), animMs(), SimhaSwitch(), TabFrame(), HealthScreen() (+29 more)

### Community 120 - "Components.kt"
Cohesion: 0.09
Nodes (8): Kind, Emergency, Primary, Secondary, Success, Layout, ProvideLayout(), rememberLayout()

### Community 126 - "SlotKind"
Cohesion: 0.33
Nodes (6): SlotKind, Checkin, Evening, Heat, Medicine, Morning

### Community 128 - "Tone"
Cohesion: 0.33
Nodes (6): Tone, Danger, Gold, Outline, Primary, Tonal

## Knowledge Gaps
- **160 isolated node(s):** `Medicine`, `Reminder`, `Symptom`, `Intake`, `AlarmList` (+155 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 476 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **93 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `Body`, `ContactInfo`, `TalkViewModel`, `Actions`, `.decide`, `Wake.kt`, `GuardianRepo`, `Onboarding.kt`, `Query`, `WakeWord.kt`, `Models.kt`, `.execute`, `MainViewModel`, `ActivityService.kt`, `Reviewer.kt`, `Wake.kt`, `TalkViewModel.kt`, `LlmStore`, `SafeArea.kt`, `Host`, `CareEngine`, `.uid`, `.addMemory`, `.escalate`, `Emergency.kt`, `.handle`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Medicine`, `Reminder`, `Symptom` to the rest of the system?**
  _160 weakly-connected nodes found - possible missing edges._
- **Should `Body` be split into smaller, more focused modules?**
  _Cohesion score 0.1038961038961039 - nodes in this community are weakly interconnected._
- **Why does `Wake` connect `Wake.kt` to `ActivityService.kt`, `TalkViewModel`, `MedicalProfile`, `.decide`, `Reviewer.kt`, `Wake.kt`, `Onboarding.kt`, `TalkViewModel.kt`, `WakeWord.kt`, `.pollFamily`, `.resolve`, `SafeArea.kt`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `PlansTest` be split into smaller, more focused modules?**
  _Cohesion score 0.07092198581560284 - nodes in this community are weakly interconnected._
- **Why does `Repo` connect `jo` to `.escalate`, `.uid`, `Voice.kt`, `.decide`, `Wake.kt`, `GuardianRepo`, `Emergency.kt`, `Onboarding.kt`, `Query`, `TalkViewModel.kt`, `Voice.kt`, `WakeWord.kt`, `SafeArea.kt`, `ServiceLocator`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._