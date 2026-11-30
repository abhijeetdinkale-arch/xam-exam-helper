package com.xam.examhelper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val symbolReplacements = listOf(
    "\\rightleftharpoons" to "⇌",
    "\\leftrightarrow" to "↔",
    "\\Leftrightarrow" to "⇔",
    "\\Rightarrow" to "⇒",
    "\\rightarrow" to "→",
    "\\leftarrow" to "←",
    "\\implies" to "⇒",
    "\\iff" to "⇔",
    "\\varepsilon" to "ε",
    "\\vartheta" to "θ",
    "\\varphi" to "φ",
    "\\varrho" to "ρ",
    "\\lambda" to "λ",
    "\\Lambda" to "Λ",
    "\\sigma" to "σ",
    "\\Sigma" to "Σ",
    "\\theta" to "θ",
    "\\Theta" to "Θ",
    "\\alpha" to "α",
    "\\beta" to "β",
    "\\gamma" to "γ",
    "\\Gamma" to "Γ",
    "\\delta" to "δ",
    "\\Delta" to "Δ",
    "\\Omega" to "Ω",
    "\\omega" to "ω",
    "\\mu" to "μ",
    "\\pi" to "π",
    "\\Pi" to "Π",
    "\\rho" to "ρ",
    "\\tau" to "τ",
    "\\phi" to "φ",
    "\\Phi" to "Φ",
    "\\psi" to "ψ",
    "\\Psi" to "Ψ",
    "\\chi" to "χ",
    "\\epsilon" to "ε",
    "\\eta" to "η",
    "\\nu" to "ν",
    "\\xi" to "ξ",
    "\\zeta" to "ζ",
    "\\kappa" to "κ",
    "\\times" to "×",
    "\\cdot" to "·",
    "\\div" to "÷",
    "\\pm" to "±",
    "\\mp" to "∓",
    "\\leq" to "≤",
    "\\le" to "≤",
    "\\geq" to "≥",
    "\\ge" to "≥",
    "\\neq" to "≠",
    "\\ne" to "≠",
    "\\approx" to "≈",
    "\\equiv" to "≡",
    "\\propto" to "∝",
    "\\sim" to "~",
    "\\simeq" to "≃",
    "\\cong" to "≅",
    "\\to" to "→",
    "\\infty" to "∞",
    "\\degree" to "°",
    "\\circ" to "°",
    "\\partial" to "∂",
    "\\nabla" to "∇",
    "\\hbar" to "ℏ",
    "\\ell" to "ℓ",
    "\\angle" to "∠",
    "\\perp" to "⊥",
    "\\parallel" to "∥",
    "\\triangle" to "△",
    "\\therefore" to "∴",
    "\\because" to "∵",
    "\\forall" to "∀",
    "\\exists" to "∃",
    "\\notin" to "∉",
    "\\in" to "∈",
    "\\subseteq" to "⊆",
    "\\subset" to "⊂",
    "\\cup" to "∪",
    "\\cap" to "∩",
    "\\emptyset" to "∅",
    "\\int" to "∫",
    "\\sum" to "∑",
    "\\prod" to "∏",
    "\\sin" to "sin",
    "\\cos" to "cos",
    "\\tan" to "tan",
    "\\cot" to "cot",
    "\\sec" to "sec",
    "\\csc" to "csc",
    "\\log" to "log",
    "\\ln" to "ln",
    "\\lim" to "lim",
    "\\max" to "max",
    "\\min" to "min",
    "\\exp" to "exp",
    "\\quad" to "  ",
    "\\qquad" to "   ",
    "\\," to " ",
    "\\;" to " ",
    "\\:" to " ",
    "\\!" to "",
    "\\left" to "",
    "\\right" to "",
    "\\{" to "{",
    "\\}" to "}",
    "\\%" to "%",
    "\\(" to "",
    "\\)" to "",
    "\\[" to "",
    "\\]" to "",
    "$$" to "",
    "$" to "",
)

private val wrapperCommands = listOf(
    "\\mathrm", "\\text", "\\textbf", "\\textit", "\\mathbf", "\\mathit",
    "\\operatorname", "\\displaystyle", "\\textstyle",
)

