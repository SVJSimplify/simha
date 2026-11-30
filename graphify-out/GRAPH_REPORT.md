# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 126 files · ~97,902 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 245 files seen (42%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2595 nodes · 7749 edges · 168 communities (64 shown, 104 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 448 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0db6189a`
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
- App.kt
- ConversationPanel.kt
- Query
- MainActivity.kt
- Screens.kt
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
- MsgRecorder
- .aux
- zoneid
- .next
- .finish
- TalkViewModel.kt
- Voice.kt
- SimhaApp.kt
- UpdateInstallReceiver.kt
- .intake
- LlmToolsTest.kt
- .run
- SafeArea.kt
- Open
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
- Runner.kt
- Oem
- Wake.kt
- Onboarding.kt
- HomeScreen
- .pollFamily
- Home.kt
- .resolve
- parseTime
- Caption
- .retrieve
- RecPhase
- TextTools.kt
- RobustTest
- HealthMemory
- Family.kt
- AgendaStore
- AlarmReceiver.kt
- NodeType
- MainViewModel.kt
- CareTest
- .remember
- Emergency.kt
- .conversation
- Components.kt
- GraphDao
- .respond
- Tone
- Test
- RecognitionListener
- CaregiverStats.kt
- Offer
- Context
- PermissionsHub.kt
- Composable
- MedicalIdScreen
- Host
- StepName
- ConversationPanel
- .toSig
- .handle

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 81 edges
2. `jo()` - 67 edges
3. `FakeHost` - 51 edges
4. `Repo` - 51 edges
5. `Wake` - 49 edges
6. `AgendaTest` - 45 edges
7. `TalkViewModel` - 43 edges
8. `ToolHost` - 39 edges
9. `LlmToolsTest` - 37 edges
10. `Caption()` - 35 edges

