# Graph Report - Simha  (2026-11-30)

## Corpus Check
- 141 files · ~108,366 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 103 file(s) not represented in the graph (top: .xml 91, .ttf 9, (none) 1)
- WARNING: 103 of 260 files seen (40%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2864 nodes · 8596 edges · 197 communities (68 shown, 129 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 452 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `678a7703`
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
- WakeReason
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
- Onboarding.kt
- Perm
- Voice.kt
- UpdateState.kt
- CareEngine
- FakeHost
- Reviewer.kt
- Monitor.kt
- MsgRecorder
- Actions.kt
- parseTime
- .next
- .learn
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
- Runner.kt
- LlmStore
- GNode
- FadeWords
- .addMemory
- Hub
- Form
- .run
- Oem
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
- Settings.kt
- Motion.kt
- ScreenshotTest
- AgendaStore
- VoiceIssue
- NodeType
- UpdateInstallReceiver.kt
- JsonArray
- SimhaColors
- .run
- ChipTone
- ServiceLocator
- Palettes.kt
- SarvamHealthTest.kt
- .run
- UtteranceProgressListener
- Medicine
- TextTools.kt
- Offer
- RefillTimingTest
- Notifier
- LocaleCtx
- App.kt
- .pick
- TalkViewModel.kt
- Weather.kt
- .respond
- Voice.kt

## God Nodes (most connected - your core abstractions)
1. `MainViewModel` - 81 edges
2. `jo()` - 73 edges
3. `FakeHost` - 51 edges
4. `Wake` - 51 edges
5. `Repo` - 51 edges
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
- `MedicinesScreen()` --calls--> `todayDoses()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/meds/MedicinesScreen.kt → app/src/main/java/com/simha/app/ui/meds/MedSchedule.kt
- `SimhaTheme()` --calls--> `simhaColors()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/theme/Theme.kt → app/src/main/java/com/simha/app/ui/theme/Palettes.kt
- `CountdownCard()` --calls--> `HeroCard()`  [INFERRED]
  app/src/main/java/com/simha/app/ui/Countdown.kt → app/src/main/java/com/simha/app/ui/Kit.kt

## Import Cycles
- None detected.

## Communities (197 total, 129 thin omitted)

### Community 0 - ".check"
Cohesion: 0.26
Nodes (3): UpdateException, UpdateInfo, Updater

### Community 3 - "TalkViewModel"
Cohesion: 0.15
Nodes (5): ConversationPanel(), TalkScreen(), ChatLine, TalkViewModel, UiMsg

### Community 4 - "Actions"
Cohesion: 0.20
Nodes (3): Actions, Perms, openMaps()

### Community 5 - "MedicalProfile"
Cohesion: 0.17
Nodes (7): ContactLine, Guardian, GuardianContext, Known, MedLine, MedicalProfile, OpeningFillerTest

### Community 6 - "PlansTest"
Cohesion: 0.07
Nodes (25): Ago, Days, Hours, Minutes, Never, Now, Answer, Fine (+17 more)

### Community 7 - "jo"
Cohesion: 0.13
Nodes (3): FamilyLink, Prefs, safe()

### Community 8 - ".decide"
Cohesion: 0.17
Nodes (9): Approvals, Decision, AlertFamily, EscalateCallFamily, None, PromptCheckin, Rules, RulesEngine (+1 more)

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
Cohesion: 0.19
Nodes (8): ContactEntity, DailySignalEntity, FactEntity, MedicineEntity, OutboxEntity, ProfileEntity, SimhaDb, WeeklySignalEntity

### Community 16 - "FallMachine"
Cohesion: 0.05
Nodes (16): ActivityService, FallDetector, FallMachine, Phase, Free, Idle, Impact, Tone (+8 more)

### Community 20 - "WakeReason"
Cohesion: 0.22
Nodes (9): WakeReason, Checkin, Evening, Fall, FamilyMessage, Heat, Medicine, Morning (+1 more)

### Community 21 - "SarvamConfig"
Cohesion: 0.23
Nodes (4): SarvamConfig, Sarvam, SarvamException, SarvamClient

### Community 22 - "Sig"
Cohesion: 0.21
Nodes (4): Rollup, Sig, Signal, SignalTest

### Community 23 - "Models.kt"
Cohesion: 0.26
Nodes (11): AuditRow, CallRow, CaregiverRow, DailySignalRow, EventRow, FamilyMessage, Memory, RecordingRow (+3 more)

### Community 25 - "Refill"
Cohesion: 0.13
Nodes (4): Refill, RefillItem, RefillState, RefillTest

### Community 26 - "Theme.kt"
Cohesion: 0.13
Nodes (6): anek(), baloo(), bodyFont(), simhaFont(), SimhaTheme(), typography()

### Community 29 - ".execute"
Cohesion: 0.03
Nodes (4): SimhaTools, ToolHost, Host, HealthHost

### Community 30 - "WakeMathTest"
Cohesion: 0.25
Nodes (3): Slot, WakeMath, WakeMathTest

### Community 31 - "Situation"
Cohesion: 0.06
Nodes (24): DiaryMerge, Scam, Sig, ScamReport, FirstAid, Guide, Situation, Allergy (+16 more)

### Community 32 - ".parse"
Cohesion: 0.14
Nodes (7): Counts, StockCmd, Bought, Delta, Have, Lex, CountsTest

### Community 34 - "Onboarding.kt"
Cohesion: 0.03
Nodes (22): OBK, TodayItem, TodayState, eventLabel(), SignalDetail(), Hairline(), HomeScreen(), ListRow() (+14 more)

### Community 35 - "Perm"
Cohesion: 0.18
Nodes (11): Perm, Battery, CallPhone, Camera, FullScreen, Mic, Notifications, Overlay (+3 more)

### Community 36 - "Voice.kt"
Cohesion: 0.11
Nodes (3): Patience, SpeakItem, Voice

### Community 41 - "Reviewer.kt"
Cohesion: 0.22
Nodes (7): Review, ReviewConcern, Reviewer, ReviewLink, ReviewNode, ReviewParse, Langs

### Community 42 - "Monitor.kt"
Cohesion: 0.11
Nodes (3): FamilyStatus, InviteRow, LinkRow

### Community 45 - "parseTime"
Cohesion: 0.22
Nodes (7): DoseLog, DoseSlots, parseTime(), DueDose, nextDose(), todayDoses(), MedScheduleTest

### Community 47 - ".learn"
Cohesion: 0.20
Nodes (3): NightState, Routine, RoutineTest

### Community 48 - "nextOccurrence"
Cohesion: 0.18
Nodes (9): isDuplicateMemory(), nextOccurrence(), SlotKind, Checkin, Evening, Heat, Medicine, Morning (+1 more)

### Community 50 - "MainViewModel.kt"
Cohesion: 0.06
Nodes (10): K, setVibrate(), vibrateFlow(), toUi(), UiKeys, UiSettings, WakeWord, WakeWordEngine (+2 more)

### Community 51 - "CaregiverStats.kt"
Cohesion: 0.24
Nodes (9): Diary, Weekly, TimeUtil, dayOf(), DayStats, dayStats(), WeekStats, weekStats() (+1 more)

### Community 52 - ".intake"
Cohesion: 0.18
Nodes (9): CareFacts, Checks, Flag, MealSkipped, MoodLow, PainUp, SleepShort, WaterHigh (+1 more)

### Community 55 - "LlmConfig"
Cohesion: 0.10
Nodes (15): Grounding, Completer, Helper, PhotoResult, Failed, Ok, LlmClient, Caps (+7 more)

### Community 56 - "SafeArea.kt"
Cohesion: 0.11
Nodes (4): Location, SafeArea, LocationListener, SafeMath

### Community 57 - "Open"
Cohesion: 0.15
Nodes (13): Open, AskMedicines, Checkin, Evening, Fall, Family, FamilyGeneric, Heat (+5 more)

### Community 58 - "Components.kt"
Cohesion: 0.07
Nodes (42): Stroke, BottomBar(), CardSurface(), ConsentCard(), DoctorCard(), InfoChip(), MedicineCard(), SlotsRow() (+34 more)

### Community 59 - "WakeReq"
Cohesion: 0.21
Nodes (9): WakeReady, WakeReq, Autostart, Battery, Exact, FullScreen, Mic, Notifications (+1 more)

### Community 61 - "Runner.kt"
Cohesion: 0.25
Nodes (4): CallResult, Called, Dialer, Failed

### Community 62 - "LlmStore"
Cohesion: 0.14
Nodes (6): LlmStore, Escalation, AgentCall, AgentNotConfiguredException, SarvamVoiceAgent, VoiceAgent

### Community 64 - "GNode"
Cohesion: 0.13
Nodes (6): GEdge, GNode, GraphDao, GraphRank, GraphText, MemoryGraph

### Community 67 - ".addMemory"
Cohesion: 0.36
Nodes (3): Fact, Facts, FactsResult

### Community 69 - "Hub"
Cohesion: 0.11
Nodes (18): Hub, Access, Alarm, Battery, Call, Cam, Contacts, Dnd (+10 more)

### Community 70 - "Form"
Cohesion: 0.14
Nodes (8): Slots, TaskType, Intake, Medicine, Reminder, Symptom, ToolIndex, Entry

### Community 72 - ".run"
Cohesion: 0.06
Nodes (12): Runner, Countdown, Out, Journal, Phone, Res, Failed, Missing (+4 more)

### Community 82 - "Form"
Cohesion: 0.27
Nodes (5): Form, FormStack, Step, Ask, Done

### Community 83 - "Kit.kt"
Cohesion: 0.14
Nodes (18): agoText(), TabFrame(), agoLabel(), agoMs(), FamilyHomeScreen(), Look, Segmented(), HealthMedicineCard() (+10 more)

### Community 85 - ".pollFamily"
Cohesion: 0.18
Nodes (4): Monitor, WakeAudio, RoutineStore, WakeStore

### Community 86 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, Emergency, Primary, Secondary, Success

### Community 91 - "LlmToolsTest.kt"
Cohesion: 0.09
Nodes (8): ChatApi, History, LlmParse, SentenceSplitter, EpState, Done, Timeout, Waiting

### Community 92 - "RecPhase"
Cohesion: 0.50
Nodes (4): RecPhase, Idle, Ready, Recording

### Community 94 - "Settings.kt"
Cohesion: 0.07
Nodes (59): Snap, MainViewModel, AppNav(), AuditScreen(), CaregiverHomeScreen(), CaregiverSetupScreen(), shortTime(), VoiceMessageCard() (+51 more)

### Community 96 - "Motion.kt"
Cohesion: 0.05
Nodes (6): OrbState, Idle, Listening, Speaking, Thinking, SimhaOrb()

### Community 102 - "VoiceIssue"
Cohesion: 0.50
Nodes (4): VoiceIssue, LangMissing, None, Unavailable

### Community 104 - "NodeType"
Cohesion: 0.20
Nodes (10): NodeType, Allergy, Concern, Condition, Event, Fact, Medicine, Person (+2 more)

### Community 106 - "JsonArray"
Cohesion: 0.32
Nodes (3): ChatApi, ChatApi, ChatApi

### Community 115 - ".run"
Cohesion: 0.12
Nodes (6): Agent, HelperText, Msg, Speakable, FakeHostForHelper, RobustTest

### Community 120 - "ChipTone"
Cohesion: 0.50
Nodes (4): ChipTone, Neutral, Ok, Warm

### Community 121 - "ServiceLocator"
Cohesion: 0.11
Nodes (5): Emergency, Remote, ServiceLocator, SimhaApp, Recorder

### Community 127 - "Palettes.kt"
Cohesion: 0.67
Nodes (3): Hue, hueOf(), simhaColors()

### Community 130 - "SarvamHealthTest.kt"
Cohesion: 0.14
Nodes (4): HealthMemory, Endpointer, Wav, SarvamHealthTest

### Community 138 - ".run"
Cohesion: 0.38
Nodes (3): RefillStore, Offer, RefillWatch

### Community 141 - "Medicine"
Cohesion: 0.42
Nodes (6): StockFlow, St, AskCount, AskName, Confirm, Medicine

### Community 142 - "TextTools.kt"
Cohesion: 0.20
Nodes (5): StreamAcc, CallAcc, ToolCall, Compat, TextTools

### Community 149 - "Offer"
Cohesion: 0.18
Nodes (7): Offer, Awake, Heat, Lonely, Out, Sleep, OffersTest

### Community 165 - "App.kt"
Cohesion: 0.06
Nodes (7): SimhaRoot(), tabSwitch(), Layout, ProvideLayout(), rememberLayout(), normPhone(), Promise()

### Community 171 - "TalkViewModel.kt"
Cohesion: 0.12
Nodes (10): AllergyCatch, RecentTalk, TalkEvent, Done, OpenEmergency, TalkMode, Idle, Listening (+2 more)

### Community 202 - "Voice.kt"
Cohesion: 0.10
Nodes (6): RecognitionListener, VoiceFail, VoiceKind, Failed, NoSpeech, Unavailable

## Knowledge Gaps
- **171 isolated node(s):** `Checkin`, `Medicine`, `Morning`, `Evening`, `Fall` (+166 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **129 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `jo()` connect `jo` to `ContactInfo`, `TalkViewModel`, `Actions`, `jo`, `.run`, `Wake.kt`, `Medicine`, `GuardianRepo`, `FallMachine`, `Models.kt`, `.execute`, `Onboarding.kt`, `CareEngine`, `Reviewer.kt`, `Monitor.kt`, `TalkViewModel.kt`, `Work`, `MainViewModel.kt`, `SafeArea.kt`, `Runner.kt`, `LlmStore`, `.addMemory`, `.pollFamily`, `Db.kt`, `Settings.kt`, `ServiceLocator`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Are the 26 inferred relationships involving `jo()` (e.g. with `.addMemory()` and `.deleteMedicine()`) actually correct?**
  _`jo()` has 26 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Checkin`, `Medicine`, `Morning` to the rest of the system?**
  _171 weakly-connected nodes found - possible missing edges._
- **Should `ContactInfo` be split into smaller, more focused modules?**
  _Cohesion score 0.13043478260869565 - nodes in this community are weakly interconnected._
- **Why does `Medicine` connect `Medicine` to `Onboarding.kt`, `CareEngine`, `.run`, `Monitor.kt`, `TalkViewModel.kt`, `GuardianRepo`, `parseTime`, `MainViewModel.kt`, `.execute`, `zoneid`, `Models.kt`, `Refill`, `Runner.kt`, `Settings.kt`, `Situation`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `TalkViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.14714714714714713 - nodes in this community are weakly interconnected._
- **Why does `ServiceLocator` connect `ServiceLocator` to `Voice.kt`, `CareEngine`, `.run`, `Reviewer.kt`, `.run`, `jo`, `Medicine`, `GuardianRepo`, `Db.kt`, `jo`, `Work`, `LlmConfig`, `Refill`, `Runner.kt`, `LlmStore`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._