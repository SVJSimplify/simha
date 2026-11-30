# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~107,835 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2862 nodes · 8593 edges · 192 communities (63 shown, 129 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 451 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0f11b8bf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Wake.kt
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
- .eq
- .listen
- FallMachine
- jo
- MainActivity.kt
- .envelope
- WakeReason
- SarvamConfig
- Sig
- Models.kt
- Refill
- Theme.kt
- .execute
- Weather.kt
- Situation
- .parse
- asserttrue
- Onboarding.kt
- Perm
- Voice.kt
- UpdateState.kt
- CareEngine
- FakeHost
- Reviewer.kt
- Monitor.kt
- MsgRecorder
- .aux
- ContactMatch
- .next
- zoneid
- Cmd
- MainViewModel
- MainViewModel.kt
- ActivityService.kt
- .intake
- Runner.kt
- LlmConfig
- SafeArea.kt
- Open
- PillButton
- WakeReq
- .run
- SimhaAccess
- LlmStore
- GNode
- FadeWords
- .addMemory
- Hub
- Form
- Phone.kt
- Intent
- coroutinescope
- Emergency.kt
- Kit.kt
- .pollFamily
- Kind
- .resolve
- PermissionsHub
- LlmToolsTest.kt
- RecPhase
- Db.kt
- Components.kt
- Motion.kt
- AgendaStore
- Voice.kt
- NodeType
- .retrieve
- RobustTest
- SimhaApp.kt
- SarvamHealthTest.kt
- MedicinesScreen
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- Offer
- RefillTimingTest
- LlmStore
- Notifier
- LocaleCtx
- AppNav
- .pick
- TalkViewModel.kt
- Host
- Voice.kt

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 81 edges
2. `jo()` - 73 edges
3. `FakeHost` - 51 edges
4. `Wake` - 51 edges
5. `Repo` - 51 edges
6. `AgendaTest` - 45 edges
7. `TalkViewModel` - 43 edges
8. `ToolHost` - 40 edges
9. `Body()` - 38 edges
10. `LlmToolsTest` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Voice` --calls--> `SarvamClient`  [INFERRED]
  app/src/main/java/com/simha/app/voice/Voice.kt → app/src/main/java/com/simha/app/voice/SarvamClient.kt
- `CareEngine` --calls--> `FormStack`  [INFERRED]
  app/src/main/java/com/simha/app/care/CareEngine.kt → app/src/main/java/com/simha/app/care/Forms.kt
- `ConsentCard()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Cards.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `DoctorCard()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Cards.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `KnowsScreen()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Knows.kt → app/src/main/java/com/simha/app/ui/Components.kt

## Import Cycles
- None detected.

## Communities (192 total, 129 thin omitted)

### Community 3 - "TalkViewModel"
Cohesion: 0.14
Nodes (5): ConversationPanel(), TalkScreen(), ChatLine, TalkViewModel, UiMsg

### Community 5 - "MedicalProfile"
Cohesion: 0.15
Nodes (7): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, OpeningFillerTest

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 7 - "jo"
Cohesion: 0.11
Nodes (4): FamilyLink, Weekly, Remote, safe()

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.05
Nodes (36): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+28 more)

### Community 10 - "FamilyWatch.kt"
Cohesion: 0.10
Nodes (6): FamilyWatch, FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, FamilyRefill

### Community 16 - "FallMachine"
Cohesion: 0.06
Nodes (16): FallDetector, FallMachine, Phase, Free, Idle, Impact, SafeMath, Tone (+8 more)

### Community 18 - "MainActivity.kt"
Cohesion: 0.09
Nodes (3): MainActivity, ScreenshotTest, Variant

### Community 20 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 21 - "SarvamConfig"
Cohesion: 0.18
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.13
Nodes (11): Diary, Rollup, Sig, Signal, dayOf(), DayStats, dayStats(), WeekStats (+3 more)

### Community 23 - "Models.kt"
Cohesion: 0.26
Nodes (11): AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow, FamilyMessage, Memory, RecordingRow (+3 more)

### Community 25 - "Refill"
Cohesion: 0.14
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.10
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 29 - ".execute"
Cohesion: 0.04
Nodes (3): SimhaTools, ToolHost, HealthHost

### Community 30 - "Weather.kt"
Cohesion: 0.11
Nodes (11): Weather, WeatherReport, Slot, SlotKind, Checkin, Evening, Heat, Medicine (+3 more)

### Community 31 - "Situation"
Cohesion: 0.07
Nodes (24): DiaryMerge, Scam, Sig, ScamReport, FirstAid, Guide, Situation, Allergy (+16 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 34 - "Onboarding.kt"
Cohesion: 0.03
Nodes (5): OBK, tabSwitch(), CountdownCard(), permRes(), normPhone()

### Community 35 - "Perm"
Cohesion: 0.18
Nodes (12): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+4 more)

### Community 37 - "UpdateState.kt"
Cohesion: 0.15
Nodes (5): UpdateException, UpdateInfo, Updater, UpdateState, UpdateUi

### Community 41 - "Reviewer.kt"
Cohesion: 0.22
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Monitor.kt"
Cohesion: 0.12
Nodes (3): FamilyStatus, InviteRow, LinkRow

### Community 47 - "zoneid"
Cohesion: 0.06
Nodes (15): AgendaDao, AgendaItem, DoseLog, DoseSlots, NightState, Routine, isDuplicateMemory(), nextOccurrence() (+7 more)

### Community 48 - "Cmd"
Cohesion: 0.11
Nodes (25): Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright, Call (+17 more)

### Community 49 - "MainViewModel"
Cohesion: 0.13
Nodes (12): Snap, MainViewModel, OnboardingScreen(), StepName(), AboutPage(), BetaRow(), CheckinsPage(), hoursText() (+4 more)

