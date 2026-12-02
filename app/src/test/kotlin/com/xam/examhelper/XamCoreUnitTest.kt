package com.xam.examhelper

import com.xam.examhelper.data.ExamPaper
import com.xam.examhelper.data.ExamRepository
import com.xam.examhelper.data.ExamType
import com.xam.examhelper.data.NeetSyllabus
import com.xam.examhelper.data.PaperCategory
import com.xam.examhelper.data.Question
import com.xam.examhelper.ui.components.formatExamMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XamCoreUnitTest {

    @Test
    fun examTypes_haveExpectedSubjectsAndMarkingSchemes() {
        assertEquals(4, ExamType.NEET.correctMarks)
        assertEquals(1, ExamType.NEET.wrongPenalty)
        assertEquals(listOf("Physics", "Chemistry", "Botany", "Zoology"), ExamType.NEET.subjects)

        assertEquals(4, ExamType.JEE_MAIN.correctMarks)
        assertEquals(1, ExamType.JEE_MAIN.wrongPenalty)
        assertEquals(listOf("Physics", "Chemistry", "Mathematics"), ExamType.JEE_MAIN.subjects)

        assertEquals(4, ExamType.JEE_ADVANCED.correctMarks)
        assertEquals(1, ExamType.JEE_ADVANCED.wrongPenalty)

        assertEquals(1, ExamType.MHT_CET.correctMarks)
        assertEquals(0, ExamType.MHT_CET.wrongPenalty)
        assertEquals(listOf("Physics", "Chemistry", "Mathematics"), ExamType.MHT_CET.subjects)
    }

    @Test
    fun formatExamMath_convertsLatexSymbolsAndScripts() {
        val formatted = formatExamMath("E = \\sigma A t T^4 + \\frac{1}{2} k_B T")
        val text = formatted.text
        assertTrue(text.contains("σ"))
        assertTrue(text.contains("(1)/(2)"))
        assertTrue(text.contains("T4"))
        assertTrue(text.contains("kB"))
        assertTrue(formatted.spanStyles.isNotEmpty())
    }

    @Test
    fun syllabus_containsEngineeringMathematicsChapters() {
        val mathChapters = NeetSyllabus.chapters.filter { it.subject == "Mathematics" }
        assertEquals(22, mathChapters.size)
        assertTrue(mathChapters.any { it.name == "Quadratic Equations" })
        assertTrue(mathChapters.any { it.name == "Definite Integration" })
    }

    @Test
    fun trustworthyFilter_quarantinesInvalidAndMissingDiagramQuestions() {
        val base = Question(
            id = "q1",
            exam = "NEET",
            paperId = "neet_2025",
            year = 2025,
            questionNumber = 1,
            subject = "Physics",
            chapter = "Laws of Motion",
            question = "A block of mass 2 kg rests on a smooth horizontal table.",
            options = listOf("1 N", "2 N", "3 N", "4 N"),
            correctIndex = 1,
            solution = "F = ma",
        )
        assertTrue(ExamRepository.isTrustworthyQuestion(base))
        assertFalse(ExamRepository.isTrustworthyQuestion(base.copy(isQuarantined = true)))
        assertFalse(ExamRepository.isTrustworthyQuestion(base.copy(question = "Let f")))
        assertFalse(
            ExamRepository.isTrustworthyQuestion(
                base.copy(question = "Find current as shown in the figure below.", questionImage = null)
            )
        )
        assertTrue(
            ExamRepository.isTrustworthyQuestion(
                base.copy(question = "Find current as shown in the figure below.", questionImage = "circuit.png")
            )
        )
    }

    @Test
    fun multiKeyQuestion_acceptsAllKeyedOptions() {
        val q51 = Question(
            id = "neet_2025_q51_50",
            exam = "NEET",
            paperId = "neet_2025",
            year = 2025,
            questionNumber = 51,
            subject = "Chemistry",
            chapter = "Coordination Compounds",
            question = "Out of the following complex compounds, which will have minimum conductance?",
            options = listOf("[Co(NH3)6]Cl3", "[Co(NH3)5Cl]Cl", "[Co(NH3)3Cl3]", "[Co(NH3)4Cl2]"),
            correctIndex = 2,
            solution = "Both (3) and (4) are accepted.",
            acceptedIndices = listOf(2, 3),
        )
        assertFalse(q51.isCorrectOption(0))
        assertFalse(q51.isCorrectOption(1))
        assertTrue(q51.isCorrectOption(2))
        assertTrue(q51.isCorrectOption(3))
    }

    @Test
    fun paperCategory_distinguishesFullImportedAndOriginal() {
        val neetImported = ExamPaper("neet_2025", "NEET", "NEET 2025", 2025, 200, 176, isVerifiedComplete = false)
        val neetVerifiedFull = ExamPaper("neet_2025", "NEET", "NEET 2025", 2025, 200, 180, isVerifiedComplete = true)
        val original = ExamPaper("orig_jee_main_practice", "JEE_MAIN", "JEE Main Original Practice", 0, 30, 8)
        assertEquals(PaperCategory.IMPORTED_PRACTICE_SET, neetImported.category)
        assertEquals(PaperCategory.FULL_EXAM, neetVerifiedFull.category)
        assertEquals(PaperCategory.ORIGINAL_PRACTICE, original.category)
    }

    @Test
    fun trustworthyFilter_rejectsDuplicateOptionsAndDetectsKeyOnlySolutions() {
        val dupOptsQ = Question(
            id = "dup_opt_1",
            exam = "JEE_MAIN",
            paperId = "jee_main_2026_1",
            year = 2026,
            questionNumber = 1,
            subject = "Physics",
            chapter = "Units",
            question = "Which of the following pairs has the same dimensions?",
            options = listOf("A", "A", "B", "C"),
            correctIndex = 0,
            solution = "Official JEE Main 2025 Answer Key: Option (A).",
        )
        assertFalse(ExamRepository.isTrustworthyQuestion(dupOptsQ))
        assertTrue(dupOptsQ.isKeyOnlySolution())
        assertFalse(dupOptsQ.copy(solution = "For a long straight wire, B = μ₀I/(2πr).").isKeyOnlySolution())
    }
}
