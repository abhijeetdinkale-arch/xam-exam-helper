package com.xam.examhelper.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Renders a unique 32x32 multi-accent pixel-art illustration tailored to each chapter topic.
 * Legend in grids:
 *   '#' -> primary brand tint
 *   '*' -> warm accent (coral/amber)
 *   '+' -> cool accent (cyan/slate)
 */
@Composable
fun PixelChapterIcon(
    subject: String,
    chapter: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val grid = resolveChapterGrid(subject, chapter)
    val warmAccent = Color(0xFFF97316)
    val coolAccent = Color(0xFF0EA5E9)

    Canvas(modifier = modifier) {
        val rows = grid.size
        val cols = grid[0].length
        val cellW = size.width / cols
        val cellH = size.height / rows
        val cellSize = Size(cellW + 0.4f, cellH + 0.4f)

        for (r in 0 until rows) {
            val row = grid[r]
            for (c in 0 until cols) {
                val ch = row[c]
                if (ch == '.') continue
                val color = when (ch) {
                    '*' -> warmAccent
                    '+' -> coolAccent
                    else -> tint
                }
                drawRect(
                    color = color,
                    topLeft = Offset(c * cellW, r * cellH),
                    size = cellSize,
                )
            }
        }
    }
}

private fun resolveChapterGrid(subject: String, chapter: String): List<String> {
    val c = chapter.lowercase()
    return when {
        // Physics Mechanics
        "laws of motion" in c || "friction" in c -> INCLINED_PLANE_32
        "oscillation" in c || "shm" in c -> PENDULUM_32
        "current electricity" in c -> CIRCUIT_32
        "kinematics" in c || "motion in" in c -> PROJECTILE_32
        "work" in c || "collision" in c || "com" in c -> SPRING_BLOCK_32
        "rotational" in c -> ROTATION_WHEEL_32
        "gravitation" in c -> ORBIT_PLANET_32
        "fluid" in c || "solid" in c || "matter" in c -> BEAKER_FLUID_32
        "thermo" in c || "ktg" in c || "thermal" in c -> THERMO_PISTON_32
        "wave" in c && "optics" !in c && "em" !in c -> SINE_WAVE_32
        "electrostatic" in c || "capacitance" in c -> CHARGES_FIELD_32
        "magnet" in c || "emi" in c || "ac " in c -> MAGNET_FLUX_32
        "optics" in c || "em wave" in c -> PRISM_RAYS_32
        "modern" in c || "atomic" in c || "nuclear" in c || "dual" in c -> BOHR_ATOM_32
        "semiconductor" in c -> LOGIC_GATE_32
        "unit" in c || "dimension" in c || "experimental" in c -> RULER_SCALE_32

        // Chemistry
        "goc" in c || "hydrocarbon" in c || "haloalkane" in c || "alcohol" in c ||
            "aldehyde" in c || "ketone" in c || "carboxylic" in c || "amine" in c ||
            "biomolecule" in c -> BENZENE_32
        "electrochem" in c || "solution" in c || "kinetic" in c || "equilibrium" in c ||
            "mole" in c || "redox" in c -> GALVANIC_CELL_32
        "coordination" in c || "bonding" in c || "block" in c || "periodic" in c ||
            "atomic" in c -> LATTICE_32

        // Mathematics
        "integr" in c || "area" in c || "differential" in c || "limit" in c || "derivative" in c -> INTEGRAL_CURVE_32
        "matric" in c || "determinant" in c -> MATRIX_32
        "vector" in c || "3d" in c -> VECTOR_3D_32
        "conic" in c || "circle" in c || "straight line" in c -> CONIC_32
        "probab" in c || "statistic" in c || "permutation" in c || "sequence" in c ||
            "binomial" in c || "quadratic" in c || "complex" in c || "set" in c ||
            "trig" in c || "linear" in c -> CHART_BELL_32

        // Biology
        "molecular" in c || "inheritance" in c || "biotech" in c || "reproduction" in c ||
            "evolution" in c -> DNA_HELIX_32
        "cell" in c || "photosynthesis" in c || "plant" in c || "ecosystem" in c ||
            "biodiversity" in c || "living" in c || "bio class" in c -> LEAF_CELL_32
        "breathing" in c || "body fluid" in c || "excretion" in c || "locomotion" in c ||
            "neural" in c || "chemical coord" in c || "health" in c || "animal" in c ||
            "structural" in c || "microbe" in c || "organism" in c -> PULSE_HEART_32

        // Subject fallback
        subject.equals("Physics", ignoreCase = true) -> BOHR_ATOM_32
        subject.equals("Chemistry", ignoreCase = true) -> BENZENE_32
        subject.equals("Mathematics", ignoreCase = true) -> INTEGRAL_CURVE_32
        subject.equals("Botany", ignoreCase = true) -> LEAF_CELL_32
        else -> DNA_HELIX_32
    }
}

