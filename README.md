# Universal Unit Converter

A desktop unit converter built with **Java 21**, **JavaFX**, and **Maven** as a
Software Engineering course project. The focus of the project is applying
**SOLID principles** and **design patterns** in a small but complete
application, rather than conversion logic alone.

## Overview

The application converts values between units in five categories:

| Category | Units |
|---|---|
| Length | Meter, Kilometer, Centimeter, Millimeter, Mile, Foot |
| Weight | Gram, Kilogram, Milligram, Pound, Ounce |
| Temperature | Celsius, Fahrenheit, Kelvin |
| Time | Second, Minute, Hour, Day |
| Data Storage | Byte, Kilobyte, Megabyte, Gigabyte, Terabyte |

The JavaFX interface provides a sidebar for choosing a category, an amount
field, "from" and "to" unit pickers, a swap button, and a live result panel.
Conversion runs as the user types or changes a unit — there is no separate
"convert" button to press. Invalid input (non-numeric text, non-finite values,
or a Kelvin value below zero) is reported in the status area instead of
crashing the application, and results are formatted to at most six decimal
places.

Linear categories (Length, Weight, Time, Data Storage) convert through a
base-unit factor table: `value × factor(from) ÷ factor(to)`. Temperature is
not linear, so it has its own converter that goes through Celsius using the
standard offset formulas.

## How a conversion flows

```text
ConverterApp (JavaFX UI)
    │  calls convert(category, value, from, to)
    ▼
ConversionManager (Singleton) ── validates input, formats the result,
    │                            then notifies observers
    │  asks for a converter
    ▼
ConverterFactory (Factory)
    │  builds:  Proxy( Adapter( core converter ) )
    ▼
ConverterProxy (Proxy) ── checks both units are valid, then delegates
    ▼
ConverterAdapter (Adapter) ── exposes the core converter as UnitConverter
    ▼
CategoryConverters ── LinearConverter (factor table) or TemperatureConverter
    │
    ▼
ConversionResult ── delivered back to the UI through the Observer callback
```

## Design Patterns

Five patterns are applied, each in its own package under
`src/main/java/com/universalconverter/patterns/`.

### 1. Singleton — `patterns/singleton/ConversionManager.java`

`ConversionManager` has a private constructor and a single static instance
returned by `getInstance()`. The whole application shares one conversion
service, so the observer list and the factory are consistent everywhere and
the UI never has to pass a manager object around. It coordinates a conversion:
parsing and validating the raw input, asking the factory for a converter,
formatting the result, and notifying observers.

### 2. Factory — `patterns/factory/ConverterFactory.java`

`ConverterFactory.create(category)` centralises object creation. Callers ask
for a category by name and receive a ready-to-use `UnitConverter`; they never
call constructors or know which concrete class they got. The factory assembles
the full chain `new ConverterProxy(new ConverterAdapter(CategoryConverters.create(category)))`,
so the wrapping order is defined in exactly one place. `CategoryConverters`
acts as the factory for the core converters themselves, choosing between the
factor-based `LinearConverter` and the formula-based `TemperatureConverter`.

### 3. Adapter — `patterns/adapter/ConverterAdapter.java`

`ConverterAdapter` wraps a core converter and exposes it through the common
`UnitConverter` interface (`category()`, `units()`, `convert(...)`). This
keeps the core conversion classes decoupled from the rest of the system: the
manager and the proxy only ever talk to the `UnitConverter` interface, so the
core implementation can change without touching its clients.

### 4. Proxy — `patterns/proxy/ConverterProxy.java`

`ConverterProxy` implements the same `UnitConverter` interface and stands in
front of the real converter. Before delegating, it validates that both the
source and target units belong to the category and throws
`IllegalArgumentException("Unknown unit")` otherwise. This is a protection
proxy: invalid requests are rejected before they reach the conversion logic,
and the result of a valid request is unchanged.

### 5. Observer — `patterns/observer/ConversionObserver.java`

`ConversionObserver` defines a single callback,
`onConversionUpdated(ConversionResult)`. `ConversionManager` keeps a list of
observers and notifies all of them after every conversion attempt, whether it
succeeded or failed. The JavaFX UI (`ConverterApp`) implements the interface
and updates the result panel in the callback, so the conversion layer has no
dependency on JavaFX and new listeners (for example a history view or a
logger) can be added without modifying the manager.

## SOLID Principles

- **Single Responsibility Principle** — each class has one job: the UI only
  renders and forwards user input, `ConversionManager` only coordinates a
  conversion, the core converters only do the maths, and each pattern class
  handles only its own concern (creation, validation, adaptation, or
  notification).
- **Open/Closed Principle** — new behaviour is added by adding code, not by
  editing clients. A new category is a new entry (or a new `UnitConverter`
  implementation for a non-linear case like temperature); a new observer is a
  new class implementing `ConversionObserver`. Neither change requires touching
  the UI or the manager.
- **Liskov Substitution Principle** — every converter — `LinearConverter`,
  `TemperatureConverter`, `ConverterAdapter`, and `ConverterProxy` — fully
  honours the `UnitConverter` contract, so any of them can be substituted
  wherever a `UnitConverter` is expected. The proxy/adapter chain relies on
  exactly this.
- **Interface Segregation Principle** — the interfaces are small and focused:
  `UnitConverter` exposes only `category()`, `units()`, and `convert(...)`,
  and `ConversionObserver` exposes a single callback. No class is forced to
  implement methods it does not need.
- **Dependency Inversion Principle** — high-level code depends on
  abstractions, not concrete classes. The UI depends on `ConversionManager`
  and the `ConversionObserver` interface; the manager depends on the
  `UnitConverter` interface and lets the factory decide which concrete
  converter to build.

## Project Structure

```text
Universal-Unit-Converter/
├── pom.xml                     Maven build (Java 21, JavaFX 21.0.2)
├── Run-Converter.bat           Windows launcher (requires Maven in PATH)
├── docs/
│   ├── Universal-Unit-Converter-Documentation.pdf
│   └── Universal-Unit-Converter-Presentation.pdf
└── src/main/
    ├── java/com/universalconverter/
    │   ├── core/               UnitConverter, CategoryConverters, ConversionResult
    │   ├── patterns/
    │   │   ├── adapter/        ConverterAdapter
    │   │   ├── factory/        ConverterFactory
    │   │   ├── observer/       ConversionObserver
    │   │   ├── proxy/          ConverterProxy
    │   │   └── singleton/      ConversionManager
    │   └── ui/                 ConverterApp (JavaFX entry point)
    └── resources/
        └── app.css             UI stylesheet
```

## How to Run

### Prerequisites

- **JDK 21** or newer
- **Apache Maven** 3.9+ (available on your `PATH` as `mvn`)

JavaFX is declared as a Maven dependency, so no separate JavaFX SDK install
is needed.

### Run with Maven

From the project root (the folder containing `pom.xml`):

```bash
mvn javafx:run
```

### Run on Windows

Double-click `Run-Converter.bat`, or run it from a terminal in the project
root. It checks that `pom.xml` exists and that Maven is available, then starts
the application with `mvn javafx:run`.

### Build only

```bash
mvn clean compile
```

## Team

| Member | Responsibility |
|---|---|
| Marco Mourad (Team Leader) | Proxy |
| Mariam Montaser | Observer |
| Amr Khaled | Adapter |
| Mariam Ayman | Singleton |
| Meray Shenoda | Factory |
