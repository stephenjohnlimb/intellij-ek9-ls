# EK9 for IntelliJ (LSP + DAP via LSP4IJ)

An IntelliJ plugin that brings EK9 language features and debugging to JetBrains IDEs, mirroring the
`vscode-ek9-ls` extension — but reusing the *same* compiler entry points:

- **Language features** — the EK9 language server (`ek9 -ls`), via LSP4IJ's LSP client → diagnostics + hover.
- **Debugging** — the EK9 debug adapter (`ek9 -dap`), via LSP4IJ's DAP client → breakpoints in `.ek9`
  files, call stack, locals, stepping. This is the exact adapter that powers VS Code.
- **Live templates** — the VS Code extension's snippets, such as `_hello` then Tab.
- **Syntax colouring** — the EK9 TextMate bundle, built in.

**Why LSP4IJ:** IntelliJ is not DAP-native, and its built-in LSP API is Ultimate-only.
[LSP4IJ](https://github.com/redhat-developer/lsp4ij) is a free, open-source LSP **and** DAP client that works
in **Community Edition** — so both halves run on Community.

## Prerequisites

- IntelliJ IDEA 2024.2+, **Community** is enough. The tests have been run on 2024.3 and 2025.3.
- The **LSP4IJ** plugin (Settings → Plugins → Marketplace → "LSP4IJ").
- An EK9 compiler: `ek9c-jar-with-dependencies.jar` (in `compiler-cli/target` of an EK9 build) with Java 25.0.5.1 or
  later, or the native `ek9` executable.

## Install

1. Build the zip (see [Build / run](#build--run)). It is `build/distributions/intellij-ek9-ls-<version>.zip`.
2. **Settings → Plugins → ⚙ → Install Plugin from Disk**, choose the zip and restart.
3. If you added an EK9 bundle by hand before, remove it from **Settings → Editor → TextMate Bundles**.

## Set up

1. Open **Settings → Tools → EK9** and fill in, as full paths (`~` does not work):
   - **Java command**: the `bin/java` of a Java 25.0.5.1 or later. Plain `java` uses the one on the PATH.
   - **EK9 compiler jar**: `ek9c-jar-with-dependencies.jar`, or tick **Use native EK9 executable** and give the path of
     `ek9` instead.
2. Open a `.ek9` file, which starts the language server.
3. Check it in **View → Tool Windows → Language Servers**. After changing the settings, right-click
   **EK9 Language Server** there and restart it.

The same steps are in the plugin's description, under **Settings → Plugins**.

## Live templates

In a `.ek9` file, type an abbreviation and press Tab, then Tab again to move between fields. ⌘J (Ctrl+J) lists them,
and so does **Settings → Editor → Live Templates → EK9**. Some to start with:

| Abbreviation | Inserts |
|---|---|
| `_hello` | A complete program that prints a greeting |
| `_println` | Print an expression |
| `_if`, `_ifelse`, `_ifset` | Conditionals, `_ifset` enters the block only if the value is set |
| `_for`, `_forin`, `_while` | Loops |
| `_cats` | A stream, with a list of the pipeline operations |
| `_opr` | An operator, with a list of the operators |

They work without the language server. The prefixes are the same as in VS Code, apart from the full package template:
it is only `_defpa4` here, because an abbreviation can only be used once.

## If something is wrong

- **No diagnostics**: check the server in the Language Servers window, and try a small folder with one `.ek9` file.
- **"Unrecognized" or format error for a TextMate bundle**: a bundle added by hand has moved. Remove it, this plugin
  has its own.
- **IntelliJ is slow or runs out of memory**: it may be indexing Claude Code worktrees. Add `.claude` to
  **Settings → Editor → File Types → Ignored Files and Folders**.

## Build / run

> **Gradle 9.x is required** (pinned to 9.1.0 in `gradle/wrapper/gradle-wrapper.properties`). The
> IntelliJ Platform Gradle Plugin 2.x needs Gradle **9.0+**, so IntelliJ's default `8.13` fails with
> "Cannot use connection to Gradle distribution gradle-8.13". This is the wrapper's job — NOT an
> IntelliJ-version problem, so **you do not need to update IntelliJ**. On first sync make sure
> Settings → Build, Execution, Deployment → Build Tools → Gradle → **Use Gradle from: 'gradle-wrapper.properties'**.
>
> **Build JVM must be JDK 21.** Although Gradle 9.1 *runs* on JDK 25, the **Kotlin compiler** bundled
> with the Kotlin Gradle plugin does not — it throws `IllegalArgumentException: 25.0.2` in
> `JavaVersion.parse`. So set Settings → … → Gradle → **Gradle JVM → 21** (GraalVM 21). That runs
> Gradle and the Kotlin daemon on JDK 21; your global JDK 25 (for the EK9 compiler) is untouched. The
> plugin still targets the chosen IntelliJ SDK regardless of the build JVM.

```bash
cd ~/IdeaProjects/intellij-ek9-ls
./gradlew buildPlugin     # produces build/distributions/intellij-ek9-ls-<version>.zip (install-from-disk)
./gradlew runIde          # launches a sandbox IntelliJ with the plugin loaded
```

The Gradle wrapper is committed, so `./gradlew` works on a fresh clone (it downloads Gradle 9.1.0 on
first run). Remember the build JVM must be JDK 21 — if your default `java` is 25, pass it explicitly,
e.g. `./gradlew -Dorg.gradle.java.home="$(/usr/libexec/java_home -v 21)" buildPlugin`.

`./gradlew test` expands the live templates and checks the colouring in a headless IntelliJ.

### Files copied from other repositories

- **Live templates**: do not edit `liveTemplates/EK9.xml`. Change `snippets/snippets.json` in `vscode-ek9-ls`, then run
  `tools/generate-live-templates.py` with both repositories checked out side by side.
- **Colouring**: `textmate/ek9/syntaxes/ek9.tmLanguage` is a copy of `packaging/repo-site/textMate/ek9/ek9.tmLanguage`
  in the `ek9` repository. Copy it again when that changes.

## Status

- ✅ **Settings** — `Ek9Configurable` (Settings → Tools → **EK9**): Java command, EK9 compiler jar,
  "use native" toggle, backed by `Ek9Settings`. Both `-ls` and `-dap` read these.
- ✅ **LSP half** — `Ek9LanguageServerFactory` spawns `ek9 -ls`, mapped to `*.ek9` by name pattern, not a
  file type, so the TextMate colouring is preserved. Tested in IntelliJ 2025.3.
- ✅ **Live templates** — generated from the VS Code snippets, limited to `*.ek9` by `Ek9TemplateContextType`.
- ✅ **Syntax colouring** — `Ek9TextMateBundleProvider` registers the bundle in `textmate/ek9`.
- ✅ **DAP — Route A proven (2026-09-16)** — `ek9 -dap` driven by LSP4IJ's **built-in "Debug Adapter
  Protocol" run configuration** works in IntelliJ **Community**, with *zero plugin code*: breakpoint in
  `s7demo.ek9` binds and hits, execution stops, the call stack shows the EK9 frame (`_main:17,
  s7demo.ek9`) and Locals shows types + values (`base = {Integer} 21`, `label = "answer"`,
  `doubled = {Integer} 121`). This is the VS Code experience, in IntelliJ Community. The two things that
  gate it: the **Mappings** tab must declare `.ek9` debuggable (File type `ek9`, or File-name-pattern
  `*.ek9`), and the breakpoint must be in the source that compiled into the **launched** jar.
- ✅ **DAP half (plugin)** — `Ek9DapDescriptorFactory` + `Ek9DapDescriptor` are implemented against the
  LSP4IJ 0.20.1 DAP API and the `<debugAdapterServer name="EK9">` registration is live in `plugin.xml`.
  Compiles and assembles (`buildPlugin` green). Now a user picks **EK9** as the server in a "Debug
  Adapter Protocol" run configuration and points at the program — the command line
  (`java --add-modules jdk.jdi -jar … -dap`), the DAP `launch` body (`{"program": "${file}"}`) and the
  `.ek9` breakpoint association (via `isDebuggableFile`) are all supplied by the descriptor, so none of
  the three manual steps below are needed. Verify in a sandbox with `runIde` (see *Using the plugin's
  EK9 server*).

## Verify DAP works (no plugin code — this is the key step)

LSP4IJ ships a **"Debug Adapter Protocol" run/debug configuration type**. Use it to drive `ek9 -dap`
directly, proving the whole path in IntelliJ Community before we bake it into the plugin:

1. Build a debuggee with debug info, e.g. `~/IdeaProjects/samples/debug-spike/.ek9/s7demo.jar`
   (`ek9 -Cg s7demo.ek9`).
2. Run → Edit Configurations → **+** → **Debug Adapter Protocol**.
3. **Server / command** — how to start the adapter:
   `java --add-modules jdk.jdi -jar <…>/compiler-cli/target/ek9c-jar-with-dependencies.jar -dap`
   (this is exactly what the VS Code extension spawns).
4. **File mappings** — associate `*.ek9` so breakpoints are allowed in EK9 files.
5. **Launch parameters** (the DAP `launch` request body) — JSON:
   `{ "program": "<…>/samples/debug-spike/.ek9/s7demo.jar" }`
6. Set a breakpoint in `s7demo.ek9` (line 18), run the config. Expect: it stops, shows the EK9 call
   stack + locals, program output in the console — the VS Code experience, in IntelliJ.

(Exact field names are in LSP4IJ's [DAP User Guide](https://github.com/redhat-developer/lsp4ij/blob/main/docs/dap/UserGuide.md).)

This confirmed Route A (2026-09-16). The plugin now registers that configuration so users don't
hand-craft it — see below.

## Using the plugin's EK9 server (Route A, implemented)

`Ek9DapDescriptorFactory` (`createDebugAdapterDescriptor` + `isDebuggableFile`) and `Ek9DapDescriptor`
(`startServer` builds `ek9 -dap` from `Ek9Settings`; `getDapParameters` supplies `{"program": "${file}"}`;
`isDebuggableFile`/`getFileType` associate `.ek9`) are implemented against LSP4IJ 0.20.1
(`com.redhat.devtools.lsp4ij.dap.*`) and registered via `<debugAdapterServer name="EK9">` in plugin.xml.

To use it in a sandbox IDE:

1. `./gradlew runIde` (build JVM = JDK 21, see the build note above). Set the EK9 paths in Settings → Tools → EK9.
2. Run → Edit Configurations → **+** → **Debug Adapter Protocol**.
3. **Server** tab — select the registered **EK9** server (no command to type: `startServer()` supplies it).
4. **Configuration** tab — set the program to the compiled jar, e.g.
   `~/IdeaProjects/samples/debug-spike/.ek9/s7demo.jar`. (No Mappings tab and no launch JSON needed —
   the descriptor supplies both.)
5. Set a breakpoint in `s7demo.ek9` (line 18) and Debug. Expect the stop, the EK9 call stack and typed
   locals — exactly as the manual config, now one-click.
6. Optional: to repeat a run's random draws (`SystemRandom`, `OS.random`), copy the seed the Debug Console
   names (`random seed N - ...`) into the run configuration's launch JSON as `{"seed": N}`. The descriptor
   lays that JSON over its own `program`/`cwd`, so any other launch attribute of `ek9 -dap` can go there too.

If LSP4IJ's DAP ever proves too limiting, the fallback is a native IntelliJ `PositionManager` (the
route Kotlin/Scala/Groovy use) for the debug half; the LSP half stays on LSP4IJ regardless.

## Layout

```
build.gradle.kts / settings.gradle.kts / gradle.properties   IntelliJ Platform Gradle Plugin 2.16 + LSP4IJ 0.20.1
src/main/resources/META-INF/plugin.xml                        depends lsp4ij + textmate; all the registrations
src/main/resources/liveTemplates/EK9.xml                      live templates (generated)
src/main/kotlin/org/ek9lang/intellij/Ek9Settings.kt           java + compiler-jar paths
src/main/kotlin/org/ek9lang/intellij/Ek9Configurable.kt       Settings → Tools → EK9
src/main/kotlin/org/ek9lang/intellij/lsp/Ek9LanguageServerFactory.kt          spawns `ek9 -ls`
src/main/kotlin/org/ek9lang/intellij/dap/Ek9DapDescriptorFactory.kt           registers the EK9 DAP server
src/main/kotlin/org/ek9lang/intellij/dap/Ek9DapDescriptor.kt                  spawns `ek9 -dap`; launch body + `.ek9` association
src/main/kotlin/org/ek9lang/intellij/template/Ek9TemplateContextType.kt       live templates in `*.ek9` only
src/main/kotlin/org/ek9lang/intellij/textmate/Ek9TextMateBundleProvider.kt    registers the bundle
textmate/ek9                                                  TextMate bundle, shipped beside the plugin's lib folder
tools/generate-live-templates.py                              VS Code snippets → live templates
```