private fun readBracedArg(s: String, startIndex: Int): Pair<String, Int>? {
    var idx = startIndex
    while (idx < s.length && s[idx] == ' ') idx++
    if (idx >= s.length) return null
    if (s[idx] != '{') {
        return s[idx].toString() to (idx + 1)
    }
    var depth = 0
    var i = idx
    while (i < s.length) {
        when (s[i]) {
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) {
                    return s.substring(idx + 1, i) to (i + 1)
                }
            }
        }
        i++
    }
    return null
}

private fun preprocessLatex(raw: String, keepFracTokens: Boolean): String {
    var text = raw.replace("\\\\", "\n")

    // Unwrap formatting commands like \mathrm{...}, \text{...}
    wrapperCommands.forEach { cmd ->
        var pos = text.indexOf(cmd)
        while (pos >= 0) {
            val after = pos + cmd.length
            val arg = readBracedArg(text, after)
            if (arg != null && (after < text.length && (text[after] == '{' || text[after] == ' '))) {
                text = text.substring(0, pos) + arg.first + text.substring(arg.second)
                pos = text.indexOf(cmd, pos)
            } else {
                text = text.removeRange(pos, after)
                pos = text.indexOf(cmd, pos)
            }
        }
    }

    // Handle \vec{x}, \hat{i}, \bar{x}, \overline{x}
    listOf("\\overline" to "\u0304", "\\bar" to "\u0304", "\\hat" to "\u0302", "\\vec" to "\u20D7").forEach { (cmd, comb) ->
        var pos = text.indexOf(cmd)
        while (pos >= 0) {
            val arg = readBracedArg(text, pos + cmd.length)
            if (arg != null) {
                val inner = arg.first.trim()
                val decorated = if (inner.length == 1) "$inner$comb" else inner
                text = text.substring(0, pos) + decorated + text.substring(arg.second)
            } else {
                break
            }
            pos = text.indexOf(cmd, pos + 1)
        }
    }

    // Handle \sqrt[n]{x} and \sqrt{x}
    var sqPos = text.indexOf("\\sqrt")
    while (sqPos >= 0) {
        var after = sqPos + 5
        var rootPrefix = ""
        if (after < text.length && text[after] == '[') {
            val closeBracket = text.indexOf(']', after + 1)
            if (closeBracket > after) {
                rootPrefix = "^${text.substring(after + 1, closeBracket)}"
                after = closeBracket + 1
            }
        }
        val arg = readBracedArg(text, after)
        if (arg != null) {
            val inner = arg.first.trim()
            val formatted = if (inner.length <= 2 && !inner.contains(" ")) {
                "${rootPrefix}√$inner"
            } else {
                "${rootPrefix}√($inner)"
            }
            text = text.substring(0, sqPos) + formatted + text.substring(arg.second)
        } else {
            text = text.substring(0, sqPos) + "√" + text.substring(after)
        }
        sqPos = text.indexOf("\\sqrt", sqPos + 1)
    }

    // Normalize \dfrac / \tfrac -> \frac
    text = text.replace("\\dfrac", "\\frac").replace("\\tfrac", "\\frac")

    if (!keepFracTokens) {
        var fPos = text.indexOf("\\frac")
        while (fPos >= 0) {
            val num = readBracedArg(text, fPos + 5)
            val den = if (num != null) readBracedArg(text, num.second) else null
            if (num != null && den != null) {
                val rep = "(${num.first})/(${den.first})"
                text = text.substring(0, fPos) + rep + text.substring(den.second)
                fPos = text.indexOf("\\frac", fPos + 1)
            } else {
                break
            }
        }
    }

    symbolReplacements.forEach { (from, to) ->
        if (text.contains(from)) text = text.replace(from, to)
    }

    return text
}