private fun makeGrid(block: (Array<CharArray>) -> Unit): List<String> {
    val buf = Array(32) { CharArray(32) { '.' } }
    block(buf)
    return buf.map { String(it) }
}

private fun drawLine(buf: Array<CharArray>, x0: Int, y0: Int, x1: Int, y1: Int, ch: Char, thick: Boolean = false) {
    val steps = maxOf(abs(x1 - x0), abs(y1 - y0), 1)
    for (i in 0..steps) {
        val x = (x0 + (x1 - x0) * i.toFloat() / steps).roundToInt()
        val y = (y0 + (y1 - y0) * i.toFloat() / steps).roundToInt()
        if (x in 0..31 && y in 0..31) buf[y][x] = ch
        if (thick) {
            if (x + 1 in 0..31 && y in 0..31) buf[y][x + 1] = ch
            if (x in 0..31 && y + 1 in 0..31) buf[y + 1][x] = ch
        }
    }
}

private fun drawCircle(buf: Array<CharArray>, cx: Double, cy: Double, r: Double, ch: Char, fill: Boolean = false) {
    for (y in 0..31) {
        for (x in 0..31) {
            val d = sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy))
            if (fill && d <= r) buf[y][x] = ch
            else if (!fill && abs(d - r) <= 0.75) buf[y][x] = ch
        }
    }
}

// 1. Inclined plane + coral block + force arrows
private val INCLINED_PLANE_32 = makeGrid { b ->
    drawLine(b, 2, 27, 29, 27, '#', true)
    drawLine(b, 29, 9, 29, 27, '#', true)
    drawLine(b, 2, 27, 29, 9, '#', true)
    // Block on ramp
    for (y in 12..18) for (x in 11..17) {
        if ((x - 14) + (y - 15) in -4..4 && (x - 14) - (y - 15) in -4..4) b[y][x] = '*'
    }
    // Gravity arrow down & normal arrow up-left
    drawLine(b, 14, 18, 14, 24, '+')
    b[23][13] = '+'; b[23][15] = '+'
    drawLine(b, 16, 13, 21, 10, '#')
    b[10][19] = '#'; b[11][21] = '#'
}

// 2. Pendulum with 3 positions + orange arc
private val PENDULUM_32 = makeGrid { b ->
    for (x in 3..28) { b[2][x] = '#'; b[3][x] = '#' }
    for (x in 11..20) { b[4][x] = '+'; b[5][x] = '+' }
    drawLine(b, 15, 5, 6, 22, '+')
    drawLine(b, 15, 5, 15, 25, '+')
    drawLine(b, 15, 5, 25, 22, '+')
    drawCircle(b, 6.0, 22.0, 2.3, '#', fill = true)
    drawCircle(b, 15.5, 25.0, 2.5, '#', fill = true)
    drawCircle(b, 25.0, 22.0, 2.3, '#', fill = true)
    // Swing arc
    for (deg in 55..125 step 4) {
        val rad = deg * PI / 180.0
        val x = (15.5 + 23.0 * cos(rad)).roundToInt()
        val y = (5.0 + 23.0 * sin(rad)).roundToInt()
        if (x in 0..31 && y in 0..31) b[y][x] = '*'
    }
}

