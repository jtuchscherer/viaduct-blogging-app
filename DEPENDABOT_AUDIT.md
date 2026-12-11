# Dependabot audit

**Last Updated**: 2026-12-10

The original audit below records PR #66. Subsequent dependency maintenance and
compatibility checks are documented in the follow-up sections.

Audited all 55 open alerts after PR #65 merged: **2 critical, 24 high, 23 medium,
6 low**. These changes remove the affected dependency versions for **all 26
critical/high alerts**, plus 17 medium and 3 low alerts, without application code
changes or dependency major-version upgrades. These are local fixes; GitHub must
receive the updated default-branch dependency submission after merge before it
can close the Maven alerts. No alerts were dismissed.

## Dependency paths and fixes

GitHub attributes all Maven dependencies to `settings.gradle.kts`; this does not
mean they are build-only. Scope below comes from resolved Gradle configurations,
the submitted SBOM, and the frontend lockfile.

| Dependency | Actual use | Before → after | Fix |
|---|---|---|---|
| Netty | Ktor server runtime | 4.2.16.Final → 4.2.17.Final | Update the existing coordinated Netty overrides. |
| Bouncy Castle | Kotlin publishing-validation tooling on all five Kotlin projects; absent from app runtime | 1.84 → 1.85 | Update bcprov, bcpg, bcpkix, and bcutil together. |
| Jackson 2, application | Ktor JSON/auth, JWT libraries, Flyway, LangChain4j, OpenTelemetry | 2.22.1 → 2.22.3 | Update databind and the Kotlin module; their BOM aligns core. |
| Jackson 2, tooling | Viaduct settings and project plugins → gradle:common → jackson-module-kotlin | 2.17.3 → 2.18.11 | Override the Jackson BOM separately in settings and project buildscript classpaths. Share the version in gradle.properties because the catalog is unavailable during settings-plugin resolution. |
| Jackson 3 | logstash-logback-encoder at runtime | 3.2.1 → 3.2.3 | Replace the single-core force with a BOM aligning core and databind. |
| Apache HttpCore 5 | Ktor test host → Apache client; absent from app runtime | 5.3.6 → 5.4.3 | Constrain httpcore5 and httpcore5-h2 in testImplementation. |
| source-map-js | jsdom/css-tree and Vite/PostCSS development tools | 1.2.1 → 1.2.2 | Update within existing transitive ranges. |
| undici | jsdom development dependency | 7.29.0 → 7.29.1 | Update the existing npm override. |
| browserslist | ESLint React hooks → Babel compilation targets | 4.28.5 → 4.29.3 | Update within the existing range; browser-data dependencies update together. |
| brace-expansion | minimatch in development tools | 5.0.9 → 5.0.12 | Update the existing override; npm audit found two additional high advisories not in GitHub's 55-alert snapshot. Also fixes medium alert #189. |

The Netty critical advisory requires TLS SNI routing with a permissive fallback
SSL context and per-SNI mTLS enforcement. The application's server currently uses
an HTTP connector without that configuration. It is still patched because the
vulnerable library is shipped. Bouncy Castle's critical advisory concerns
certificate Name Constraints validation, and its high advisory concerns ASN.1
depth handling; those packages are confined to Kotlin publishing tooling here.

The Jackson alerts include CPU/memory denial of service and polymorphic type
validation bypasses. Several require special parser entry points, XML types,
identity-enabled collections, or configured polymorphism. Runtime presence alone
does not establish that every exploit is reachable. Upgrading removes the
affected versions regardless of those prerequisites. The logging encoder normally
writes JSON, but its Jackson 3 dependencies are patched as well.

The HttpCore alerts concern excessive HTTP/1 and HTTP/2 headers in the test HTTP
client. The npm high alerts concern malformed source maps, untrusted browser
statistics, dropped TLS callbacks in Undici BalancedPool, and uncontrolled brace
recursion. They are development dependencies, and are patched rather than
suppressed.

## Critical and high alert inventory

“Patched locally” means the final resolved graph/lockfile has no version in the
advisory's affected range. It does not mean the alert is already closed on GitHub.

