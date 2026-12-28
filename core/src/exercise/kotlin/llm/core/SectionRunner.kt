package llm.core

/**
 * Runs the demo of one section. When the code still has a TODO(), it prints
 * what is missing and how to start, and does not crash.
 */
fun runSection(id: String, title: String, body: () -> Unit) {
    println("== $id: $title ==")
    try {
        body()
    } catch (e: NotImplementedError) {
        println("TODO: " + (e.message ?: "").removePrefix("An operation is not implemented: "))
        // Not startSection: it resets src/exercise and deletes the learner's work.
        println("Make the tests green first: ./gradlew test -Pmode=exercise -Psection=$id")
    }
}