// 3. Electric circuit: resistor, bulb, battery, switch
private val CIRCUIT_32 = makeGrid { b ->
    // Top wire + resistor zigzag
    drawLine(b, 5, 6, 10, 6, '#')
    drawLine(b, 10, 6, 12, 3, '*')
    drawLine(b, 12, 3, 15, 9, '*')
    drawLine(b, 15, 9, 18, 3, '*')
    drawLine(b, 18, 3, 21, 9, '*')
    drawLine(b, 21, 9, 23, 6, '*')
    drawLine(b, 23, 6, 27, 6, '#')
    // Left wire + bulb
    drawLine(b, 5, 6, 5, 12, '+')
    drawCircle(b, 5.0, 15.5, 3.0, '*')
    drawLine(b, 5, 19, 5, 26, '+')
    // Right wire + battery
    drawLine(b, 27, 6, 27, 13, '+')
    drawLine(b, 24, 13, 30, 13, '#', true)
    drawLine(b, 25, 17, 29, 17, '#', true)
    drawLine(b, 27, 18, 27, 26, '+')
    // Bottom wire + switch
    drawLine(b, 5, 26, 12, 26, '+')
    drawLine(b, 12, 26, 19, 22, '*')
    drawLine(b, 20, 26, 27, 26, '+')
}

// 4. Projectile motion parabola
private val PROJECTILE_32 = makeGrid { b ->
    drawLine(b, 4, 4, 4, 27, '+')
    drawLine(b, 4, 27, 29, 27, '+')
    for (x in 5..27) {
        val t = (x - 16) / 11.0
        val y = (8 + 18 * t * t).roundToInt()
        if (y in 4..27) {
            b[y][x] = '#'
            if (y + 1 <= 27) b[y + 1][x] = '#'
        }
    }
    drawCircle(b, 16.0, 8.0, 2.0, '*', fill = true)
}

// 5. Spring + Block
private val SPRING_BLOCK_32 = makeGrid { b ->
    drawLine(b, 3, 7, 3, 24, '+', true)
    var sx = 4
    var sy = 15
    for (i in 0..5) {
        val nx = sx + 3
        val ny = if (i % 2 == 0) 11 else 19
        drawLine(b, sx, sy, nx, ny, '#')
        sx = nx; sy = ny
    }
    for (y in 10..21) for (x in 22..29) b[y][x] = '*'
}

// 6. Spinning wheel / Rotational motion
private val ROTATION_WHEEL_32 = makeGrid { b ->
    drawCircle(b, 15.5, 15.5, 11.0, '#')
    drawCircle(b, 15.5, 15.5, 10.0, '#')
    drawCircle(b, 15.5, 15.5, 2.5, '*', fill = true)
    drawLine(b, 15, 5, 15, 26, '+')
    drawLine(b, 5, 15, 26, 15, '+')
    b[4][19] = '*'; b[5][21] = '*'; b[6][20] = '*'
}

// 7. Gravitation: Planet & Orbit
private val ORBIT_PLANET_32 = makeGrid { b ->
    drawCircle(b, 15.5, 15.5, 5.2, '*', fill = true)
    for (deg in 0 until 360 step 3) {
        val t = deg * PI / 180.0
        val lx = 13.5 * cos(t)
        val ly = 5.5 * sin(t)
        val rad = -25.0 * PI / 180.0
        val x = (15.5 + lx * cos(rad) - ly * sin(rad)).roundToInt()
        val y = (15.5 + lx * sin(rad) + ly * cos(rad)).roundToInt()
        if (x in 0..31 && y in 0..31) b[y][x] = '#'
    }
    drawCircle(b, 26.0, 10.0, 2.0, '+', fill = true)
}