## Surprising Connections (you probably didn't know these)
- `SimhaRoot()` --calls--> `ProvideLayout()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `AppNav()` --calls--> `AuditScreen()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Caregiver.kt
- `AppNav()` --calls--> `animMs()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Components.kt
- `AppNav()` --calls--> `OnboardingScreen()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Onboarding.kt
- `AppNav()` --calls--> `ContactsScreen()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/App.kt → app/src/main/java/com/simha/app/ui/Screens.kt

## Import Cycles
- None detected.

## Communities (168 total, 104 thin omitted)

### Community 0 - "Body"
Cohesion: 0.13
Nodes (29): Body(), ButtonCore(), Chip(), ChipGroup(), EmergencyButton(), Grid(), LabeledField(), NavRow() (+21 more)

### Community 5 - "MedicalProfile"
Cohesion: 0.16
Nodes (7): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, OpeningFillerTest

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

### Community 9 - "with"
Cohesion: 0.06
Nodes (33): runs-on, steps, concurrency, cancel-in-progress, group, env, KEYSTORE_BASE64, VERSION_CODE (+25 more)

### Community 10 - "UpdateWorker.kt"
Cohesion: 0.06
Nodes (8): FamilyWatch, FamilyWatchWorker, Notifier, ActivityWorker, ReminderWorker, SyncWorker, Work, UpdateWorker

### Community 14 - "Cmd"
Cohesion: 0.07
Nodes (29): Rule, Cmd, Alarm, AlarmCancel, AlarmList, Back, Battery, Bright (+21 more)

### Community 16 - "ConversationPanel.kt"
Cohesion: 0.09
Nodes (3): TimeUtil, iconOf(), WakeWord

### Community 17 - "Query"
Cohesion: 0.14
Nodes (4): GuardianDao, MedicineEntity, SimhaDao, WeeklySignalEntity

### Community 19 - "Screens.kt"
Cohesion: 0.17
Nodes (3): OBK, openMaps(), PickPhone

### Community 20 - "WakeWord.kt"
Cohesion: 0.13
Nodes (3): WakeWordEngine, RecognitionListener, WakeWordPrefs

### Community 21 - "SarvamConfig"
Cohesion: 0.25
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.21
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.26
Nodes (13): FamilyStatus, InviteRow, LinkRow, AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow (+5 more)

### Community 25 - ".stream"
Cohesion: 0.23
Nodes (7): LlmClient, Caps, LlmConfig, LlmException, LlmParse, StreamAcc, CallAcc

### Community 26 - "Theme.kt"
Cohesion: 0.09
Nodes (11): SimhaColors, Hue, hueOf(), simhaColors(), anek(), baloo(), bodyFont(), scheme() (+3 more)

### Community 29 - ".execute"
Cohesion: 0.04
Nodes (3): SimhaTools, ToolHost, HealthHost

### Community 30 - "WakeMathTest"
Cohesion: 0.11
Nodes (11): Weather, WeatherReport, Slot, SlotKind, Checkin, Evening, Heat, Medicine (+3 more)

### Community 31 - "Situation"
Cohesion: 0.07
Nodes (23): Scam, Sig, ScamReport, FirstAid, Guide, Situation, Allergy, Anaphylaxis (+15 more)

### Community 33 - "ActivityService.kt"
Cohesion: 0.12
Nodes (7): FallDetector, FallMachine, Phase, Free, Idle, Impact, FallMachineTest

### Community 34 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 35 - "Perm"
Cohesion: 0.20
Nodes (10): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+2 more)

### Community 36 - "Voice.kt"
Cohesion: 0.10
Nodes (4): Langs, Patience, SpeakItem, Voice

### Community 37 - ".wrapped"
Cohesion: 0.19
Nodes (3): LocaleCtx, LocalizedContext, SimhaRoot()

### Community 39 - "Updater.kt"
Cohesion: 0.29
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 41 - "Reviewer.kt"
Cohesion: 0.21
Nodes (6): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse

### Community 48 - "TalkViewModel.kt"
Cohesion: 0.12
Nodes (12): CallResult, Called, Dialer, Failed, TalkEvent, Done, OpenEmergency, TalkMode (+4 more)

### Community 49 - "Voice.kt"
Cohesion: 0.12
Nodes (5): Recorder, VoiceIssue, LangMissing, None, Unavailable

### Community 50 - "SimhaApp.kt"
Cohesion: 0.14
Nodes (5): LlmStore, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 54 - "LlmToolsTest.kt"
Cohesion: 0.12
Nodes (5): EpState, Done, Timeout, Waiting, Wav

### Community 55 - ".run"
Cohesion: 0.11
Nodes (10): Agent, ChatApi, History, Msg, ParsedReply, SentenceSplitter, ToolCall, ChatApi (+2 more)

### Community 56 - "SafeArea.kt"
Cohesion: 0.10
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 59 - "WakeReq"
Cohesion: 0.25
Nodes (8): WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications, Overlay

### Community 61 - "ServiceLocator"
Cohesion: 0.12
Nodes (7): ContactEntity, FactEntity, OutboxEntity, ProfileEntity, SimhaDb, Remote, ServiceLocator

### Community 64 - "GNode"
Cohesion: 0.16
Nodes (4): GEdge, GNode, GraphRank, GraphText

### Community 65 - "CareEngine"
Cohesion: 0.06
Nodes (15): AgendaDao, AgendaItem, CareEngine, CareStore, Form, FormStack, Step, Ask (+7 more)

### Community 67 - ".addMemory"
Cohesion: 0.23
Nodes (4): Memory, Fact, Facts, FactsResult

### Community 68 - "Motion.kt"
Cohesion: 0.06
Nodes (5): OrbState, Idle, Listening, Speaking, Thinking

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 71 - "DoseLog"
Cohesion: 0.22
Nodes (7): DoseLog, Medicine, DoseSlots, DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 72 - ".run"
Cohesion: 0.07
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 77 - "Wake.kt"
Cohesion: 0.11
Nodes (6): forLang(), ActivityService, SimhaApp, toUi(), UiSettings, Escalation

### Community 82 - "Onboarding.kt"
Cohesion: 0.07
Nodes (3): openMaps(), PermText, permText()

### Community 83 - "HomeScreen"
Cohesion: 0.13
Nodes (25): AppNav(), tabSwitch(), agoText(), AnimatedEntrance(), PillButton(), TabFrame(), agoLabel(), agoMs() (+17 more)

### Community 85 - ".pollFamily"
Cohesion: 0.25
Nodes (3): WakeAudio, RoutineStore, WakeStore

### Community 88 - "parseTime"
Cohesion: 0.24
Nodes (4): isDuplicateMemory(), nextOccurrence(), parseTime(), ScheduleTest

### Community 90 - "Caption"
Cohesion: 0.18
Nodes (19): Snap, AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), eventLabel(), shortTime(), SignalDetail(), VoiceMessageCard() (+11 more)

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 104 - "NodeType"
Cohesion: 0.18
Nodes (11): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+3 more)

### Community 105 - "MainViewModel.kt"
Cohesion: 0.11
Nodes (3): K, Prefs, UiKeys

### Community 109 - ".remember"
Cohesion: 0.12
Nodes (24): Stroke, BottomBar(), animMs(), OptionRow(), pressClick(), pressScale(), SimhaSwitch(), CountdownCard() (+16 more)

### Community 115 - ".conversation"
Cohesion: 0.21
Nodes (3): ChatLine, RecentTalk, UiMsg

### Community 120 - "Components.kt"
Cohesion: 0.08
Nodes (8): Kind, Emergency, Primary, Secondary, Success, Layout, ProvideLayout(), rememberLayout()

### Community 128 - "Tone"
Cohesion: 0.33
Nodes (6): Tone, Danger, Gold, Outline, Primary, Tonal

### Community 144 - "RecognitionListener"
Cohesion: 0.17
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

### Community 146 - "CaregiverStats.kt"
Cohesion: 0.26
Nodes (8): Diary, Weekly, dayOf(), DayStats, dayStats(), WeekStats, weekStats(), CaregiverStatsTest

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 152 - "Composable"
Cohesion: 0.22
Nodes (6): TodayItem, TodayState, Hairline(), ListRow(), QuickTile(), todayText()

### Community 153 - "MedicalIdScreen"
Cohesion: 0.24
Nodes (5): roleLabel(), line(), MedicalIdNotif, MedicalIdScreen(), medLine()

### Community 155 - "StepName"
Cohesion: 0.44
Nodes (6): ChoiceCard(), OnboardingScreen(), Progress(), StepName(), StepWho(), Up()

### Community 156 - "ConversationPanel"
Cohesion: 0.28
Nodes (3): ConversationPanel(), FadeWords(), RoundIcon()

## Knowledge Gaps
- **165 isolated node(s):** `Sleep`, `Awake`, `Lonely`, `Heat`, `Out` (+160 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 492 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **104 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `TalkViewModel`, `Actions`, `Wake.kt`, `GuardianRepo`, `Query`, `Screens.kt`, `Models.kt`, `Host`, `StepName`, `.execute`, `.handle`, `MainViewModel`, `ActivityService.kt`, `Reviewer.kt`, `Monitor.kt`, `.aux`, `TalkViewModel.kt`, `LlmToolsTest.kt`, `SafeArea.kt`, `CareEngine`, `.uid`, `.addMemory`, `Runner.kt`, `Wake.kt`, `Onboarding.kt`, `Caption`, `MainViewModel.kt`, `Emergency.kt`, `.conversation`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Sleep`, `Awake`, `Lonely` to the rest of the system?**
  _165 weakly-connected nodes found - possible missing edges._
- **Should `Body` be split into smaller, more focused modules?**
  _Cohesion score 0.12682926829268293 - nodes in this community are weakly interconnected._
- **Why does `Wake` connect `Wake.kt` to `ActivityService.kt`, `MedicalProfile`, `AlarmReceiver.kt`, `MainViewModel.kt`, `Runner.kt`, `Monitor.kt`, `.aux`, `Wake.kt`, `TalkViewModel.kt`, `Onboarding.kt`, `.conversation`, `.pollFamily`, `LlmToolsTest.kt`, `SafeArea.kt`, `Components.kt`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `ContactInfo` be split into smaller, more focused modules?**
  _Cohesion score 0.13768115942028986 - nodes in this community are weakly interconnected._
- **Why does `Repo` connect `jo` to `.uid`, `MainViewModel.kt`, `Monitor.kt`, `GuardianRepo`, `Emergency.kt`, `TalkViewModel.kt`, `Query`, `SimhaApp.kt`, `Onboarding.kt`, `Screens.kt`, `Voice.kt`, `Home.kt`, `SafeArea.kt`, `ServiceLocator`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._