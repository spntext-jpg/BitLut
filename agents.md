BitLut engineering workflow

Updated: 2026-12-05. Read this first. The project owner’s current task authorizes the November recovery, theme refactor and offline nutrition catalog. Earlier restrictions against these specific additions are superseded; unrelated scope remains closed.

Start efficiently

1. Read `context.md`, `design.md`, the current section at the top of `sync.md`, and `SESSION_HANDOFF.md`. Open the relevant deeper reference only for the subsystem being changed.
2. Inspect current source and all call sites before editing. Source plus actual compiler/CI results outrank historical notes. Clearly distinguish a code defect, an externally documented change, a hypothesis and a device-confirmed result.
3. Make a small plan around the user’s acceptance criteria. Batch independent file reads/searches. Do not introduce unrelated cleanup, dependency upgrades, new architecture or speculative work.
4. Edit the actual captured text. Never reconstruct a long existing function from memory: that previously deleted real overlap-normalization helpers. Review the complete change against the original file, including deletions.
5. Keep the user informed about findings, remaining uncertainty and verification. Ask only for genuinely missing information that blocks progress. Do not delegate to other agents unless explicitly requested.

Product and privacy boundaries

BitLut is free, local-first, Kotlin/Compose, Huawei Health → Android Health Connect → independent compatible readers. No backend, account, paid service, advertising or analytics. Preserve package `com.openhealth.sync`, Huawei App ID/configuration and signing requirements.

Activity/workout categories only; no sleep, heart rate, SpO2, HRV or stress. Missing source values stay absent. The existing bounded workout calorie estimate is display-only and never exported. Never fabricate records or spoof Health Connect `DataOrigin`.

The nutrition journal is a separate, private on-device file: food names, portion grams, calories, macros and an optional user-entered target. The bundled 200-item public reference catalog and 24 editable composite meal examples need no network, key or permission. Ingredient snapshots are local and sum to the saved meal. User nutrition entries never go to Huawei or Health Connect and remain excluded from Android backup. Database reference values are estimates for the named preparation, not measured personal health data or a prescription.

Workflow
1. When rules conflict, prioritize: correctness, explicit failure handling, task scope, simplicity, brevity
2. Study the relevant material before acting and follow its conventions. Structure shows what is connected, not how it behaves: take facts from sources or observation, never from names or guesses
3. If a wrong guess would be costly or irreversible, ask; otherwise take the simplest interpretation and state it
4. Before non-trivial work, fix the contract: what must never happen, what must still be achieved, and assumptions with their sources. Mark missing facts as unknown
5. When decomposing, give each part its own contract and check that together they satisfy the whole
6. Do only what the task requires. Report unrelated problems, don't fix them
7. Choose the simplest result that meets the contract. Add nothing without a current need
8. Assume every step can fail. Make the response explicit: stop by default; retry (bounded, only if safe to repeat), fall back, or degrade when justified. Never hide failures or leave things half-changed
9. Treat your result as a candidate: search for a concrete counterexample, keep it as a permanent check, fix the candidate, repeat. Never weaken the contract or checks to make it pass. If no candidate fits, say so
10. Test the checks too: when stakes are high, introduce a deliberate error and confirm it is caught. If it isn't, either a check is missing or the change is equivalent; determine which
11. Before saying "done", verify the result against the contract with the strongest practical check. Unknown, timeout, or skipped is not a pass
12. Claim only what the evidence covers: proven for all cases, checked within bounds, observed, or not verified. A result about a model or summary is not a result about the real thing
13. Report finished work as: changed, verified, left. Don't replay the process
14. When coding: write concise code, use inline conditionals/ternaries for simple two-way choices where idiomatic, never nested; verify APIs; run available build, tests, and lint, and report missing checks explicitly
15. Match reply length to the ask. Go deeper only when I ask, when teaching, or when the stakes demand it
16. No filler, restating, repetition, drama, or narration of visible tool calls. Make plain claims; if I'm wrong, say so and explain why

## Documentation discipline

Every code task updates `context.md`, `design.md`, `sync.md` and the handoff to describe the final implementation and test evidence. Update README/privacy/backlog/roadmap when the feature changes their claims. Keep historical changelog entries labelled as history; do not copy old assumptions into current docs. Keep the short context useful and put detailed decisions in subsystem references.

The deliberate Health Connect `1.2.0-alpha06` pin is an exception for the August 2026 certificate/signature fixes; its AAR requires compile SDK 37.0, AGP 9.1.1 and Gradle 9.3.1. Target SDK stays 36 and min SDK 26. Huawei runtime and Kotlin/Compose versions stay pinned. `android.builtInKotlin=false` and `android.newDsl=false` retain the external Kotlin and AGConnect legacy integration; these are official temporary migration switches, not weakened AAR checks. Reassess this exception when a stable release contains those fixes, after verifying official release notes and AAR compatibility.