// 8. Beaker & Fluid
private val BEAKER_FLUID_32 = makeGrid { b ->
    drawLine(b, 8, 5, 8, 27, '#', true)
    drawLine(b, 23, 5, 23, 27, '#', true)
    drawLine(b, 8, 27, 23, 27, '#', true)
    for (y in 16..26) for (x in 9..22) b[y][x] = '+'
    for (x in 9..22) b[16][x] = '*'
    b[12][13] = '*'; b[10][18] = '*'
}

// 9. Thermodynamics / Piston
private val THERMO_PISTON_32 = makeGrid { b ->
    drawLine(b, 7, 6, 7, 27, '#', true)
    drawLine(b, 24, 6, 24, 27, '#', true)
    drawLine(b, 7, 27, 24, 27, '#', true)
    for (y in 12..14) for (x in 8..23) b[y][x] = '+'
    drawLine(b, 15, 3, 15, 12, '+', true)
    // Flame/heat dots below
    for (x in 11..20 step 3) { b[29][x] = '*'; b[30][x] = '*' }
    b[21][12] = '*'; b[19][17] = '*'; b[23][19] = '*'
}

// 10. Sine wave
private val SINE_WAVE_32 = makeGrid { b ->
    drawLine(b, 2, 16, 29, 16, '+')
    for (x in 3..28) {
        val y = (16 - 9 * sin((x - 3) * 2 * PI / 13.0)).roundToInt()
        if (y in 2..29) {
            b[y][x] = '#'
            if (y + 1 <= 29) b[y + 1][x] = '#'
        }
    }
    drawCircle(b, 6.0, 7.0, 1.5, '*', fill = true)
    drawCircle(b, 19.0, 7.0, 1.5, '*', fill = true)
}

// 11. Electrostatics: + and - charges with field lines
private val CHARGES_FIELD_32 = makeGrid { b ->
    drawCircle(b, 8.0, 16.0, 4.0, '*', fill = true)
    drawCircle(b, 24.0, 16.0, 4.0, '+', fill = true)
    drawLine(b, 12, 16, 20, 16, '#')
    for (x in 10..22) {
        val t = (x - 16) / 6.0
        val y1 = (7 + 6 * t * t).roundToInt()
        val y2 = (25 - 6 * t * t).roundToInt()
        if (y1 in 0..31) b[y1][x] = '#'
        if (y2 in 0..31) b[y2][x] = '#'
    }
}

// 12. Magnet & Flux
private val MAGNET_FLUX_32 = makeGrid { b ->
    for (y in 12..19) for (x in 5..15) b[y][x] = '*'
    for (y in 12..19) for (x in 16..26) b[y][x] = '+'
    for (x in 6..25) {
        val t = (x - 15.5) / 10.0
        val y1 = (5 + 6 * t * t).roundToInt()
        val y2 = (26 - 6 * t * t).roundToInt()
        if (y1 in 0..31) b[y1][x] = '#'
        if (y2 in 0..31) b[y2][x] = '#'
    }
}

// 13. Prism & Light Rays
private val PRISM_RAYS_32 = makeGrid { b ->
    drawLine(b, 16, 6, 7, 25, '#', true)
    drawLine(b, 16, 6, 25, 25, '#', true)
    drawLine(b, 7, 25, 25, 25, '#', true)
    drawLine(b, 2, 19, 11, 16, '*')
    drawLine(b, 20, 15, 30, 12, '*')
    drawLine(b, 21, 17, 30, 18, '+')
    drawLine(b, 22, 19, 30, 23, '#')
}