### Community 50 - "MainViewModel.kt"
Cohesion: 0.06
Nodes (10): K, Prefs, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings, WakeWordEngine (+2 more)

### Community 52 - ".intake"
Cohesion: 0.11
Nodes (11): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+3 more)

### Community 54 - "Runner.kt"
Cohesion: 0.15
Nodes (3): Rule, Parser, When

### Community 55 - "LlmConfig"
Cohesion: 0.08
Nodes (16): Grounding, Completer, Helper, HelperText, PhotoResult, Failed, Ok, LlmClient (+8 more)

### Community 56 - "SafeArea.kt"
Cohesion: 0.13
Nodes (3): Location, SafeArea, LocationListener

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "PillButton"
Cohesion: 0.24
Nodes (10): CardSurface(), ChipTone, Neutral, Ok, Warm, ConsentCard(), DoctorCard(), InfoChip() (+2 more)

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 60 - ".run"
Cohesion: 0.23
Nodes (3): Runner, Countdown, Out

### Community 62 - "LlmStore"
Cohesion: 0.15
Nodes (9): CallResult, Called, Dialer, Failed, Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent (+1 more)

### Community 64 - "GNode"
Cohesion: 0.15
Nodes (4): GEdge, GNode, GraphDao, MemoryGraph

### Community 67 - ".addMemory"
Cohesion: 0.40
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.13
Nodes (12): Form, FormStack, Step, Ask, Done, TaskType, Intake, Medicine (+4 more)

### Community 72 - "Phone.kt"
Cohesion: 0.15
Nodes (8): Journal, Phone, Res, Failed, Missing, NeedPermission, Ok, Undoable

### Community 83 - "Kit.kt"
Cohesion: 0.07
Nodes (41): TodayItem, TodayState, AppNav(), PillButton(), TabFrame(), agoLabel(), agoMs(), FamilyAuthScreen() (+33 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, Emergency, Primary, Secondary, Success

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.09
Nodes (13): Agent, ChatApi, History, LlmParse, Msg, ParsedReply, SentenceSplitter, StreamAcc (+5 more)

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 93 - "Db.kt"
Cohesion: 0.09
Nodes (10): ContactEntity, DailySignalEntity, FactEntity, GuardianDao, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao (+2 more)

### Community 94 - "Components.kt"
Cohesion: 0.06
Nodes (49): TimeUtil, AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard() (+41 more)

### Community 96 - "Motion.kt"
Cohesion: 0.06
Nodes (30): Stroke, BottomBar(), AnimatedEntrance(), animMs(), OrbState, Idle, Listening, Speaking (+22 more)

### Community 102 - "Voice.kt"
Cohesion: 0.14
Nodes (5): Recorder, VoiceIssue, LangMissing, None, Unavailable

### Community 104 - "NodeType"
Cohesion: 0.20
Nodes (10): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+2 more)

### Community 115 - "RobustTest"
Cohesion: 0.16
Nodes (3): Slots, Speakable, RobustTest

### Community 130 - "SarvamHealthTest.kt"
Cohesion: 0.11
Nodes (8): HealthMemory, Endpointer, EpState, Done, Timeout, Waiting, Wav, SarvamHealthTest

### Community 137 - "MedicinesScreen"
Cohesion: 0.23
Nodes (7): doseStatusText(), MedicineForm(), MedicinesScreen(), showMillis(), showTime(), TimeDialog(), TimeTag()

### Community 138 - ".run"
Cohesion: 0.28
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 149 - "Offer"
Cohesion: 0.17
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 158 - "LocaleCtx"
Cohesion: 0.14
Nodes (3): LocaleCtx, LocalizedContext, UpdateInstallReceiver

### Community 165 - "AppNav"
Cohesion: 0.28
Nodes (4): SimhaRoot(), Layout, ProvideLayout(), rememberLayout()

### Community 171 - "TalkViewModel.kt"
Cohesion: 0.10
Nodes (10): FillerGate, AllergyCatch, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening (+2 more)

### Community 194 - "Host"
Cohesion: 0.14
Nodes (3): RecentTalk, Host, ChatApi

### Community 202 - "Voice.kt"
Cohesion: 0.16
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Notifications`, `Mic`, `Camera`, `Usage`, `FullScreen` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **129 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `Wake.kt`, `TalkViewModel`, `Actions`, `jo`, `.run`, `FamilyWatch.kt`, `Wake.kt`, `Medicine`, `GuardianRepo`, `FallMachine`, `Models.kt`, `.execute`, `Onboarding.kt`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `TalkViewModel.kt`, `.aux`, `MainViewModel`, `MainViewModel.kt`, `SafeArea.kt`, `LlmStore`, `Host`, `.addMemory`, `Emergency.kt`, `Db.kt`, `Components.kt`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Notifications`, `Mic`, `Camera` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `TalkViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.1371794871794872 - nodes in this community are weakly interconnected._
- **Why does `ServiceLocator` connect `.run` to `Wake.kt`, `jo`, `Medicine`, `GuardianRepo`, `jo`, `LlmStore`, `Refill`, `Voice.kt`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `MainViewModel.kt`, `Runner.kt`, `LlmConfig`, `.run`, `Emergency.kt`, `Db.kt`, `Voice.kt`, `SimhaApp.kt`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `MedicalProfile` be split into smaller, more focused modules?**
  _Cohesion score 0.146218487394958 - nodes in this community are weakly interconnected._
- **Why does `ToolHost` connect `.execute` to `ContactInfo`, `Host`, `SarvamHealthTest.kt`, `MedicalProfile`, `FakeHost`, `TalkViewModel.kt`, `Weather.kt`, `LlmToolsTest.kt`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._