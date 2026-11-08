# SmartCity360

**A smart-city management web application built to demonstrate five object-oriented design patterns in Java EE.**

![Java](https://img.shields.io/badge/Java-17-orange)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10%20(Servlet%206%20%2F%20JSP)-blue)
![Tomcat](https://img.shields.io/badge/Tomcat-10.1.x-yellow)
![Build](https://img.shields.io/badge/build-Maven-red)
![Storage](https://img.shields.io/badge/storage-in--memory-lightgrey)

SmartCity360 is a fictional platform from "UrbanTech Solutions" that manages city infrastructure: energy meters,
city zones, citizen complaints, streetlights and city policies. Each module solves a realistic problem
with **exactly one** design pattern, and each page of the web UI is built to make that pattern *visible*
(layer outputs, parse trees, escalation trails, memory comparisons) rather than just working behind the scenes.

> Built as coursework for an *Object-Oriented Design Patterns (Java)* module. The goal is clear, well-justified
> pattern usage, not production hardening. See [Limitations](#limitations-and-honest-notes).

---

## Table of contents

1. [The five modules at a glance](#the-five-modules-at-a-glance)
2. [Getting started](#getting-started)
3. [Architecture](#architecture)
4. [Module A: Decorator, energy data streams](#module-a-decorator--energy-data-streams)
5. [Module B: Composite, smart zones](#module-b-composite--smart-zones)
6. [Module C: Chain of Responsibility, complaints](#module-c-chain-of-responsibility--complaints)
7. [Module D: Flyweight, streetlights](#module-d-flyweight--streetlights)
8. [Module E: Interpreter, city policies](#module-e-interpreter--city-policies)
9. [Design principles and compound patterns](#design-principles-and-compound-patterns)
10. [Patterns considered but not used](#patterns-considered-but-not-used)
11. [Manual test script](#manual-test-script)
12. [Limitations and honest notes](#limitations-and-honest-notes)
13. [Roadmap](#roadmap)

<!--
SCREENSHOTS: after you capture them, save PNGs in docs/screenshots/ and uncomment this block.

## Screenshots

| Dashboard | Energy streams (Decorator) |
|---|---|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Energy](docs/screenshots/energy.png) |

| Zones (Composite) | Complaints (Chain) |
|---|---|
| ![Zones](docs/screenshots/zones.png) | ![Complaints](docs/screenshots/complaints.png) |

| Streetlights (Flyweight) | Policies (Interpreter) |
|---|---|
| ![Streetlights](docs/screenshots/streetlights.png) | ![Policies](docs/screenshots/policies.png) |
-->

---

## The five modules at a glance

| Module | City problem | Pattern | Key idea | Page |
|---|---|---|---|---|
| **A** | Energy meter data must gain encryption, authentication and compression without changing the core logic | **Decorator** | Wrap the stream in stackable layers | `/energy` |
| **B** | City, district, street and building must all accept the same commands (shut down power, report usage) | **Composite** | Treat single objects and groups uniformly | `/zones` |
| **C** | A complaint escalates from local staff to supervisor to city manager depending on severity | **Chain of Responsibility** | Pass the request along until a handler accepts it | `/complaints` |
| **D** | Tens of thousands of streetlights share identical configuration, so memory must be minimised | **Flyweight** | Share the common (intrinsic) state | `/streetlights` |
| **E** | Operational rules (noise limits, parking hours) are written in a mini-language and change at runtime | **Interpreter** | Represent the grammar as classes and evaluate a tree | `/policies` |

### Why not just use simpler code?

| Module | Tempting alternative | Why the pattern wins |
|---|---|---|
| A | A subclass per combination (`EncryptedCompressedStream`, ...) | 3 optional layers means 2³ = 8 combinations, which is 8 subclasses. Decorators need 3 classes for every combination. |
| B | `if (node instanceof Building) ... else loop over children` everywhere | The client would need type checks in every command. Composite puts the recursion in one place. |
| C | One big `if (severity <= 3) ... else if (...)` method | Adding a level means editing that method. A chain is rebuilt from configuration with no code change. |
| D | One object per light holding all its own data | Duplicated configuration scales memory linearly with a large constant (see [benchmark](#benchmark-sample-run)). |
| E | Hard-coded Java `if` statements per policy | Every rule change needs a recompile and redeploy. A parsed DSL can be edited while running. |

---

## Getting started

### Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 or newer | Developed and compiled with 17+ language features (records, pattern-matching `instanceof`, switch expressions) |
| Apache Tomcat | **10.1.x** | Must be 10 or newer. The app uses the `jakarta.*` namespace, **not** `javax.*`. |
| Maven | 3.8+ | Bundled with IntelliJ IDEA |
| IDE (optional) | IntelliJ IDEA | Ultimate has built-in Tomcat support. On Community Edition use the *Smart Tomcat* plugin. |

### Option 1: Run from IntelliJ IDEA

1. Clone the repository and open the folder with **File > Open**. Let Maven import the dependencies.
   ```bash
   git clone https://github.com/cusaldmsr/smartcity360.git
   ```
2. **Run > Edit Configurations > + > Tomcat Server > Local**, and select your Tomcat 10.1.x installation.
3. On the **Deployment** tab click **+ > Artifact > smartcity360:war exploded**.
4. Set **Application context** to `/smartcity360` (otherwise IntelliJ uses `/smartcity360_war_exploded`).
5. Click **Run** and open <http://localhost:8080/smartcity360/>.

### Option 2: Build a WAR and deploy manually

```bash
mvn clean package
cp target/smartcity360.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"          # Windows: bin\startup.bat
```

Then open <http://localhost:8080/smartcity360/>.

### Pages

| URL | Module |
|---|---|
| `/smartcity360/` | Dashboard with a card per module |
| `/smartcity360/energy` | A: Decorator |
| `/smartcity360/zones` | B: Composite |
| `/smartcity360/complaints` | C: Chain of Responsibility |
| `/smartcity360/streetlights` | D: Flyweight |
| `/smartcity360/policies` | E: Interpreter |

### Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `404` for every page, or `ClassNotFoundException: javax.servlet...` | You are on Tomcat 9. Use **Tomcat 10.1.x**. |
| `404` only on the pages | Wrong context path. Check the Deployment tab (see step 4 above). |
| A JSP error that mentions a tag library prefix | The page and `header.jspf` are out of sync, so replace the whole project rather than single files. |
| You edited a JSP and nothing changed | Stale deployment. Use **Run > Update application > Update classes and resources**, or restart Tomcat. |
| Streetlights page says "baseline skipped" | The comparison ran out of heap. Use fewer lights, or add `-Xmx1g` under the Tomcat run configuration's **VM options**. |
| Everything resets after a restart | Expected: all data is in memory (see [Limitations](#limitations-and-honest-notes)). |

---

## Architecture

The app follows a simple **MVC** layout. JSP pages are views, servlets are controllers, services hold the in-memory
state, and the pattern classes are the model.

```mermaid
flowchart LR
    Browser -- "HTTP request" --> Servlet["Servlet (Controller)"]
    Servlet --> Service["Service (in-memory state)"]
    Service --> Patterns["Pattern classes (Model)"]
    Servlet -- "forward / redirect" --> JSP["JSP + JSTL (View)"]
    JSP -- "HTML" --> Browser
```

### Project structure

```
smartcity360/
 ├── pom.xml
 ├── README.md
 ├── docs/uml/                          PlantUML sources for the report
 │    ├── composite.puml
 │    ├── chain.puml
 │    ├── flyweight.puml
 │    └── interpreter.puml
 └── src/main/
      ├── java/com/urbantech/smartcity360/
      │    ├── decorator/               Module A: DataStream, StreamDecorator, 3 concrete decorators
      │    ├── composite/               Module B: CityComponent, Zone, Building, ZoneType, PowerStatus
      │    ├── chain/                   Module C: ComplaintHandler + 3 handlers, Complaint, Severity
      │    ├── flyweight/               Module D: StreetLightType, Factory, StreetLight, NaiveStreetLight
      │    ├── interpreter/             Module E: Expression tree, Tokenizer, RuleParser, Context
      │    ├── service/                 One service per module (holds state, builds pattern objects)
      │    └── servlet/                 One servlet per module (controller)
      └── webapp/
           ├── index.jsp                Dashboard
           ├── energy.jsp  zones.jsp  complaints.jsp  streetlights.jsp  policies.jsp
           └── WEB-INF/jspf/            Shared header (navbar) and footer
```

### Request flow conventions

- **GET** renders a page. **POST** performs an action.
- State-changing POSTs use **Post/Redirect/Get** with a one-time *flash message* stored in the session, so refreshing
  the page never repeats an action. (The Decorator and Interpreter *evaluate* actions deliberately show their result
  directly, because the result belongs to the exact input just submitted.)
- All user text is output through `<c:out>` to prevent HTML injection.
- Services validate input and throw `IllegalArgumentException` with a readable message, which the servlet turns into a red alert.

---

## Module A: Decorator, energy data streams

### Scenario
Energy meter data must be protected with **encryption**, **authentication** and **compression**. These layers must be
addable *without altering the core logic*, and in any combination.

### Pattern roles

| Role | Class |
|---|---|
| Component | `DataStream` |
| Concrete component | `EnergyMeterStream` (core logic, never modified) |
| Decorator base | `StreamDecorator` |
| Concrete decorators | `CompressionDecorator`, `EncryptionDecorator`, `AuthenticationDecorator` |

```mermaid
classDiagram
    class DataStream {
        <<interface>>
        +process(data) String
        +describe() String
    }
    class EnergyMeterStream {
        -meterId String
    }
    class StreamDecorator {
        <<abstract>>
        #wrapped DataStream
        +process(data) String
        #apply(input) String
        +layerName() String
    }
    class CompressionDecorator
    class EncryptionDecorator
    class AuthenticationDecorator

    DataStream <|.. EnergyMeterStream
    DataStream <|.. StreamDecorator
    StreamDecorator <|-- CompressionDecorator
    StreamDecorator <|-- EncryptionDecorator
    StreamDecorator <|-- AuthenticationDecorator
    StreamDecorator o-- DataStream : wraps
```

### How it works

`StreamDecorator.process()` always processes the wrapped stream first, then applies its own layer. The chain is built at
runtime from the checkboxes in the UI:

```java
DataStream stream = new EnergyMeterStream(meterId);          // core, untouched
if (compress)     stream = new CompressionDecorator(stream);
if (encrypt)      stream = new EncryptionDecorator(stream);
if (authenticate) stream = new AuthenticationDecorator(stream);
String output = stream.process(reading);
```

The three layers are real implementations, not placeholders:

| Layer | Implementation |
|---|---|
| Compression | GZIP, Base64-encoded so it stays text: `GZ[...]` |
| Encryption | AES-256-GCM with a random IV per message: `ENC[...]` |
| Authentication | HMAC-SHA256 signature appended: `\|SIG[...]` |

The layer order is fixed as compress, then encrypt, then sign. Order matters: compressing *after* encryption achieves
almost nothing because ciphertext looks random.

### Try it
1. Open `/energy`, enter a reading, tick all three boxes and press **Process stream**.
2. The table shows the output after each layer and its length, plus the chain `EnergyMeterStream -> Compression -> Encryption -> Authentication`.
3. Tick only Compression with a short reading: the output gets *longer*, because GZIP and Base64 overhead outweigh the saving on tiny payloads.

### Trade-offs
- **Benefits:** open for extension (a new `LoggingDecorator` is one class plus one `if`), no subclass explosion, each layer is reusable on any `DataStream`.
- **Costs:** many small classes, the wrapping order is easy to get wrong, and debugging through a wrapper stack is harder.

---

## Module B: Composite, smart zones

### Scenario
Zones form a hierarchy (**city, district, street, building**). Commands such as *shut down power* or *report usage* must
work uniformly at any level.

### Pattern roles

| Role | Class |
|---|---|
| Component | `CityComponent` |
| Leaf | `Building` |
| Composite | `Zone` (used for City, District and Street) |

```mermaid
classDiagram
    class CityComponent {
        <<interface>>
        +getId() String
        +getName() String
        +shutdownPower()
        +restorePower()
        +reportUsage() double
        +countBuildings() int
        +getPowerStatus() PowerStatus
    }
    class Building {
        -usageKwh double
        -powered boolean
    }
    class Zone {
        -type ZoneType
        -children List
        +add(child)
        +remove(childId) boolean
    }
    CityComponent <|.. Building
    CityComponent <|.. Zone
    Zone o-- CityComponent : children 0..*
```

### How it works

`Zone` forwards each call to its children, so the recursion lives in one place:

```java
public void shutdownPower() { children.forEach(CityComponent::shutdownPower); }
public double reportUsage() { return children.stream().mapToDouble(CityComponent::reportUsage).sum(); }
```

`ZoneService` looks a node up by id and calls the command without checking what kind of node it is.

Design details worth noting:
- **Safe composite:** `add()` and `remove()` exist only on `Zone`, so a `Building` never has to throw "not supported" exceptions.
- **Enforced hierarchy:** `ZoneType.childType()` makes sure a city only contains districts, a district only streets, and a street only buildings.
- **Power status** is derived, not stored: a zone is `ON`, `OFF`, `PARTIAL` (mixed children) or `EMPTY`.
- JSP cannot recurse easily, so `ZoneService.rows()` flattens the tree in pre-order with a depth value used for indentation.

### Try it
1. Open `/zones`. The sample data is *Metro City* with 2 districts, 3 streets and 5 buildings.
2. Press **Report** on the city to see the total usage.
3. Press **Shutdown** on one street: that street goes `OFF`, its district and the city become `PARTIAL`, and usage drops.
4. Press **Shutdown** on the city, then **Restore** on one district.
5. Under **Grow the city**, add a building. Totals update with no change to any class.

### Trade-offs
- **Benefits:** uniform commands at every level, easy to grow, no type checks in client code.
- **Costs:** the common interface can be too general, and every report walks the whole subtree (caching totals would help at very large scale).

---

## Module C: Chain of Responsibility, complaints

### Scenario
A resident's complaint is escalated from **local staff** to **supervisors** to **city managers** depending on severity,
and the sender must not need to know who handles it.

### Pattern roles

| Role | Class |
|---|---|
| Handler | `ComplaintHandler` (holds `next`, final `handle()`) |
| Concrete handlers | `LocalStaffHandler` (severity 1-3), `SupervisorHandler` (4-7), `CityManagerHandler` (8-10) |
| Request | `Complaint` (carries its own escalation trail) |
| Client | `ComplaintService` |

```mermaid
classDiagram
    class ComplaintHandler {
        <<abstract>>
        -next ComplaintHandler
        +setNext(next) ComplaintHandler
        +handle(c) void
        #canHandle(c) boolean
        +maxSeverity() int
    }
    class LocalStaffHandler
    class SupervisorHandler
    class CityManagerHandler
    class Complaint {
        -severity int
        -status ComplaintStatus
        -trail List
    }
    ComplaintHandler <|-- LocalStaffHandler
    ComplaintHandler <|-- SupervisorHandler
    ComplaintHandler <|-- CityManagerHandler
    ComplaintHandler --> ComplaintHandler : next
    ComplaintHandler ..> Complaint : handles
```

```mermaid
sequenceDiagram
    participant S as ComplaintService
    participant L as LocalStaffHandler
    participant V as SupervisorHandler
    participant M as CityManagerHandler
    S->>L: handle(complaint, severity 9)
    L-->>L: 9 > 3, log ESCALATED
    L->>V: handle(complaint)
    V-->>V: 9 > 7, log ESCALATED
    V->>M: handle(complaint)
    M-->>M: 9 is within limit 10, log RESOLVED
```

### How it works

```java
public final void handle(Complaint c) {
    if (canHandle(c))        { c.addTrail(roleName(), "RESOLVED", resolution(c)); c.markResolved(roleName()); }
    else if (next != null)   { c.addTrail(roleName(), "ESCALATED", "..."); next.handle(c); }
    else                     { c.addTrail(roleName(), "UNHANDLED", "..."); c.markUnhandled(); }
}
```

- The service touches the chain in **one line** (`head.handle(c)`) and never says who should deal with the complaint.
- The **escalation path is data**: `ComplaintService.buildChain()` assembles handlers from the current configuration, so the path can change at runtime.
- Severity limits are named constants in `Severity`, not magic numbers.
- Every step is recorded in the complaint's **trail**, which gives full traceability.

### Try it
1. Open `/complaints` and submit complaints with severity **2**, **5** and **9**. Expand *Escalation trail* on each: they finish at Local Staff, Supervisor and City Manager respectively.
2. Untick **City Manager**, press **Apply**, and submit severity **9**. It ends as `UNHANDLED`, which demonstrates the main drawback of the pattern.
3. Untick **Local Staff** and submit severity **1**. The Supervisor resolves it, because the chain was rebuilt at runtime.

### Trade-offs
- **Benefits:** decoupled sender and receiver, flexible and reorderable path, easy to add a level, auditable trail.
- **Costs:** no guarantee a request is handled, harder to debug than a single method, a long chain adds latency, and a wrong order silently changes behaviour.

---

## Module D: Flyweight, streetlights

### Scenario
The city runs thousands of streetlights with identical configuration but different locations, and memory use must be
minimised.

### Pattern roles

| Role | Class | Holds |
|---|---|---|
| Flyweight | `StreetLightType` | **Intrinsic (shared, immutable):** model, wattage, bulb type, schedule, a 512-byte firmware profile |
| Flyweight factory | `StreetLightTypeFactory` | A cache so equal configurations share one object |
| Context | `StreetLight` | **Extrinsic (unique):** id, latitude, longitude, on/off, plus a reference to its type |
| Baseline (no pattern) | `NaiveStreetLight` | Same data, with a private copy of everything, used only to measure the saving |

```mermaid
classDiagram
    class StreetLightType {
        -model String
        -wattage int
        -bulbType String
        -schedule String
        -firmwareProfile bytes
    }
    class StreetLightTypeFactory {
        -cache Map
        +get(model, wattage, bulbType, schedule) StreetLightType
        +typeCount() int
    }
    class StreetLight {
        -id int
        -latitude double
        -longitude double
        -on boolean
    }
    class NaiveStreetLight
    StreetLightTypeFactory o-- StreetLightType : caches
    StreetLight --> StreetLightType : shares
```

> The 512-byte firmware profile is a **simulated** heavy shared configuration, added so the memory difference is clearly
> measurable. It is not real device data.

### How it works
The service asks the factory for a type for every light it creates. The factory returns a cached object, so
10,000 lights point to only **4** type objects. The page can also build the same fleet *without* the pattern and
compare memory and creation time.

Design note: the classic Flyweight receives extrinsic state as method arguments. Here a context object
(`StreetLight`) stores it and references the flyweight, which suits lights that must persist and switch on or off individually.

### Benchmark (sample run)

Measured with `Runtime.totalMemory() - freeMemory()` after `System.gc()`. One run on JDK 21; **your numbers will
differ** and vary between runs, so repeat a few times and quote typical values.

| Lights | StreetLight objects | Type objects | With Flyweight | Without | Saved |
|---|---|---|---|---|---|
| 10,000 | 10,000 | 4 | 0.42 MB | 6.29 MB | 93.3% |
| 50,000 | 50,000 | 4 | 2.10 MB | 31.47 MB | 93.3% |
| 100,000 | 100,000 | 4 | 4.20 MB | 62.94 MB | 93.3% |

That is roughly **44 bytes per light versus 660**. The factory cache hit rate was above 99.9%, so lookups are cheap.
Creation *time* was not consistently better with Flyweight in these runs, so the benefit here is memory, not speed.
The very first small run after startup is distorted by JVM warm-up, so use 10k or more for analysis.

### Try it
1. Open `/streetlights`, press **10k** then **Generate** (keep *Compare without Flyweight* ticked).
2. Compare the object counts and the green and red memory bars.
3. Repeat with 50k and 100k.
4. Look at the *Shared flyweights* table, then press **All ON** and watch the lit counter.

### Trade-offs
- **Benefits:** a large, near-constant per-object saving, less garbage-collection pressure, linear growth with a much smaller slope.
- **Costs:** added complexity, a factory lookup on every creation, the intrinsic state must stay immutable (a change would affect every light sharing it), and the intrinsic/extrinsic split can hurt readability.

---

## Module E: Interpreter, city policies

### Scenario
City rules (noise limits, parking hours) are written in a small language that the system must parse and evaluate
dynamically. A rule that evaluates to **TRUE means a violation**.

### The policy language

```
rule       := orExpr
orExpr     := andExpr ( OR andExpr )*
andExpr    := notExpr ( AND notExpr )*
notExpr    := NOT notExpr | primary
primary    := ( orExpr ) | comparison
comparison := variable op value
op         := >  >=  <  <=  ==  !=
value      := number | WORD | "text"
```

Precedence is `NOT`, then `AND`, then `OR`. Text comparison ignores case, keywords are case-insensitive, and variable
names are case-insensitive.

Examples:

```
noise > 70 AND (time >= 22 OR time < 6)
parkingHours > 2 AND zone == RESIDENTIAL
crowd > 500 AND permit != YES
aqi > 150 OR (aqi > 100 AND sensitiveZone == YES)
```

### Pattern roles

| Role | Classes |
|---|---|
| Abstract expression | `Expression` (`interpret(Context)`) |
| Terminal expressions | `GreaterThanExpression`, `GreaterOrEqualExpression`, `LessThanExpression`, `LessOrEqualExpression`, `EqualsExpression`, `NotEqualsExpression` (via `ComparisonExpression`) |
| Non-terminal expressions | `AndExpression`, `OrExpression`, `NotExpression` |
| Context | `Context` (variable values such as `noise=75`) |
| Client / parser | `Tokenizer` and `RuleParser` (recursive descent) |

> In the classic pattern variables and literals are the terminals. Here a comparison such as `noise > 70` is the leaf,
> because it has no sub-expressions.

```mermaid
classDiagram
    class Expression {
        <<interface>>
        +interpret(context) boolean
        +toTree(depth) String
    }
    class ComparisonExpression {
        <<abstract>>
        #variable String
        #literalText String
        #literalNumber Double
    }
    class GreaterThanExpression
    class GreaterOrEqualExpression
    class LessThanExpression
    class LessOrEqualExpression
    class EqualsExpression
    class NotEqualsExpression
    class AndExpression {
        -left Expression
        -right Expression
    }
    class OrExpression {
        -left Expression
        -right Expression
    }
    class NotExpression {
        -inner Expression
    }
    class Context {
        -variables Map
        +get(name) Object
    }
    class RuleParser {
        +parse(text) Expression
    }

    Expression <|.. ComparisonExpression
    Expression <|.. AndExpression
    Expression <|.. OrExpression
    Expression <|.. NotExpression
    ComparisonExpression <|-- GreaterThanExpression
    ComparisonExpression <|-- GreaterOrEqualExpression
    ComparisonExpression <|-- LessThanExpression
    ComparisonExpression <|-- LessOrEqualExpression
    ComparisonExpression <|-- EqualsExpression
    ComparisonExpression <|-- NotEqualsExpression
    AndExpression o--> Expression
    OrExpression o--> Expression
    NotExpression o--> Expression
    Expression ..> Context : reads
    RuleParser ..> Expression : builds
```

### How it works

```mermaid
flowchart LR
    T["Rule text"] --> K["Tokenizer"]
    K --> P["RuleParser (recursive descent)"]
    P --> E["Expression tree"]
    C["Context (noise=75, time=23)"] --> I["interpret()"]
    E --> I
    I --> R["true / false"]
```

`RuleParser` has one method per grammar rule (`orExpr`, `andExpr`, `notExpr`, `primary`, `comparison`), so the code
mirrors the grammar. `AND` and `OR` short-circuit, so a missing variable on the right is not an error when the left side
already decides the result.

Errors are reported precisely and never crash the page:
- **Syntax errors** show the position and a caret under the problem, for example `noise = 70` reports "Use '==' to compare values".
- **Evaluation errors** explain the cause: a missing variable, a non-numeric value, or `>` used on text.

Saved policies are parsed **when saved**. A broken rule is rejected and leaves the stored rules unchanged, while a valid
one is **active immediately, with no restart or redeploy**.

### Try it
1. Open `/policies`. Press **Evaluate this rule** with the default rule and `noise=75, time=23`: **TRUE (violation)**, with the parse tree shown.
2. Change to `time=14`: **FALSE**.
3. Break the rule (`noise >` or `noise = 70`) to see the caret error message.
4. Press **Check all saved policies**: each policy is `VIOLATION`, `COMPLIANT` or `SKIPPED` (when inputs are missing).
5. Use **Load** on a saved policy to fill the playground, or **Add or update a policy** to change a rule live.

### Trade-offs
- **Benefits:** rules are editable text, a new operator is one class plus one parser `case`, and the tree is easy to inspect and print.
- **Costs:** the number of classes grows with the grammar, the recursive evaluation is slow for very large rule sets, and this approach does not scale to big languages (a parser generator such as ANTLR would be the next step).

---

## Design principles and compound patterns

| Principle | Where it shows |
|---|---|
| **Open/Closed** | New decorator, handler, zone type or operator means adding a class, not editing existing logic. |
| **Single Responsibility** | Controllers handle HTTP, services hold state and validation, pattern classes hold behaviour. |
| **Liskov / polymorphism** | Clients call `DataStream`, `CityComponent`, `ComplaintHandler` and `Expression` without knowing the concrete type. |
| **Composition over inheritance** | Decorator, Composite and the Flyweight reference all rely on composition. |
| **Immutability** | Flyweights (`StreetLightType`) and most data holders are immutable by design. |

**Compound pattern awareness**
- **MVC** is itself a compound pattern (conceptually Observer, Strategy and Composite working together), and this app is organised as MVC.
- **Template Method inside patterns:** `StreamDecorator.process()` and `ComplaintHandler.handle()` are `final`, with small overridable hooks (`apply`, `canHandle`, `resolution`).
- **Post/Redirect/Get with flash messages** is used for every state-changing form.

**Anti-patterns deliberately avoided**
- *Magic numbers:* severity limits live in `Severity` constants.
- *God class / fat servlet:* servlets only translate HTTP to service calls.
- *Spaghetti conditionals:* replaced by polymorphism (chain, composite and expression tree).
- *Copy-paste duplication:* the Flyweight module exists to show what duplication costs.

---

## Patterns considered but not used

The assignment asks for exactly one pattern per module, so the following were left out on purpose. Each is a natural extension:

| Pattern | Possible use |
|---|---|
| **Memento** | Undo a *shutdown power* command in the zone tree. |
| **Visitor** | Generate usage or maintenance reports over the zone tree without changing `CityComponent`. |
| **Builder** | Construct `Complaint` objects with optional fields. |
| **Prototype** | Clone a zone template when adding a new district. |
| **Mediator** | Coordinate devices that should react to each other (for example a power cut turning off lights). |
| **Bridge** | Separate "alert type" from "delivery channel" (SMS, email) for notifications. |

---

## Manual test script

A quick end-to-end check after deployment:

| # | Page | Action | Expected |
|---|---|---|---|
| 1 | `/energy` | Tick all three layers, process `1523.75` | 4 rows (core, compression, encryption, authentication); the last output ends with `\|SIG[...]` |
| 2 | `/zones` | Shutdown *Main Street* | Street `OFF`, its district and the city `PARTIAL`, city usage drops |
| 3 | `/zones` | Add a building under a street | It appears in the tree and the totals rise |
| 4 | `/complaints` | Submit severity 2 / 5 / 9 | Resolved by Local Staff / Supervisor / City Manager |
| 5 | `/complaints` | Untick City Manager, submit severity 9 | `UNHANDLED`, with a trail ending at the Supervisor |
| 6 | `/streetlights` | Generate 10,000 lights with comparison | 10,000 lights, 4 type objects, large memory saving |
| 7 | `/policies` | Evaluate the default rule with `noise=75, time=23` | `TRUE: violation` and a parse tree |
| 8 | `/policies` | Evaluate `noise = 70` | Syntax error with a caret at position 7 |
| 9 | `/policies` | Save a rule with a typo | Rejected with a message, saved rules unchanged |

---

## Limitations and honest notes

- **In-memory storage only.** All state is held in service singletons and is lost on restart. This keeps the focus on the patterns, not persistence.
- **Shared global state.** Services are singletons shared by all browser sessions. That is convenient for a demo but would need real per-user or per-tenant design in production, and it is a known trade-off of the Singleton approach.
- **Demo-grade security.** The AES and HMAC keys in `EncryptionDecorator` and `AuthenticationDecorator` are hard-coded. A real system needs a key store or secrets manager. There is no login or authorisation.
- **Benchmark noise.** Memory figures rely on `System.gc()`, which is only a hint to the JVM. Treat them as indicative.
- **Simulated data.** Zone usage, the firmware profile and the sample policies are invented for demonstration.
- **No automated test suite yet.** Behaviour was verified through scripted checks and the manual test script above (see Roadmap).
- **Rule time model.** The policy language treats time as a decimal number of hours (23 = 11 pm), and has no date or time-zone support.

## Roadmap

- [ ] Add JUnit 5 tests for each pattern (decorator order, composite totals, chain escalation, flyweight sharing, parser errors)
- [ ] Persist data with JPA and a database instead of in-memory services
- [ ] Add Memento-based undo for zone commands and a Visitor-based report generator
- [ ] Add authentication and role-based access (a natural fit for the complaint handlers)
- [ ] Move keys to configuration or a secrets store
- [ ] Add a CI workflow (GitHub Actions) running `mvn verify`

---

## Contributing and licence

This is an educational project. Issues and suggestions are welcome. 