// 14. Bohr Atom
private val BOHR_ATOM_32 = makeGrid { b ->
    drawCircle(b, 15.5, 15.5, 3.0, '*', fill = true)
    drawCircle(b, 15.5, 15.5, 8.0, '#')
    drawCircle(b, 15.5, 15.5, 13.0, '+')
    drawCircle(b, 23.5, 15.5, 1.8, '*', fill = true)
    drawCircle(b, 15.5, 2.5, 1.8, '*', fill = true)
}

// 15. Logic Gate / Semiconductor
private val LOGIC_GATE_32 = makeGrid { b ->
    drawLine(b, 3, 11, 9, 11, '+', true)
    drawLine(b, 3, 20, 9, 20, '+', true)
    drawLine(b, 9, 7, 9, 24, '#', true)
    drawLine(b, 9, 7, 17, 7, '#', true)
    drawLine(b, 9, 24, 17, 24, '#', true)
    drawCircle(b, 17.0, 15.5, 8.5, '#')
    drawLine(b, 26, 15, 30, 15, '*', true)
}

// 16. Precision Ruler / Units
private val RULER_SCALE_32 = makeGrid { b ->
    for (x in 3..28) { b[10][x] = '#'; b[21][x] = '#' }
    for (y in 10..21) { b[y][3] = '#'; b[y][28] = '#' }
    for (x in 6..26 step 3) {
        val len = if (x % 6 == 0) 6 else 4
        drawLine(b, x, 11, x, 11 + len, '*')
    }
}

// 17. Benzene Ring
private val BENZENE_32 = makeGrid { b ->
    val pts = listOf(16 to 4, 26 to 10, 26 to 21, 16 to 27, 6 to 21, 6 to 10)
    for (i in pts.indices) {
        val p1 = pts[i]
        val p2 = pts[(i + 1) % pts.size]
        drawLine(b, p1.first, p1.second, p2.first, p2.second, '#', true)
    }
    drawCircle(b, 16.0, 15.5, 5.5, '*')
}

// 18. Galvanic Cell / Beakers
private val GALVANIC_CELL_32 = makeGrid { b ->
    drawLine(b, 4, 11, 4, 27, '#'); drawLine(b, 13, 11, 13, 27, '#'); drawLine(b, 4, 27, 13, 27, '#')
    drawLine(b, 19, 11, 19, 27, '#'); drawLine(b, 28, 11, 28, 27, '#'); drawLine(b, 19, 27, 28, 27, '#')
    for (y in 18..26) { for (x in 5..12) b[y][x] = '+'; for (x in 20..27) b[y][x] = '+' }
    drawLine(b, 10, 15, 10, 8, '*'); drawLine(b, 10, 8, 22, 8, '*'); drawLine(b, 22, 8, 22, 15, '*')
}

// 19. Crystal Lattice / Molecular complex
private val LATTICE_32 = makeGrid { b ->
    drawLine(b, 16, 6, 16, 26, '+')
    drawLine(b, 6, 16, 26, 16, '+')
    drawLine(b, 9, 9, 23, 23, '+')
    drawLine(b, 23, 9, 9, 23, '+')
    drawCircle(b, 16.0, 16.0, 3.2, '*', fill = true)
    listOf(16 to 6, 16 to 26, 6 to 16, 26 to 16, 9 to 9, 23 to 23).forEach { (x, y) ->
        drawCircle(b, x.toDouble(), y.toDouble(), 2.0, '#', fill = true)
    }
}

// 20. Integral / Area Under Curve
private val INTEGRAL_CURVE_32 = makeGrid { b ->
    drawLine(b, 4, 4, 4, 27, '+')
    drawLine(b, 4, 27, 29, 27, '+')
    for (x in 6..26) {
        val t = (x - 16) / 10.0
        val y = (8 + 14 * t * t).roundToInt()
        for (fy in y..26) if (x in 10..22) b[fy][x] = '*'
        b[y][x] = '#'; if (y + 1 <= 27) b[y + 1][x] = '#'
    }
}