| Alert | Severity | Package | Advisory | Resolved versions | Result |
|---|---|---|---|---|---|
| [#163](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/163) | critical | `io.netty:netty-handler` | [GHSA-c4c3-7fpv-j4q5](https://github.com/advisories/GHSA-c4c3-7fpv-j4q5) | 4.2.17.Final | Patched locally |
| [#164](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/164) | critical | `org.bouncycastle:bcprov-jdk18on` | [GHSA-9pwp-9qqc-pr26](https://github.com/advisories/GHSA-9pwp-9qqc-pr26) | 1.85 | Patched locally |
| [#113](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/113) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-j3rv-43j4-c7qm](https://github.com/advisories/GHSA-j3rv-43j4-c7qm) | 2.18.11, 2.22.3 | Patched locally |
| [#116](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/116) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-rmj7-2vxq-3g9f](https://github.com/advisories/GHSA-rmj7-2vxq-3g9f) | 2.18.11, 2.22.3 | Patched locally |
| [#149](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/149) | high | `com.fasterxml.jackson.core:jackson-core` | [GHSA-r7wm-3cxj-wff9](https://github.com/advisories/GHSA-r7wm-3cxj-wff9) | 2.18.11, 2.22.3 | Patched locally |
| [#158](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/158) | high | `browserslist` | [GHSA-73wf-gq98-2v4g](https://github.com/advisories/GHSA-73wf-gq98-2v4g) | 4.29.3 | Patched locally |
| [#165](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/165) | high | `org.bouncycastle:bcprov-jdk18on` | [GHSA-qp49-qgx5-5m26](https://github.com/advisories/GHSA-qp49-qgx5-5m26) | 1.85 | Patched locally |
| [#170](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/170) | high | `tools.jackson.core:jackson-databind` | [GHSA-q4xh-88c3-wmh7](https://github.com/advisories/GHSA-q4xh-88c3-wmh7) | 3.2.3 | Patched locally |
| [#171](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/171) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-q4xh-88c3-wmh7](https://github.com/advisories/GHSA-q4xh-88c3-wmh7) | 2.18.11, 2.22.3 | Patched locally |
| [#172](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/172) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-q4xh-88c3-wmh7](https://github.com/advisories/GHSA-q4xh-88c3-wmh7) | 2.18.11, 2.22.3 | Patched locally |
| [#177](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/177) | high | `undici` | [GHSA-w293-vg96-wgc3](https://github.com/advisories/GHSA-w293-vg96-wgc3) | 7.29.1 | Patched locally |
| [#190](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/190) | high | `source-map-js` | [GHSA-68fv-2mgg-jv7q](https://github.com/advisories/GHSA-68fv-2mgg-jv7q) | 1.2.2 | Patched locally |
| [#192](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/192) | high | `org.apache.httpcomponents.core5:httpcore5` | [GHSA-hf6x-8p5f-cgmf](https://github.com/advisories/GHSA-hf6x-8p5f-cgmf) | 5.4.3 | Patched locally |
| [#193](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/193) | high | `org.apache.httpcomponents.core5:httpcore5-h2` | [GHSA-v3jc-474w-2wm6](https://github.com/advisories/GHSA-v3jc-474w-2wm6) | 5.4.3 | Patched locally |
| [#195](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/195) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-wv8q-qhhj-9h54](https://github.com/advisories/GHSA-wv8q-qhhj-9h54) | 2.18.11, 2.22.3 | Patched locally |
| [#196](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/196) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-wv8q-qhhj-9h54](https://github.com/advisories/GHSA-wv8q-qhhj-9h54) | 2.18.11, 2.22.3 | Patched locally |
| [#197](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/197) | high | `tools.jackson.core:jackson-databind` | [GHSA-wv8q-qhhj-9h54](https://github.com/advisories/GHSA-wv8q-qhhj-9h54) | 3.2.3 | Patched locally |
| [#198](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/198) | high | `tools.jackson.core:jackson-databind` | [GHSA-cxp5-3px4-pw24](https://github.com/advisories/GHSA-cxp5-3px4-pw24) | 3.2.3 | Patched locally |
| [#199](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/199) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-cxp5-3px4-pw24](https://github.com/advisories/GHSA-cxp5-3px4-pw24) | 2.18.11, 2.22.3 | Patched locally |
| [#200](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/200) | high | `com.fasterxml.jackson.core:jackson-databind` | [GHSA-cxp5-3px4-pw24](https://github.com/advisories/GHSA-cxp5-3px4-pw24) | 2.18.11, 2.22.3 | Patched locally |
| [#201](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/201) | high | `com.fasterxml.jackson.core:jackson-core` | [GHSA-p6pp-m3f8-5c89](https://github.com/advisories/GHSA-p6pp-m3f8-5c89) | 2.18.11, 2.22.3 | Patched locally |
| [#202](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/202) | high | `com.fasterxml.jackson.core:jackson-core` | [GHSA-p6pp-m3f8-5c89](https://github.com/advisories/GHSA-p6pp-m3f8-5c89) | 2.18.11, 2.22.3 | Patched locally |
| [#203](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/203) | high | `tools.jackson.core:jackson-core` | [GHSA-p6pp-m3f8-5c89](https://github.com/advisories/GHSA-p6pp-m3f8-5c89) | 3.2.3 | Patched locally |
| [#204](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/204) | high | `com.fasterxml.jackson.core:jackson-core` | [GHSA-7hhh-6rmp-j9qf](https://github.com/advisories/GHSA-7hhh-6rmp-j9qf) | 2.18.11, 2.22.3 | Patched locally |
| [#205](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/205) | high | `tools.jackson.core:jackson-core` | [GHSA-7hhh-6rmp-j9qf](https://github.com/advisories/GHSA-7hhh-6rmp-j9qf) | 3.2.3 | Patched locally |
| [#206](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/206) | high | `com.fasterxml.jackson.core:jackson-core` | [GHSA-7hhh-6rmp-j9qf](https://github.com/advisories/GHSA-7hhh-6rmp-j9qf) | 2.18.11, 2.22.3 | Patched locally |

## Medium and low alert inventory

These were reviewed but were not the requested remediation scope. Most are
removed by the same upgrades. Nine remain: six medium and three low alerts.

| Alert | Severity | Package | Summary | Result |
|---|---|---|---|---|
| [#194](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/194) | medium | `org.apache.httpcomponents.client5:httpclient5` | Apache HttpComponents Client: Connection Leak on Content-Encoding Decode Error Leads to Pool Exhaustion DoS | Remaining: 5.5.1 |
| [#191](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/191) | low | `dompurify` | DOMPurify: IN_PLACE returns a force-removed rawtext root whose text carries attacker markup — pure HTML reparse executes | Remaining: 3.4.13 |
| [#189](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/189) | medium | `brace-expansion` | brace-expansion: Quadratic-time expansion of the `{a},b}` rewrite causes CPU denial of service | Patched by these upgrades |
| [#186](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/186) | low | `dompurify` | DOMPurify: IN_PLACE: node-removing afterSanitize hook leaves detached subtree event handlers armed, causing DOM XSS | Remaining: 3.4.13 |
| [#185](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/185) | low | `undici` | undici vulnerable to caching and replay of unsafe HTTP method responses | Patched by these upgrades |
| [#184](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/184) | medium | `undici` | undici vulnerable to cross-user cookie disclosure via Set-Cookie caching in shared caches | Patched by these upgrades |
| [#183](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/183) | low | `undici` | undici vulnerable to downstream response splitting via retry interceptor | Patched by these upgrades |
| [#180](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/180) | low | `undici` | undici vulnerable to response truncation via oversized chunked responses in the dump interceptor | Patched by these upgrades |
| [#179](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/179) | medium | `undici` | undici vulnerable to Denial of Service via orphaned RetryHandler response body | Patched by these upgrades |
| [#175](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/175) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: Comparable missing from DefaultBaseTypeLimitingValidator's unsafe base types (incomplete PolymorphicTypeValidator denylist) | Patched by these upgrades |
| [#174](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/174) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: Comparable missing from DefaultBaseTypeLimitingValidator's unsafe base types (incomplete PolymorphicTypeValidator denylist) | Patched by these upgrades |
| [#173](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/173) | medium | `tools.jackson.core:jackson-databind` | jackson-databind: Comparable missing from DefaultBaseTypeLimitingValidator's unsafe base types (incomplete PolymorphicTypeValidator denylist) | Patched by these upgrades |
| [#169](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/169) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: Path Deserialization Missing Scheme Allowlist for FileSystemProvider Resolution | Patched by these upgrades |
| [#168](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/168) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: Path Deserialization Missing Scheme Allowlist for FileSystemProvider Resolution | Patched by these upgrades |
| [#167](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/167) | medium | `tools.jackson.core:jackson-databind` | jackson-databind: Path Deserialization Missing Scheme Allowlist for FileSystemProvider Resolution | Patched by these upgrades |
| [#166](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/166) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: Incomplete fix for CVE-2026-54514: eager DNS resolution (SSRF) still present in InetAddress deserialization | Patched by these upgrades |
| [#162](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/162) | medium | `io.netty:netty-handler` | Netty: Fragmented ClientHello records trigger quadratic pre-handshake reassembly in default SNI parsing | Patched by these upgrades |
| [#161](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/161) | medium | `baseline-browser-mapping` | baseline-browser-mapping process termination on invalid input causes denial of service | Patched by these upgrades |
| [#160](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/160) | medium | `vitest` | Vitest: Path Traversal / Arbitrary File Read via @vitest/mocker Redirect Mock | Remaining: 4.1.10 |
| [#159](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/159) | medium | `@vitest/mocker` | Vitest: Path Traversal / Arbitrary File Read via @vitest/mocker Redirect Mock | Remaining: 4.1.10 |
| [#155](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/155) | medium | `@humanfs/node` | humanfs: Recursive copy follows symlinked files and copies data from outside the source tree | Remaining: 0.16.7 |
| [#154](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/154) | medium | `io.netty:netty-codec-http` | Netty Vulnerable to Cache Poisoning and Information Disclosure via CORS Vary Header Overwrite | Patched by these upgrades |
| [#153](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/153) | medium | `org.jetbrains.kotlin:kotlin-gradle-plugin` | JetBrains Kotlin: Unsafe Deserialization in Kotlin Build Cache Enables Code Execution | Remaining: 2.2.21 |
| [#152](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/152) | medium | `com.fasterxml.jackson.core:jackson-core` | jackson-core: Number Length Constraint Bypass in Async Parser Leads to Potential DoS Condition | Patched by these upgrades |
| [#147](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/147) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: @JsonIgnore on a Record property is bypassed with a PropertyNamingStrategy | Patched by these upgrades |
| [#123](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/123) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind has case-insensitive deserialization bypasses per-property @JsonIgnoreProperties | Patched by these upgrades |
| [#119](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/119) | medium | `com.fasterxml.jackson.core:jackson-databind` | jackson-databind: InetSocketAddress deserialization triggers eager DNS resolution (SSRF) | Patched by these upgrades |
| [#4](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/4) | low | `com.google.guava:guava` | Information Disclosure in Guava | Remaining: 31.0.1-jre |
| [#3](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/3) | medium | `com.google.guava:guava` | Guava vulnerable to insecure use of temporary directory | Remaining: 31.0.1-jre |

Remaining alerts are in HttpClient's test dependency (#194), frontend development
tools (#155, #159, #160), DOMPurify (#186, #191), the Kotlin Gradle plugin (#153),
and Guava in Viaduct's settings-plugin/Guice dependency graph (#3, #4). The Kotlin
advisory's first published fix is **2.4.20-Beta1**, and stable **2.4.20** is now
available. A coordinated Kotlin/KSP upgrade was outside PR #66; the follow-up
below records the Viaduct compatibility check.
The other remaining medium/low dependencies can be handled separately.

Additional npm-audit advisories GHSA-qhr7-859c-m2p7 and GHSA-6j4f-fj2g-mc7p
(high, brace-expansion) are patched by 5.0.12. npm audit now reports **0 critical,
0 high, 5 moderate, 1 low** package findings. Those counts aggregate transitive
parents and multiple advisories, so they differ from GitHub's alert counts. npm
also reports a moderate fflate advisory not in the GitHub snapshot.

## Verification and test audit

The settings-plugin fix was verified with **GitHub Dependency Graph Gradle Plugin
1.4.1**, using the init scripts from the repository's pinned
[gradle/actions commit](https://github.com/gradle/actions/tree/39e147cb9de83bb9910b8ef8bd7fff0ee20fcd6f).
The action's `:ForceDependencyResolutionPlugin_resolveAllDependencies` task
successfully produced a local snapshot of 447 resolved Maven coordinates.
No snapshot was submitted from this branch. The snapshot includes Jackson
**2.18.11** in both plugin graphs, **2.22.3** in the app/AI module, **3.2.3** for
logging, Netty **4.2.17.Final**, Bouncy Castle **1.85**, and HttpCore **5.4.3**;
it contains none of the versions affected by the 26 targeted alerts. This checks
the same collector as CI, addressing the earlier ineffective project-only
Jackson override.

Inspected settings and project buildscript classpaths, runtimeClasspath and
testRuntimeClasspath on every Kotlin project, Kotlin's Bouncy Castle and Swift
Export tooling configurations, and Detekt's classpaths. npm dependency paths
were verified with `npm ls source-map-js browserslist undici brace-expansion`.
All 55 advisory ranges were compared against the collected Maven snapshot and
npm lockfile: 46 have no affected versions remaining; nine medium/low alerts do.

| Test layer | Audit conclusion |
|---|---|
| Backend unit | Existing JWT, resolver, input-validation, and JSON server tests cover owned behavior affected by the upgrades. No new application logic. |
| Backend integration | Existing auth/blog workflows, repositories, and Ktor test-host tests exercise cross-layer compatibility and the upgraded test HTTP client. |
| Frontend unit | Existing 131 tests exercise jsdom and updated development tools; type-check and lint exercise the remaining build tools. |
| API/query | Existing 156 cases exercise the real Netty server, auth JSON, GraphQL payloads, invalid inputs, and authorization failures. |
| Browser E2E | Existing 414 cases across Chromium, Firefox, and WebKit exercise the built frontend and real server. |

No application behavior coverage gaps were found. Dependency graphs and advisory
ranges are checked directly instead of adding tests that merely assert version
strings or copy third-party implementation details.

The Clean Code audit removed an unused Viaduct version local and updated the AI
module's outdated Jackson explanation. Shared plugin versions live in one
property, Jackson families use BOM alignment, and HttpCore constraints apply only
to tests. No application refactoring was needed.

| Verification | First round | After build-file cleanup |
|---|---|---|
| Backend unit/integration | 590 passed, 0 skipped | 590 passed, 0 skipped |
| Frontend type-check, lint, unit | All checks passed; 131 tests | All checks passed; 131 tests |
| API/query | 156 passed | 156 passed |
| Browser E2E | 413 passed first try, 1 passed on retry | 413 passed first try, 1 passed on retry |
| Gradle build and all five Detekt tasks | Not separately run | Passed |
| Frontend production build | Passed | Dependency versions unchanged after cleanup |

Both full suite invocations exited successfully. In each browser round, WebKit's
`checklist post appears on the My Posts page` timed out navigating to `/login`
before the test assertions and then stalled during browser-context teardown. The
fresh-context retry passed in under one second. This matches the browser-process
state issue already documented in `frontend/playwright.config.ts`; retries remain
visible here rather than presenting the runs as entirely free of flakiness.

The affected case also passed **five isolated repetitions with retries disabled**
using fresh browser contexts:

```bash
./e2e.sh --project=webkit --grep 'checklist post appears on the My Posts page' --repeat-each=5 --retries=0
```

No browser assertions failed after retry, and no tests were skipped.

## Backend maintenance follow-up — 2026-10-07

After PR #66 merged, GitHub confirmed that all 26 critical/high alerts were fixed,
with nine medium/low alerts remaining. This follow-up updates compatible backend
dependencies without changing application behavior:

| Dependency | Before → after |
|---|---|
| Ktor | 3.5.1 → 3.6.0 |
| Netty | 4.2.17.Final → 4.2.19.Final |
| PostgreSQL JDBC | 42.7.13 → 42.7.14 |
| SQLite JDBC | 3.53.2.0 → 3.53.4.0 |
| HikariCP | 6.3.0 → 6.3.3 |
| Micrometer | 1.17.0 → 1.17.1 |
| Logback | 1.5.37 → 1.5.38 |
| JUnit Jupiter and Platform | 6.1.1 → 6.1.3 |
| Gradle wrapper | 8.14.3 → 8.14.5, with official distribution SHA-256 |
| Guava in settings/project plugin classpaths | 31.0.1-jre / 33.3.1-jre → 33.7.2-jre |
| Apache HttpClient, via Ktor test host | 5.5.1 → 5.6.4 |

[Ktor 3.6.0](https://github.com/ktorio/ktor/releases/tag/3.6.0) brings the patched
HttpClient and fixes its gzip compatibility issue (KTOR-9832). HttpClient is not
independently forced into older Ktor. The Netty enforced BOM replaces the manual
module list and aligns the new HTTP/3 and QUIC dependencies as well. Obsolete
Netty/Logback buildscript overrides were removed after confirming that neither
settings nor project plugin classpaths actually resolve those packages.

The app and AI module also use Ktor's BOM. Koin and Tracy otherwise retain Ktor
3.4.0/3.3.0 components alongside the upgraded server. Runtime and test graphs
now consistently select Ktor 3.6.0, including DI, client engines, and serializers.

Guava is patched in both independent plugin graphs, with one shared property.
Application Guava resolves to 33.6.0-jre through Ktor; it was already outside the
affected ranges. The targeted remaining alerts are Guava **#3/#4** and HttpClient
**#194**. Their closure still requires default-branch dependency submission after
merge.

Stable [Kotlin 2.4.20](https://github.com/JetBrains/kotlin/releases/tag/v2.4.20)
and [KSP 2.3.12](https://github.com/google/ksp/releases/tag/2.3.12) were tried
together. Viaduct 2.0.0 rejected the build during configuration:

> Viaduct requires Kotlin version in the range [1.9, 2.2] for KSP1 support.
> Found: 2.4.20. Kotlin 2.3+ requires KSP2 which is not yet supported by Viaduct.

Kotlin 2.2.21 and KSP 2.2.21-2.0.5 are therefore retained. Kotlin alert **#153**
remains pending a Viaduct release supporting KSP2. No compatibility checks were
bypassed, and stable Detekt 1.23.8 is retained.

The test audit covered backend unit/integration, frontend unit, API/query, and
browser E2E layers. Existing tests exercise the affected application behavior;
no version-string tests or new application logic were added. Repository tests
use H2, and API/browser tests use SQLite; this does not validate a live PostgreSQL
deployment.

GitHub Dependency Graph Gradle Plugin 1.4.1 produced a local-only snapshot of
**425 resolved Maven coordinates**. It contains only Ktor 3.6.0 and Netty
4.2.19.Final, Guava 33.6.0-jre/33.7.2-jre, and HttpClient 5.6.4. The Jackson,
Bouncy Castle, and HttpCore patches from PR #66 remain intact. No snapshot was
submitted to GitHub from this branch.

| Verification | Before build-file cleanup | Final dependency alignment |
|---|---|---|
| Backend unit/integration | 590 passed, 0 skipped | 590 passed, 0 skipped |
| Frontend type-check, lint, unit | All checks passed; 131 tests | All checks passed; 131 tests |
| API/query | 156 passed | 156 passed |
| Browser E2E | 413 passed first try, 1 passed on retry | 412 passed first try, 2 passed on retry |

Both full suite sequences exited successfully. The final Gradle build and all
five Detekt tasks passed, the frontend production build passed, and the public
schema still matches its committed snapshot of 159 entries. A clean backend
rebuild verified Viaduct code generation with the supported Kotlin/KSP versions.

The checklist WebKit retry reproduced the earlier `/login` navigation and
context-teardown timeout. The final round also retried `posts.spec.ts:23`,
`user can create a post via the UI and is redirected to post detail`: the failure
snapshot showed an empty required title field, and the page stayed on `/create`.
Its retry passed. Both cases then passed five isolated repetitions each with
retries disabled (**10 passed**):

```bash
./e2e.sh --project=webkit --grep 'checklist post appears on the My Posts page|user can create a post via the UI and is redirected to post detail' --repeat-each=5 --retries=0
```

These successful isolated runs do not eliminate the browser-suite flakiness;
the retries remain documented rather than treating the full runs as failure-free.
No tests were skipped.

## Jackson resolution follow-up — 2026-10-23

The 16 remaining Jackson 2 alerts reported 2.17.3 through Viaduct's Gradle
plugins. Investigation confirmed that the settings and root buildscript
overrides were effective, but a separate subproject plugin graph still resolved
2.17.3. This was a gap in override coverage.

`buildToolJacksonVersion` now selects 2.22.3, matching the application catalog.
The root build also applies the Jackson BOM override to every project's
buildscript configurations. Settings and root overrides remain necessary because
those plugins resolve before the root build's `allprojects` block executes.

Dependency submission and Dependabot reporting continue to track dependency
security. No custom version-validation script or CI task is added.

The test audit found no new application behavior requiring backend unit or
integration, frontend unit, query, or browser cases. Existing suites cover
compatibility with the upgraded dependencies.

A local-only snapshot using GitHub Dependency Graph Gradle Plugin 1.4.1 contains
398 resolved coordinates. Its Jackson 2 artifacts are all 2.22.3, except
annotations at 2.22, which uses two-part versions. No 2.17.3 or 2.18.11 copies
remain. The snapshot was not submitted to GitHub; alert closure still requires
default-branch submission after review and merge.

The Clean Code audit confirmed that the overrides belong in their existing
Gradle configuration phases; combining them would miss early plugin resolution.
No application refactoring was needed.

| Verification after removing the custom check | First complete round | Final round |
|---|---|---|
| Backend unit/integration | 694 passed, 0 skipped | 694 passed, 0 skipped |
| Frontend type-check, lint, unit | All checks passed; 131 tests | All checks passed; 131 tests |
| API/query | 167 passed | 167 passed |
| Browser E2E | 426 passed, no retries | 426 passed, no retries |

Both backend rounds cleared test results before running. No tests were skipped.

## Frontend security follow-up — 2026-10-23

The frontend lockfile had 11 open GitHub Dependabot alerts: DOMPurify #186 and
#191, Vite #207–#211, Vitest/mocker #159, #160, and #212, and humanfs #155.
An npm audit also identified three newer DOMPurify advisories and an fflate
advisory. Its initial result listed seven affected packages, including transitive
advisory effects, with one critical, one high, and five moderate results.

| Dependency | Previous lockfile version | Patched version |
|---|---|---|
| DOMPurify | 3.4.13 | 3.4.17 |
| Vite | 8.1.3 | 8.1.6 |
| Vitest, UI, and mocker | 4.1.10 | 4.1.12 |
| `@humanfs/node` (via ESLint) | 0.16.7 | 0.16.8 |
| `fflate` (via Vitest UI) | 0.8.2 | 0.8.3 |

The manifest raises the minimum patched versions of the direct dependencies;
transitive patches fit their parents' existing ranges and need no new overrides.
DOMPurify 3.4.17 also fixes GHSA-cg2g-xh64-v4q7, GHSA-mrv2-3pqr-j5jr, and
GHSA-c6gr-qvv4-5v3f. The fflate update fixes GHSA-px8p-9vwx-vf98.
The updated lockfile passes `npm audit` with zero vulnerabilities.

The test audit found missing coverage for executable HTML in previews and post
details. Added frontend unit cases check removal of event handlers and JavaScript
links while preserving formatting and safe links. A browser test creates a post
through the real API and checks both rendering surfaces for unsafe markup and
execution. The application does not use DOMPurify's IN_PLACE, SAFE_FOR_TEMPLATES,
or XHTML modes mentioned by the advisories. No backend or API behavior changed;
existing backend and query suites provide compatibility coverage.

The Clean Code audit found no further refactoring needed in the dependency
declarations or added tests. No custom version checks or new overrides were added.
The second frontend run exposed a detached-element assertion in the new post
detail test during an asynchronous re-render. Assertions now read the current DOM
inside `waitFor`; all six tests in that file passed five subsequent isolated runs.

| Verification | First complete round | Final round |
|---|---|---|
| Backend unit/integration | 694 passed, 0 skipped | 694 passed, 0 skipped |
| Frontend type-check, lint, unit | All checks passed; 134 tests | All checks passed; 134 tests |
| API/query | 167 passed | 167 passed |
| Browser E2E | 429 passed, no retries | 429 passed, no retries |

A clean `npm ci`, the frontend production build, and `npm ls` for the patched
packages all passed. GitHub alert closure requires these changes to reach the
default branch; no alerts were dismissed manually. No tests were skipped.

## Frontend security follow-up — 2026-12-10

The frontend lockfile had 12 open GitHub Dependabot alerts: DOMPurify #227 and
#228, React Router #223–#226, undici #217 and #219–#222, and cross-spawn #229.
Seven are high and five medium.

| Dependency | Path | Previous lockfile version | Patched version | Fix |
|---|---|---|---|---|
| DOMPurify | direct | 3.4.17 | 3.5.1 | Raise the manifest minimum. |
| React Router | via `react-router-dom` | 7.18.2 | 7.18.7 | Raise the `react-router-dom` minimum; it pins `react-router` to the same version. |
| undici | jsdom development dependency | 7.29.1 | 7.30.5 | Update the existing npm override; jsdom accepts `^7.25.0`. |
| cross-spawn | ESLint development dependency | 7.0.6 | 7.1.2 | Lockfile update within ESLint's `^7.0.6` range. |

After these changes `npm audit` still reported ten advisories GitHub had not yet
raised: minimatch (through ESLint and typescript-eslint, moderate) and zod
(through `eslint-plugin-react-hooks`, high). `npm audit fix` resolved them within
existing ranges: ESLint 10.6.0 → 10.16.0, typescript-eslint 8.63.0 → 8.75.0,
minimatch 10.2.5 → 11.0.12, and zod 4.3.6 → 4.6.7. typescript-eslint 8.75.0 keeps
the `typescript <6.1.0` peer range, so the TypeScript pin is unaffected. The final
lockfile passes `npm audit` with zero vulnerabilities.

The DOMPurify advisories need `SAFE_FOR_TEMPLATES`, which the application does
not set (`src/utils/content.ts` and `src/pages/PostDetailPage.tsx` call
`sanitize` with defaults). The React Router `redirect()`, Origin validation and
meta refresh advisories apply to framework and server rendering features the SPA
does not use; the `matchRoutes` ReDoS applies to client-side route matching. The
existing sanitization unit tests and the content security browser test from the
previous follow-up cover the affected rendering paths, so the test audit added no
tests. No application code changed and the Clean Code audit found nothing to
refactor.

| Verification | Result |
|---|---|
| Backend unit/integration | 564 passed, 0 skipped, 0 failed |
| Frontend type-check, lint, unit | All checks passed; 134 tests |
| Frontend production build | Passed |
| API/query | 167 passed |
| Browser E2E, Chromium and WebKit | 284 passed, no retries |
| Browser E2E, Firefox | Not run: Playwright's Firefox failed to launch on the test host (`sandbox_extension_issue_file_to_process ... Operation not permitted`, then a launch timeout). No browser or Playwright package changed. |

GitHub alert closure requires these changes to reach the default branch; no
alerts were dismissed manually.

## Backend security follow-up — 2026-12-10

Three Maven alerts were open, all attributed to `settings.gradle.kts`: Guava #231
(high), OpenTelemetry API #230 (medium) and the Kotlin Gradle plugin #153 (medium).
This follow-up patches the first two. Kotlin stays blocked by Viaduct.

| Alert | Package | Advisory | Where it resolved | Before → after |
|---|---|---|---|---|
| [#231](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/231) | `com.google.guava:guava` | [GHSA-xxph-c9ww-hj94](https://github.com/advisories/GHSA-xxph-c9ww-hj94), affects ≤ 33.7.1-jre | Viaduct's Java module plugin in `:modules:analytics`'s plugin graph; `jwks-rsa` through Ktor's JWT auth at runtime | 33.3.1-jre and 33.6.0-jre → 33.7.2-jre |
| [#230](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/230) | `io.opentelemetry:opentelemetry-api` | [GHSA-ccrj-gw8r-854m](https://github.com/advisories/GHSA-ccrj-gw8r-854m), affects ≤ 1.66.0 | tracy-core in `:modules:ai`, the application runtime, and the Kotlin plugin's tooling configurations | 1.62.0 → 1.67.0 |
| [#153](https://github.com/jtuchscherer/viaduct-blogging-app/security/dependabot/153) | `org.jetbrains.kotlin:kotlin-gradle-plugin` | [GHSA-r937-wjx7-w2jp](https://github.com/advisories/GHSA-r937-wjx7-w2jp), affects < 2.4.20-Beta1 | Root build classpath | Remains 2.3.21 |

The settings and root buildscript overrides already selected Guava 33.7.2-jre.
Viaduct's Java module plugin is applied only in the Java subprojects, so their
plugin graphs resolved their own Guava. The `allprojects` buildscript override now
forces Guava with Jackson. A runtime constraint lifts the copy from `jwks-rsa`,
which the earlier follow-up recorded as outside the affected ranges of #3 and #4
but which this advisory covers.

The OpenTelemetry catalog version drives both the BOM in `:modules:ai` and the
`allprojects` force. From 1.67.0, `opentelemetry-extension-kotlin` (a tracy-core
dependency) requires `kotlin-stdlib` 2.4.21 and imports `kotlin-bom` 2.4.21. That
moved kotlin-stdlib and kotlin-reflect in the application's runtime and test
classpaths from 2.3.21 to 2.4.21. With kotlin-reflect 2.4.21, all ten
`QueryFieldComplexityCalculatorTest` cases failed while creating MockK relaxed
mocks (`AssertionError: Different tree sizes of bounds`). The same tests pass on
the previous commit. A component metadata rule removes the Kotlin dependencies
from that one module, so the runtime returns to the compiler's Kotlin 2.3.21 and
no Kotlin artifact resolves above it.

Kotlin 2.4.21 with KSP 2.3.15 was tried for #153. Viaduct 3.0.0 rejects it during
configuration:

> Viaduct requires Kotlin version in the range [2.2, 2.3]. Found: 2.4.21.

The check (`ViaductModulePlugin.validateKotlinVersion`) has no opt-out, and
Viaduct's `main` branch still builds with Kotlin 2.3.21. #153 remains open.

GitHub Dependency Graph Gradle Plugin 1.4.1, run locally with the init scripts from
the pinned gradle/actions commit, produced 399 resolved coordinates. Guava appears
only as 33.7.2-jre and `opentelemetry-api` only as 1.67.0. The snapshot was not
submitted. Alert closure requires default-branch submission after merge.

The test audit found no application behavior change. Existing JWT and auth tests
exercise `jwks-rsa`, and the AI module tests use the OpenTelemetry SDK testing
exporter. The Clean Code audit reflowed one comment. The Guava version is kept in
both `gradle.properties` (plugin graphs, resolved before the catalog exists) and
the catalog (runtime), matching the Jackson pattern.

| Verification | Result |
|---|---|
| Gradle build including all five Detekt tasks | Passed |
| Backend unit/integration, all modules | 695 passed, 0 skipped, 0 failed |
| Frontend type-check, lint, unit | All checks passed; 134 tests |
| API/query | 167 passed |
| Browser E2E, Chromium and WebKit | 284 passed, no retries |
| Browser E2E, Firefox | Not run: Playwright's Firefox failed to launch on the test host (`sandbox_extension_issue_file_to_process ... Operation not permitted`, then a launch timeout; disabling Firefox's content sandbox left a `RenderCompositorSWGL` graphics failure). No frontend dependency changed. |

No alerts were dismissed manually.
