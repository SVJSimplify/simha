# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~107,693 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2859 nodes · 8583 edges · 212 communities (75 shown, 137 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 450 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1408eb63`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Query
- ContactInfo
- TalkViewModel
- Actions
- MedicalProfile
- StepId
- jo
- .decide
- with
- FamilyWatch.kt
- Updater.kt
- Wake.kt
- GuardianRepo
- .eq
- Test
- FallMachine
- jo
- MainActivity.kt
- Welcome.kt
- WakeWord.kt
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
- MsgRecorder
- .aux
- GuardianTest.kt
- .next
- .learn
- Cmd
- MainViewModel
- Wake.kt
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
- Agenda.kt
- .addMemory
- Hub
- Form
- DoseLog
- Phone.kt
- Home.kt
- Onboarding.kt
- coroutinescope
- Emergency.kt
- HomeScreen
- .pollFamily
- ConversationPanel.kt
- .resolve
- WakeRequest
- Settings.kt
- LlmToolsTest.kt
- RecPhase
- Db.kt
- Caption
- Modifier
- PlansTest
- AgendaStore
- Voice.kt
- NodeType
- Body
- CaregiverStats.kt
- ToolIndex
- RobustTest
- Components.kt
- SimhaApp.kt
- StepName
- .onCreate
- SarvamHealthTest.kt
- RecognitionListener
- MedicinesScreen
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- Answer
- .appSettings
- FamilyLink.kt
- Offer
- RefillTimingTest
- LlmStore
- Notifier
- LocaleCtx
- AppNav
- .pick
- LocaleCtx.kt
- TalkViewModel.kt
- .check
- ScheduleTest
- UpdateInstallReceiver.kt
- FillerGate
- JsonElement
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
- `ConsentCard()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Cards.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `DoctorCard()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Cards.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `AuditScreen()` --calls--> `Body()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Caregiver.kt → app/src/main/java/com/simha/app/ui/Components.kt

## Import Cycles
- None detected.

## Communities (212 total, 137 thin omitted)

### Community 3 - "TalkViewModel"
Cohesion: 0.11
Nodes (8): ConversationPanel(), FadeWords(), RoundIcon(), TalkScreen(), ChatLine, RecentTalk, TalkViewModel, UiMsg

### Community 5 - "MedicalProfile"
Cohesion: 0.08
Nodes (17): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, Levels, WakeReason (+9 more)

### Community 6 - "StepId"
Cohesion: 0.10
Nodes (20): Ago, Days, Hours, Minutes, Never, Now, EmergencyPlan, Step (+12 more)

### Community 7 - "jo"
Cohesion: 0.14
Nodes (3): FamilyLink, Remote, safe()

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.05
Nodes (36): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+28 more)

### Community 10 - "FamilyWatch.kt"
Cohesion: 0.14
Nodes (6): forLang(), FamilyWatchWorker, ActivityWorker, ReminderWorker, SyncWorker, UpdateWorker

### Community 15 - "Test"
Cohesion: 0.24
Nodes (6): Completer, Helper, LlmException, FakeCompleter, FakeHostForHelper, HelperTest

### Community 16 - "FallMachine"
Cohesion: 0.11
Nodes (8): FallDetector, FallMachine, Phase, Free, Idle, Impact, SafeMath, FallMachineTest

### Community 18 - "MainActivity.kt"
Cohesion: 0.08
Nodes (3): MainActivity, ScreenshotTest, Variant

### Community 20 - "WakeWord.kt"
Cohesion: 0.18
Nodes (3): WakeWord, WakeWordEngine, WakeWordPrefs

### Community 21 - "SarvamConfig"
Cohesion: 0.21
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.19
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.38
Nodes (10): AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow, FamilyMessage, RecordingRow, UserRow (+2 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 29 - ".execute"
Cohesion: 0.03
Nodes (4): SimhaTools, ToolHost, Host, HealthHost

### Community 30 - "Weather.kt"
Cohesion: 0.09
Nodes (11): Weather, WeatherReport, Slot, SlotKind, Checkin, Evening, Heat, Medicine (+3 more)

### Community 31 - "Situation"
Cohesion: 0.11
Nodes (18): FirstAid, Guide, Situation, Allergy, Anaphylaxis, Bleeding, Breathless, Burn (+10 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 33 - "Squircle.kt"
Cohesion: 0.13
Nodes (10): Tone, Danger, Gold, Outline, Primary, Tonal, rad(), SimhaShape() (+2 more)

### Community 35 - "Perm"
Cohesion: 0.19
Nodes (11): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+3 more)

### Community 36 - "Voice.kt"
Cohesion: 0.12
Nodes (3): Patience, Recorder, Voice

### Community 41 - "Reviewer.kt"
Cohesion: 0.23
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 45 - "GuardianTest.kt"
Cohesion: 0.12
Nodes (6): DiaryMerge, Scam, Sig, ScamReport, WakeWordMatcher, GuardianTest

### Community 46 - ".next"
Cohesion: 0.11
Nodes (3): Recur, AgendaTest, StringsCompleteTest

### Community 47 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 48 - "Cmd"
Cohesion: 0.11
Nodes (25): Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright, Call (+17 more)

### Community 49 - "MainViewModel"
Cohesion: 0.15
Nodes (4): MainViewModel, CheckinsPage(), hoursText(), minutesText()

### Community 50 - "Wake.kt"
Cohesion: 0.11
Nodes (6): Prefs, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings

### Community 52 - ".intake"
Cohesion: 0.11
Nodes (11): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+3 more)

### Community 54 - "Runner.kt"
Cohesion: 0.16
Nodes (3): Rule, Parser, When

### Community 55 - "LlmConfig"
Cohesion: 0.17
Nodes (7): Grounding, HelperText, PhotoResult, Failed, Ok, LlmClient, LlmConfig

### Community 56 - "SafeArea.kt"
Cohesion: 0.12
Nodes (3): Location, SafeArea, LocationListener

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "PillButton"
Cohesion: 0.16
Nodes (15): CardSurface(), ChipTone, Neutral, Ok, Warm, ConsentCard(), DoctorCard(), InfoChip() (+7 more)

### Community 59 - "WakeReq"
Cohesion: 0.19
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 60 - ".run"
Cohesion: 0.22
Nodes (3): Runner, Countdown, Out

### Community 62 - "LlmStore"
Cohesion: 0.16
Nodes (9): CallResult, Called, Dialer, Failed, Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent (+1 more)

### Community 64 - "GNode"
Cohesion: 0.15
Nodes (4): GEdge, GNode, GraphDao, MemoryGraph

### Community 67 - ".addMemory"
Cohesion: 0.36
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.17
Nodes (11): Form, FormStack, Step, Ask, Done, TaskType, Intake, Medicine (+3 more)

### Community 71 - "DoseLog"
Cohesion: 0.22
Nodes (7): DoseLog, DoseSlots, parseTime(), DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - "Phone.kt"
Cohesion: 0.15
Nodes (8): Journal, Phone, Res, Failed, Missing, NeedPermission, Ok, Undoable

### Community 76 - "Onboarding.kt"
Cohesion: 0.07
Nodes (6): OBK, openMaps(), PermText, permText(), openMaps(), PickPhone

### Community 83 - "HomeScreen"
Cohesion: 0.12
Nodes (24): TodayItem, TodayState, agoText(), AnimatedEntrance(), TabFrame(), agoLabel(), agoMs(), FamilyHomeScreen() (+16 more)

### Community 85 - ".pollFamily"
Cohesion: 0.27
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 86 - "ConversationPanel.kt"
Cohesion: 0.11
Nodes (5): Kind, Emergency, Primary, Secondary, Success

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.15
Nodes (5): Agent, ChatApi, History, Msg, SentenceSplitter

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 93 - "Db.kt"
Cohesion: 0.15
Nodes (9): ContactEntity, DailySignalEntity, FactEntity, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDao, SimhaDb (+1 more)

### Community 94 - "Caption"
Cohesion: 0.09
Nodes (28): Snap, AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard() (+20 more)

### Community 96 - "Modifier"
Cohesion: 0.14
Nodes (31): Stroke, animMs(), ButtonCore(), Chip(), ChipGroup(), EmergencyButton(), Grid(), OptionRow() (+23 more)

### Community 102 - "Voice.kt"
Cohesion: 0.14
Nodes (5): SpeakItem, VoiceIssue, LangMissing, None, Unavailable

### Community 104 - "NodeType"
Cohesion: 0.18
Nodes (11): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+3 more)

### Community 105 - "Body"
Cohesion: 0.22
Nodes (17): Body(), NavRow(), PrimaryButton(), SecondaryButton(), SectionTitle(), SwitchRow(), RoleScreen(), PermissionsHub() (+9 more)

### Community 106 - "CaregiverStats.kt"
Cohesion: 0.29
Nodes (8): Diary, Weekly, dayOf(), DayStats, dayStats(), WeekStats, weekStats(), CaregiverStatsTest

### Community 115 - "RobustTest"
Cohesion: 0.16
Nodes (3): Slots, Speakable, RobustTest

### Community 120 - "Components.kt"
Cohesion: 0.06
Nodes (7): Layout, OrbState, Idle, Listening, Speaking, Thinking, SimhaOrb()

### Community 127 - "StepName"
Cohesion: 0.33
Nodes (7): ChoiceCard(), fadeUp(), OnboardingScreen(), Progress(), StepName(), StepWho(), Up()

### Community 130 - "SarvamHealthTest.kt"
Cohesion: 0.09
Nodes (9): HealthMemory, readable(), Endpointer, EpState, Done, Timeout, Waiting, Wav (+1 more)

### Community 137 - "MedicinesScreen"
Cohesion: 0.39
Nodes (5): doseStatusText(), MedicineForm(), MedicinesScreen(), TimeDialog(), TimeTag()

### Community 138 - ".run"
Cohesion: 0.28
Nodes (4): RefillStore, Offer, RefillWatch, ServiceLocator

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 142 - "TextTools.kt"
Cohesion: 0.24
Nodes (3): Caps, Compat, TextTools

### Community 144 - "Answer"
Cohesion: 0.31
Nodes (5): Answer, Fine, Help, Unknown, Reply

### Community 148 - "FamilyLink.kt"
Cohesion: 0.46
Nodes (3): FamilyStatus, InviteRow, LinkRow

### Community 149 - "Offer"
Cohesion: 0.15
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 165 - "AppNav"
Cohesion: 0.23
Nodes (7): AppNav(), BottomBar(), SimhaRoot(), tabSwitch(), ProvideLayout(), rememberLayout(), UndoHost()

### Community 171 - "TalkViewModel.kt"
Cohesion: 0.08
Nodes (9): AllergyCatch, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening, Speaking (+1 more)

### Community 172 - ".check"
Cohesion: 0.39
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 173 - "ScheduleTest"
Cohesion: 0.40
Nodes (3): isDuplicateMemory(), nextOccurrence(), ScheduleTest

### Community 194 - "LlmToolsTest.kt"
Cohesion: 0.13
Nodes (10): ParsedReply, StreamAcc, CallAcc, ToolCall, ChatApi, ChatApi, ChatApi, ChatApi (+2 more)

### Community 202 - "Voice.kt"
Cohesion: 0.16
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Waiting`, `Done`, `Timeout`, `AlarmList`, `Back` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 535 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **137 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `Query`, `TalkViewModel`, `Actions`, `jo`, `.run`, `Wake.kt`, `Medicine`, `GuardianRepo`, `FallMachine`, `Models.kt`, `.execute`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `TalkViewModel.kt`, `MainViewModel`, `Wake.kt`, `SafeArea.kt`, `LlmStore`, `Onboarding.kt`, `Emergency.kt`, `WakeRequest`, `Caption`, `SimhaApp.kt`, `StepName`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Waiting`, `Done`, `Timeout` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `Query` be split into smaller, more focused modules?**
  _Cohesion score 0.1349206349206349 - nodes in this community are weakly interconnected._
- **Why does `ServiceLocator` connect `.run` to `Query`, `SimhaApp.kt`, `Voice.kt`, `CareEngine`, `jo`, `Reviewer.kt`, `Medicine`, `GuardianRepo`, `jo`, `Emergency.kt`, `Wake.kt`, `Runner.kt`, `LlmConfig`, `LlmStore`, `Refill`, `.run`, `Db.kt`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `TalkViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.10549645390070922 - nodes in this community are weakly interconnected._
- **Why does `Cmd` connect `Cmd` to `.run`, `Runner.kt`, `.eq`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._