// 21. Matrix 3x3
private val MATRIX_32 = makeGrid { b ->
    drawLine(b, 5, 5, 5, 26, '#', true); drawLine(b, 5, 5, 9, 5, '#'); drawLine(b, 5, 26, 9, 26, '#')
    drawLine(b, 26, 5, 26, 26, '#', true); drawLine(b, 22, 5, 26, 5, '#'); drawLine(b, 22, 26, 26, 26, '#')
    for (r in listOf(9, 15, 21)) for (c in listOf(10, 16, 21)) {
        drawCircle(b, c.toDouble(), r.toDouble(), 1.4, if (r == c - 1 || (r == 9 && c == 10)) '*' else '+', fill = true)
    }
}

// 22. Vector 3D
private val VECTOR_3D_32 = makeGrid { b ->
    drawLine(b, 14, 18, 14, 4, '+')
    drawLine(b, 14, 18, 28, 18, '+')
    drawLine(b, 14, 18, 5, 27, '+')
    drawLine(b, 14, 18, 25, 7, '*', true)
    b[7][22] = '*'; b[8][25] = '*'; b[10][25] = '*'
}

// 23. Conic Section
private val CONIC_32 = makeGrid { b ->
    drawLine(b, 3, 16, 29, 16, '+')
    drawLine(b, 16, 3, 16, 29, '+')
    for (y in 4..28) {
        val dy = (y - 16) / 6.0
        val x = (8 + dy * dy * 3.0).roundToInt()
        if (x in 4..28) { b[y][x] = '#'; if (x + 1 <= 28) b[y][x + 1] = '#' }
    }
    drawCircle(b, 12.0, 16.0, 1.8, '*', fill = true)
}

// 24. Bar Chart & Trend
private val CHART_BELL_32 = makeGrid { b ->
    drawLine(b, 3, 27, 29, 27, '+')
    val heights = listOf(8, 15, 21, 13, 18)
    heights.forEachIndexed { idx, h ->
        val x0 = 5 + idx * 5
        for (y in (27 - h)..26) for (x in x0..(x0 + 2)) b[y][x] = if (idx == 2) '*' else '#'
    }
}

// 25. DNA Double Helix
private val DNA_HELIX_32 = makeGrid { b ->
    for (y in 3..28) {
        val x1 = (15.5 + 7.5 * sin(y * 0.35)).roundToInt()
        val x2 = (15.5 - 7.5 * sin(y * 0.35)).roundToInt()
        if (y % 4 == 0) drawLine(b, minOf(x1, x2), y, maxOf(x1, x2), y, '*')
        b[y][x1] = '#'; b[y][x1 + 1] = '#'
        b[y][x2] = '+'; b[y][x2 - 1] = '+'
    }
}

// 26. Leaf / Plant Cell
private val LEAF_CELL_32 = makeGrid { b ->
    for (y in 5..26) for (x in 6..25) {
        val dx = (x - 15.5) / 8.5
        val dy = (y - 15.5) / 10.5
        if (dx * dx + dy * dy <= 1.0) b[y][x] = '#'
    }
    drawLine(b, 15, 29, 15, 9, '*')
    drawLine(b, 15, 19, 21, 14, '*')
    drawLine(b, 15, 16, 10, 12, '*')
}

// 27. Heart / Pulse
private val PULSE_HEART_32 = makeGrid { b ->
    drawCircle(b, 11.0, 11.0, 5.5, '*', fill = true)
    drawCircle(b, 20.0, 11.0, 5.5, '*', fill = true)
    for (y in 12..26) {
        val half = 11 - (y - 12) * 11 / 14
        for (x in (15 - half)..(16 + half)) b[y][x] = '*'
    }
    drawLine(b, 6, 16, 12, 16, '+')
    drawLine(b, 12, 16, 15, 11, '+')
    drawLine(b, 15, 11, 18, 20, '+')
    drawLine(b, 18, 20, 21, 16, '+')
    drawLine(b, 21, 16, 26, 16, '+')
}
