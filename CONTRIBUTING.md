# Contributing

Thank you for your interest. Read [HOW-TO-LEARN.md](HOW-TO-LEARN.md) first. It explains the exercise and solution folders.

## Rules for changes

1. Every behaviour starts with a failing test (red → green → refactor).
2. Mark the code that a learner writes with exercise markers (see below).
3. After you change `src/main`, run `./gradlew resetExercise` and commit the changed `src/exercise` files.
   CI fails if `src/exercise` is not the generated starter state.
4. Run `./gradlew build` and `./gradlew verifyExercise -Psection=<id>` for each section of the chapter that has tests.
   Then run `./gradlew resetExercise` without `-Psection`: the committed starter is the first section of each chapter.
5. Keep the code formatted. A local build formats `src/main` and `src/test` automatically (Spotless with ktlint,
   rules in `.editorconfig`). You can also run `./gradlew spotlessApply`. CI fails on unformatted code.
   Compiler warnings fail the build too.
6. Use conventional commit messages with the section as scope, for example `feat(ch03-s2): add causal mask`.

## Exercise markers

```kotlin
fun numel(): Int {
    // <exercise ch01-s1> Multiply all dimensions of the shape.
    return shape.fold(1) { acc, d -> acc * d }
    // </exercise>
}
```

In the starter of section `ch01-s1`, the generator replaces the region with
`TODO("ch01-s1: Multiply all dimensions of the shape.")`. A region of a later section, for example `ch01-s3`, becomes
a `TODO()` in the starters of `ch01-s3` and of all earlier sections. The starters of later sections keep the code,
because each starter contains the solution of all earlier sections.

Use `// <solution-only ch01-s1>` … `// </solution-only>` for code that must not appear in the starter at all,
for example a private helper of the solution. The generator removes it in the same starters.

A region must not be on the path of a test of an earlier section, for example in `init`. Its `TODO()` would break
the earlier tests. `./gradlew verifyExercise -Psection=<id>` runs all tests of the chapter and fails in this case.
