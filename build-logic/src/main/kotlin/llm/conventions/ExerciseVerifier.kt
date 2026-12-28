package llm.conventions

import org.gradle.api.GradleException
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Reads the JUnit XML results of a test run on a starter state and checks the rules:
 *
 * - Tests of earlier sections pass (the starter has their solution). So no TODO() of a later
 *   section may be on the path of an earlier test, for example in `init`.
 * - Tests of the target section fail, and only with NotImplementedError (from TODO()),
 *   directly or as the cause of an assertion error. The first TODO() is one of the target section.
 *   At least one of them fails, so the exercise is not solved already.
 * - Tests of later sections pass or fail with NotImplementedError.
 */
object ExerciseVerifier {
    private const val TODO_ERROR = "kotlin.NotImplementedError"
    private val sectionOfClass = Regex("""^llm\.ch(\d{2})\.s(\d+)\.""")

    /** StarterGenerator writes `TODO("chNN-sM: hint")`; Kotlin adds the prefix of NotImplementedError. */
    private val generatedTodo =
        Regex("""${Regex.escape(TODO_ERROR)}: An operation is not implemented: (ch\d{2}-s\d+):""")

    private data class Case(
        val className: String,
        val name: String,
        val failureType: String?,
        val failureText: String,
        val skipped: Boolean,
    ) {
        /** TODO() failed here: directly, or as the cause of an assertion error (for example in shouldThrow). */
        val isTodo: Boolean
            get() = failureType == TODO_ERROR || "Caused by: $TODO_ERROR" in failureText

        /** The section in the message of the first generated TODO(), for example `ch01-s2`; null if none. */
        val todoSection: String?
            get() = generatedTodo.find(failureText)?.groupValues?.get(1)
    }

    fun verify(resultsDir: File, target: SectionId) {
        val cases = readCases(resultsDir)
        if (cases.isEmpty()) throw GradleException("No test results in $resultsDir for $target")

        val problems = mutableListOf<String>()
        var targetFailures = 0
        for (c in cases.filterNot { it.skipped }) {
            val m = sectionOfClass.find(c.className) ?: continue
            val section = SectionId(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            val label = "${c.className} > ${c.name}"
            when {
                section < target && c.failureType != null ->
                    problems += "$label: earlier section must pass in the starter, but failed with ${c.failureType}"

                section == target && c.failureType != null && !c.isTodo ->
                    problems += "$label: must fail only with $TODO_ERROR, but failed with ${c.failureType}"

                // A TODO() of a later section is on the path: the learner cannot finish the target section alone.
                section == target && c.isTodo && c.todoSection.let { it != null && it != target.toString() } ->
                    problems += "$label: fails with the TODO() of ${c.todoSection}, not of $target"

                section > target && c.failureType != null && !c.isTodo ->
                    problems += "$label: later section failed with ${c.failureType}"
            }
            if (section == target && c.failureType != null && c.isTodo) targetFailures++
        }
        if (targetFailures == 0) problems += "No test of $target fails: the starter state looks solved already."
        if (problems.isNotEmpty()) {
            throw GradleException("Starter state of $target is wrong:\n" + problems.joinToString("\n") { "  - $it" })
        }
        println(
            "OK: starter state of $target compiles, earlier sections pass, $targetFailures test(s) fail with TODO().",
        )
    }

    private fun readCases(dir: File): List<Case> {
        val factory = DocumentBuilderFactory.newInstance()
        return dir.listFiles { f -> f.name.startsWith("TEST-") && f.name.endsWith(".xml") }.orEmpty().flatMap { file ->
            val doc = factory.newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName("testcase")
            (0 until nodes.length).map { idx ->
                val el = nodes.item(idx) as org.w3c.dom.Element
                val failure = (
                    el.getElementsByTagName("failure").item(0)
                        ?: el.getElementsByTagName("error").item(0)
                    ) as org.w3c.dom.Element?
                Case(
                    className = el.getAttribute("classname"),
                    name = el.getAttribute("name"),
                    failureType = failure?.getAttribute("type")?.ifBlank { "unknown" },
                    failureText = failure?.textContent.orEmpty(),
                    skipped = el.getElementsByTagName("skipped").length > 0,
                )
            }
        }
    }
}
