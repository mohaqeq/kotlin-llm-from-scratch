# Progress

My progress through the curriculum. I update this file at the end of every session.
Agents: read [AGENTS.md](AGENTS.md) for the rules and [docs/WORKFLOW.md](docs/WORKFLOW.md) for the procedures.

## Current state and next action

- **Section:** ch01-s2 Element-wise operations and broadcasting is **in progress**. Steps 1-5 are green (tags
  `ch01-s2-step1-red` … `ch01-s2-step5-green`): `plus` for equal shapes (also views), `broadcastShapes`, and views
  with a stride of 0 in `Tensor.init`. `START.md`, the demo and a site page stub exist.
- **Local, not pushed:** the fixes of the review of 2026-12-28 (see the session log), unless the log says otherwise.
- **Next action:** step 6 of ch01-s2 (docs/WORKFLOW.md, section 2):
  1. Explain how broadcasting makes a view: a stretched dimension gets stride 0, so no value is copied.
  2. Write the RED test for `broadcastTo(vararg shape)`: a view with stride 0 in each stretched dimension.
  3. Then: `plus` broadcasts with `broadcastShapes` and `broadcastTo`; `minus`, `times`, `div` share one helper;
     operations with a scalar (`t * 2.0`). Then close the section (docs/WORKFLOW.md, section 3).
- **Open review points for the owner** (review of 2026-12-28):
  1. `Tensor.init` checks the reachable positions only for a view with a stride of 0. Other strides only need
     exactly `size` values, as in ch01-s1. So strides `[3, 2]` for shape `[2, 3]` with 6 values pass `init`, and
     `get(1, 2)` then throws `ArrayIndexOutOfBoundsException`. Decide: add the general check to ch01-s1 (one new
     ch01-s1 test), or keep it as it is.
  2. `maxPosition` in `init` can overflow `Int`: strides `[Int.MAX_VALUE]` for shape `[3]` give -2, and `init`
     accepts the tensor. Use `Long` or `Math.multiplyExact`/`addExact`. Write a RED test first.
  3. `Tensor.zeros(-2, 3)` throws `NegativeArraySizeException` before `init` can reject the shape.
  4. `contiguous()` makes a new `IntArray` for each element. Make one index array before the loop, or count the
     index like an odometer (AGENTS.md: no allocations in hot loops).
  5. `shape` and `strides` are public `IntArray`s. A caller can change them (`t.shape[0] = 100`), and `size` then
     is wrong. Options: copy them in the constructor, or document that callers must not change them.
  6. In the ch01-s1 starter, test 1 (`size`) also needs `contiguousStrides` (the default strides) and `init`. So a
     learner cannot make the tests green in the listed order. Tell the learner in `START.md`, or change the order.
  7. Site pages show the code of `main`, not the code of the step. The ch01-s1 page now shows the ch01-s2 checks in
     `init` (step 3) and `positionOf` in step 6. A `ref` option for `Snippet` (read a file at a git tag) would fix
     this for every section.
- **Owner's editor:** VS Code set up like IntelliJ (Kotlin by JetBrains, IntelliJ keymap, Islands Dark theme with
  IntelliJ colours, JetBrains Mono). The owner runs tests with the VS Code task "Tests: section (solution)".

Legend: `[x]` done (tests green, guide written, starter branch made), `[~]` in progress, `[ ]` not started.

## Setup

- [x] Repository, Gradle multi-module build, convention plugin (exercise/solution modes)
- [x] CI: solution tests, exercise sync check, starter verification
- [x] Site skeleton (Astro + Starlight) deployed to GitHub Pages
- [x] Formatting (Spotless + ktlint) and compiler warnings as errors
- [x] Agent-neutral docs: AGENTS.md, docs/PROJECT-BRIEF.md, docs/WORKFLOW.md, docs/DECISIONS.md
- [ ] Choose the final site theme ("Lab notebook" is active, with JetBrains Mono headings as on the blog; the other
      proposals were "Blueprint" and "Signal")

## Chapter 1 · Foundations (`core/`)

- [x] ch01-s1 Tensor basics
- [~] ch01-s2 Element-wise operations and broadcasting
- [ ] ch01-s3 Matrix multiplication and reductions
- [ ] ch01-s4 Reverse-mode autograd
- [ ] ch01-s5 Linear layer and SGD

## Chapter 2 · Tokenizer and data (`chapters/ch02-tokenizer/`)

- [ ] ch02-s1 Word-level tokenizer
- [ ] ch02-s2 Byte-pair encoding (checked against JTokkit)
- [ ] ch02-s3 Sliding-window sampling
- [ ] ch02-s4 Dataset and DataLoader
- [ ] ch02-s5 Token and positional embeddings