private fun AnnotatedString.Builder.appendFormattedMathSpan(text: String, baseFontSize: TextUnit = 14.sp) {
    val scriptSize = (baseFontSize.value * 0.74f).sp
    var i = 0
    while (i < text.length) {
        val ch = text[i]
        if ((ch == '^' || ch == '_') && i + 1 < text.length) {
            val shift = if (ch == '^') BaselineShift.Superscript else BaselineShift.Subscript
            val next = text[i + 1]
            if (next == '{') {
                var depth = 0
                var close = -1
                var j = i + 1
                while (j < text.length) {
                    if (text[j] == '{') depth++
                    else if (text[j] == '}') {
                        depth--
                        if (depth == 0) {
                            close = j
                            break
                        }
                    }
                    j++
                }
                if (close > i + 2) {
                    val inner = text.substring(i + 2, close)
                    pushStyle(SpanStyle(baselineShift = shift, fontSize = scriptSize))
                    append(inner)
                    pop()
                    i = close + 1
                    continue
                }
            } else if (next.isLetterOrDigit() || next == '-' || next == '+') {
                var end = i + 2
                while (end < text.length && (text[end].isDigit() || (ch == '^' && text[end] == '-'))) {
                    end++
                }
                val inner = text.substring(i + 1, end)
                pushStyle(SpanStyle(baselineShift = shift, fontSize = scriptSize))
                append(inner)
                pop()
                i = end
                continue
            }
        }
        if (ch == '{' || ch == '}') {
            i++
            continue
        }
        append(ch)
        i++
    }
}

/**
 * Formats common LaTeX/math and chemical notation (superscripts, subscripts,
 * fractions, and Greek symbols) into a clean Compose AnnotatedString.
 */
fun formatExamMath(raw: String): AnnotatedString {
    if (raw.isEmpty()) return AnnotatedString("")
    val text = preprocessLatex(raw, keepFracTokens = false)
    return buildAnnotatedString {
        appendFormattedMathSpan(text, baseFontSize = 14.sp)
    }
}

private data class FractionPart(
    val id: String,
    val numerator: String,
    val denominator: String,
)

/**
 * Renders exam math text with real stacked vertical fractions (using InlineTextContent),
 * superscripts/subscripts, square roots, and Greek/physics symbols.
 */
@Composable
fun ExamMathText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = 22.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val parsed = remember(text, fontSize) {
        val pre = preprocessLatex(text, keepFracTokens = true)
        val fractions = mutableListOf<FractionPart>()
        val annotated = buildAnnotatedString {
            var cursor = 0
            while (cursor < pre.length) {
                val fPos = pre.indexOf("\\frac", cursor)
                if (fPos < 0) {
                    appendFormattedMathSpan(pre.substring(cursor), baseFontSize = fontSize)
                    break
                }
                if (fPos > cursor) {
                    appendFormattedMathSpan(pre.substring(cursor, fPos), baseFontSize = fontSize)
                }
                val num = readBracedArg(pre, fPos + 5)
                val den = if (num != null) readBracedArg(pre, num.second) else null
                if (num != null && den != null) {
                    val id = "frac_${fractions.size}"
                    fractions.add(FractionPart(id, num.first, den.first))
                    appendInlineContent(id, "[${num.first}/${den.first}]")
                    cursor = den.second
                } else {
                    append("\\frac")
                    cursor = fPos + 5
                }
            }
        }
        annotated to fractions
    }

    val (annotated, fractions) = parsed
    val inlineContent = remember(fractions, color, fontSize) {
        val fracFontSize = (fontSize.value * 0.72f).sp
        fractions.associate { frac ->
            val maxLen = maxOf(frac.numerator.length, frac.denominator.length).coerceAtLeast(1)
            val widthSp = (maxLen * fracFontSize.value * 0.62f + 10f).coerceIn(22f, 140f).sp
            frac.id to InlineTextContent(
                placeholder = Placeholder(
                    width = widthSp,
                    height = (fontSize.value * 2.05f).sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 18.dp)
                        .padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = formatExamMath(frac.numerator),
                        color = color,
                        fontSize = fracFontSize,
                        lineHeight = fracFontSize * 1.15f,
                        fontWeight = fontWeight,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp)
                            .height(1.dp)
                            .background(if (color == Color.Unspecified) Color(0xFF1C1917) else color.copy(alpha = 0.75f)),
                    )
                    Text(
                        text = formatExamMath(frac.denominator),
                        color = color,
                        fontSize = fracFontSize,
                        lineHeight = fracFontSize * 1.15f,
                        fontWeight = fontWeight,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    Text(
        text = annotated,
        inlineContent = inlineContent,
        color = color,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow,
        style = LocalTextStyle.current.merge(TextStyle(fontSize = fontSize, lineHeight = lineHeight)),
        modifier = modifier,
    )
}
