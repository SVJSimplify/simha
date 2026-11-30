# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~107,517 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2856 nodes · 8572 edges · 211 communities (70 shown, 141 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 451 edges (avg confidence: 0.83)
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
- Updater.kt
- Wake.kt
- GuardianRepo
- Cmd
- Test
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
- Home.kt
- Perm
- Voice.kt
- UpdateState.kt
- CareEngine
- FakeHost
- Reviewer.kt
- Monitor.kt
- MsgRecorder
- .aux
- GuardianTest
- .next
- .learn
- TalkViewModel.kt
- MainViewModel
- SimhaApp.kt
- ActivityService.kt
- .intake
- HealthHost
- LlmToolsTest.kt
- SafeArea.kt
- Open
- Cards.kt
- WakeReq
- .envelope
- GraphDao
- MedicinesScreen
- GNode
- Agenda.kt
- .addMemory
- Motion.kt
- Hub
- DoseLog
- .run
- PillButton
- Oem
- coroutinescope
- Wake.kt
- HomeScreen
- Composable
- .pollFamily
- .chat
- .resolve
- Settings.kt
- LlmToolsTest.kt
- RecPhase
- Db.kt
- Snap
- HealthMemory
- StringsCompleteTest.kt
- AgendaStore
- Weather.kt
- NodeType
- LlmToolsTest.kt
- CareTest
- TaskType
- RobustTest
- Components.kt
- MainViewModel.kt
- FillerGate
- .onCreate
- SarvamHealthTest
- Kit.kt
- .run
- .readPhoto
- Medicine
- TextTools.kt
- RecognitionListener
- Offer
- RefillTimingTest
- ToolIndex
- Notifier
- OnboardingScreen
- LocaleCtx
- AppNav
- .pick
- WakeReason
- CareEngine.kt
- .check
- nextOccurrence
- UpdateInstallReceiver.kt
- LocaleCtx.kt
- .toSig
- FadeWords
- Answer
- .shouldGround
- JsonArray
- Slots
- VoiceIssue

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
- `ShareWithFamilyCard()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Family.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `ChoiceCard()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Onboarding.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `Promise()` --calls--> `IconTile()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Welcome.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `PeoplePage()` --calls--> `StatusChip()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Settings.kt → app/src/main/java/com/simha/app/ui/Kit.kt
- `HealthScreen()` --calls--> `HeroCard()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Health.kt → app/src/main/java/com/simha/app/ui/Kit.kt

## Import Cycles
- None detected.

## Communities (211 total, 141 thin omitted)

### Community 3 - "TalkViewModel"
Cohesion: 0.13
Nodes (5): ConversationPanel(), TalkScreen(), ChatLine, TalkViewModel, UiMsg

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
Cohesion: 0.14
Nodes (5): FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.05
Nodes (31): Rule, Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright (+23 more)

### Community 15 - "Test"
Cohesion: 0.23
Nodes (5): Completer, Helper, FakeCompleter, FakeHostForHelper, HelperTest

### Community 19 - "Welcome.kt"
Cohesion: 0.12
Nodes (6): OrbState, Idle, Listening, Speaking, Thinking, Promise()

### Community 20 - "MainViewModel.kt"
Cohesion: 0.06
Nodes (10): Prefs, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings, WakeWord, WakeWordEngine (+2 more)

### Community 21 - "SarvamConfig"
Cohesion: 0.20
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.20
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.15
Nodes (19): AuditRow, CallRow, CaregiverRow, DailySignalRow, Diary, EventRow, FamilyMessage, RecordingRow (+11 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 30 - "Weather.kt"
Cohesion: 0.16
Nodes (9): Slot, SlotKind, Checkin, Evening, Heat, Medicine, Morning, WakeMath (+1 more)

### Community 31 - "Situation"
Cohesion: 0.11
Nodes (18): FirstAid, Guide, Situation, Allergy, Anaphylaxis, Bleeding, Breathless, Burn (+10 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 33 - "Squircle.kt"
Cohesion: 0.07
Nodes (15): FallDetector, FallMachine, Phase, Free, Idle, Impact, Tone, Danger (+7 more)

### Community 35 - "Perm"
Cohesion: 0.19
Nodes (11): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+3 more)

### Community 36 - "Voice.kt"
Cohesion: 0.07
Nodes (5): Patience, Recorder, SpeakItem, Voice, UtteranceProgressListener

### Community 41 - "Reviewer.kt"
Cohesion: 0.23
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Monitor.kt"
Cohesion: 0.11
Nodes (3): FamilyStatus, InviteRow, LinkRow

### Community 45 - "GuardianTest"
Cohesion: 0.15
Nodes (5): Scam, Sig, ScamReport, WakeWordMatcher, GuardianTest

### Community 47 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 48 - "TalkViewModel.kt"
Cohesion: 0.11
Nodes (10): AllergyCatch, RecentTalk, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening (+2 more)

### Community 49 - "MainViewModel"
Cohesion: 0.10
Nodes (14): Snap, MainViewModel, AppNav(), tabSwitch(), OnboardingScreen(), AboutPage(), BetaRow(), CheckinsPage() (+6 more)

### Community 50 - "SimhaApp.kt"
Cohesion: 0.15
Nodes (6): LlmStore, Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 55 - "LlmToolsTest.kt"
Cohesion: 0.26
Nodes (8): LlmClient, Caps, LlmConfig, LlmException, ParsedReply, StreamAcc, CallAcc, ToolCall

### Community 56 - "SafeArea.kt"
Cohesion: 0.11
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "Cards.kt"
Cohesion: 0.28
Nodes (10): CardSurface(), ChipTone, Neutral, Ok, Warm, ConsentCard(), DoctorCard(), InfoChip() (+2 more)

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 62 - "MedicinesScreen"
Cohesion: 0.36
Nodes (6): doseStatusText(), MedicineForm(), MedicinesScreen(), TimeDialog(), TimeTag(), Reveal()

### Community 64 - "GNode"
Cohesion: 0.19
Nodes (3): GEdge, GNode, GraphRank

### Community 65 - "Agenda.kt"
Cohesion: 0.13
Nodes (7): AgendaDao, AgendaItem, Recur, CallResult, Called, Dialer, Failed

### Community 67 - ".addMemory"
Cohesion: 0.36
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 71 - "DoseLog"
Cohesion: 0.22
Nodes (7): DoseLog, DoseSlots, parseTime(), DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - ".run"
Cohesion: 0.07
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 74 - "PillButton"
Cohesion: 0.11
Nodes (17): ButtonCore(), Chip(), ChipGroup(), EmergencyButton(), Grid(), OptionRow(), PillButton(), pressClick() (+9 more)

### Community 83 - "HomeScreen"
Cohesion: 0.09
Nodes (26): TodayItem, TodayState, agoText(), TabFrame(), agoLabel(), agoMs(), FamilyAuthScreen(), FamilyHomeScreen() (+18 more)

### Community 84 - "Composable"
Cohesion: 0.16
Nodes (24): Stroke, BottomBar(), AnimatedEntrance(), animMs(), SimhaSwitch(), BlurInText(), Completion(), CompletionThen() (+16 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - ".chat"
Cohesion: 0.29
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 90 - "Settings.kt"
Cohesion: 0.09
Nodes (7): OBK, openMaps(), PermText, permText(), findActivity(), openMaps(), PickPhone

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.20
Nodes (3): Agent, ChatApi, Msg

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 93 - "Db.kt"
Cohesion: 0.10
Nodes (10): ContactEntity, DailySignalEntity, FactEntity, GuardianDao, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao (+2 more)

### Community 94 - "Snap"
Cohesion: 0.13
Nodes (34): AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard(), BigButton() (+26 more)

### Community 104 - "NodeType"
Cohesion: 0.18
Nodes (11): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+3 more)

### Community 105 - "LlmToolsTest.kt"
Cohesion: 0.18
Nodes (3): History, LlmParse, SentenceSplitter

### Community 109 - "TaskType"
Cohesion: 0.15
Nodes (11): Form, FormStack, Step, Ask, Done, TaskType, Intake, Medicine (+3 more)

### Community 120 - "Components.kt"
Cohesion: 0.07
Nodes (6): Kind, Emergency, Primary, Secondary, Success, Layout

### Community 130 - "SarvamHealthTest"
Cohesion: 0.11
Nodes (7): Endpointer, EpState, Done, Timeout, Waiting, Wav, SarvamHealthTest

### Community 138 - ".run"
Cohesion: 0.28
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 140 - ".readPhoto"
Cohesion: 0.27
Nodes (4): HelperText, PhotoResult, Failed, Ok

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 144 - "RecognitionListener"
Cohesion: 0.16
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 157 - "OnboardingScreen"
Cohesion: 0.36
Nodes (6): ChoiceCard(), fadeUp(), Progress(), StepName(), StepWho(), Up()

### Community 165 - "AppNav"
Cohesion: 0.38
Nodes (3): SimhaRoot(), ProvideLayout(), rememberLayout()

### Community 170 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 172 - ".check"
Cohesion: 0.26
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 173 - "nextOccurrence"
Cohesion: 0.38
Nodes (3): isDuplicateMemory(), nextOccurrence(), ScheduleTest

### Community 178 - "Answer"
Cohesion: 0.31
Nodes (5): Answer, Fine, Help, Unknown, Reply

### Community 194 - "JsonArray"
Cohesion: 0.32
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 202 - "VoiceIssue"
Cohesion: 0.50
Nodes (4): VoiceIssue, LangMissing, None, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Failed`, `AlarmList`, `Back`, `Battery`, `Call112` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 527 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **141 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ServiceLocator` connect `.run` to `Agenda.kt`, `MainViewModel.kt`, `Voice.kt`, `CareEngine`, `.run`, `Reviewer.kt`, `jo`, `CareEngine.kt`, `Medicine`, `GuardianRepo`, `jo`, `Wake.kt`, `SimhaApp.kt`, `MainViewModel.kt`, `LlmToolsTest.kt`, `Refill`, `Db.kt`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Failed`, `AlarmList`, `Back` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `Host` be split into smaller, more focused modules?**
  _Cohesion score 0.08262108262108261 - nodes in this community are weakly interconnected._
- **Why does `Repo` connect `jo` to `Home.kt`, `Voice.kt`, `jo`, `Monitor.kt`, `.run`, `GuardianRepo`, `TalkViewModel.kt`, `Wake.kt`, `MainViewModel.kt`, `SafeArea.kt`, `MainViewModel.kt`, `Settings.kt`, `Db.kt`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `ContactInfo` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `jo()` connect `jo` to `Host`, `TalkViewModel`, `Actions`, `jo`, `.run`, `Wake.kt`, `Medicine`, `GuardianRepo`, `MainViewModel.kt`, `Models.kt`, `.execute`, `Squircle.kt`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `CareEngine.kt`, `.aux`, `TalkViewModel.kt`, `MainViewModel`, `SimhaApp.kt`, `SafeArea.kt`, `.addMemory`, `Wake.kt`, `Settings.kt`, `Db.kt`, `Snap`, `MainViewModel.kt`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._