## Chapter 3 · Attention (`chapters/ch03-attention/`)

- [ ] ch03-s1 Simplified self-attention
- [ ] ch03-s2 Trainable self-attention
- [ ] ch03-s3 Causal mask and dropout
- [ ] ch03-s4 Multi-head attention

## Chapter 4 · GPT model (`chapters/ch04-gpt/`)

- [ ] ch04-s1 Layer normalization
- [ ] ch04-s2 GELU feed-forward network
- [ ] ch04-s3 Transformer block
- [ ] ch04-s4 Full GPT model
- [ ] ch04-s5 Parameter counting

## Chapter 5 · Training (`chapters/ch05-training/`)

- [ ] ch05-s1 Cross-entropy loss
- [ ] ch05-s2 AdamW
- [ ] ch05-s3 Training loop
- [ ] ch05-s4 Text generation
- [ ] ch05-s5 Saving and loading weights

## Chapter 6 · Bonus (`chapters/ch06-bonus/`)

- [ ] ch06-s1 Loading GPT-2 weights
- [ ] ch06-s2 Performance: parallel matmul and the Vector API
- [ ] ch06-s3 DJL comparison

## Final

- [ ] Blog post on mohaqeq.github.io (PR to the blog repo)

## Session log

### 2026-11-17

- Set up the repository, the build, CI and the site.
- Started ch01-s1. Step 1 is RED: `TensorBasicsTest > size is the product of all dimensions`.
- Next: I implement `Tensor.size` in `core/src/main/kotlin/llm/core/Tensor.kt`.

### 2026-11-18 to 2026-11-19

- ch01-s1 steps 1-9 green: size, scalar, length check, negative dimensions, overflow, strides, get, index checks, set, zeros/ones.
- Build fix: `main` is always the solution; exercise mode adds an `exerciseTest` source set (no task changes sources with the mode).
- Next: ch01-s1 views: reshape (shares data), transpose (swaps strides), contiguous, toString, property tests.

### 2026-11-19 to 2026-11-24

- ch01-s1 steps 10-14 green: reshape as a view, strides as a constructor parameter, transpose, contiguous, reshape of
  non-contiguous views, toString. Property tests added.
- The owner asked for the solutions of step 14 (toString) and of the property tests; the agent wrote them.
- Tooling: Spotless + ktlint (auto-format on local compile), compiler warnings as errors; detekt rejected (no stable
  release for Kotlin 2.4).
- Site: headings in JetBrains Mono, as on the owner's blog.
- Docs for any coding agent: AGENTS.md (rules), docs/ (brief, workflow, decisions).
- Next: close ch01-s1 (see "Current state and next action").

### 2026-11-24 to 2026-11-25

- Closed ch01-s1: `START.md`, a demo of the views, the `Snippet` site component, the guide page (TDD walkthrough of the
  14 steps), and the branch `start/ch01-s1`.
- VS Code set up like IntelliJ for the owner (extensions, keymap, theme, font, tasks, launch configurations). A secret
  gist holds the setup.
- Next: ch01-s2 (see "Current state and next action").

### 2026-11-24 to 2026-11-25

- ch01-s2 steps 1-5 green: `plus` for equal shapes and views, `broadcastShapes` (also with 0), stride-0 views.
- AGENTS.md: commit starters in the first-section state, watch CI after each push, keep algorithms efficient.

### 2026-12-28

- Review 1 of the repository. Fixes:
  - `verifyExercise` ran only the tests of its section, so "earlier sections pass" was never checked. Now it runs
    all tests of the chapter, and it fails when a test first hits the `TODO()` of a later section (D12).
  - The ch01-s2 region in `Tensor.init` was on the path of every test. All ch01-s1 tests failed in the ch01-s1 and
    ch01-s2 starters, and CI stayed green. Now only a view with a stride of 0 reaches the ch01-s2 region.
  - The step-5 test now also rejects a stride-0 view that reaches past the data. Before, the test only used
    row-major strides, so it did not test the new check.
  - AGENTS.md and CONTRIBUTING.md stated the marker rule in reverse. Corrected.
  - `-Psection=4` failed in every build, because chapter 6 has 3 sections. An unknown section such as `ch09-s1`
    passed with no check. Both fixed in `ChapterPlugin`.
  - The demo told the learner to run `startSection`, which deletes `src/exercise`. Now it names the test command.
  - Small doc fixes: Java to start Gradle, demo on the learner's code, `broadcastShapes` KDoc for 0, `core/README.md`.
- Next: decide the open review points, then step 6 of ch01-s2.
