package com.istudio.tunify.core.presentation.designsystem.theme.dimen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modifier.padding(TunifyDimenHelper.current.spacing16)
 */

@Immutable
class TunifyDimens internal constructor(
    private val spacingMap: Map<Int, Dp>,
    val none: Dp = 0.dp
) {

    operator fun get(index: Int): Dp = spacingMap.getOrDefault(index, 0.dp)

    // Auto-complete friendly spacing properties
    val spacing1 get() = this[1]
    val spacing2 get() = this[2]
    val spacing3 get() = this[3]
    val spacing4 get() = this[4]
    val spacing5 get() = this[5]
    val spacing6 get() = this[6]
    val spacing7 get() = this[7]
    val spacing8 get() = this[8]
    val spacing9 get() = this[9]
    val spacing10 get() = this[10]
    val spacing11 get() = this[11]
    val spacing12 get() = this[12]
    val spacing13 get() = this[13]
    val spacing14 get() = this[14]
    val spacing15 get() = this[15]
    val spacing16 get() = this[16]
    val spacing17 get() = this[17]
    val spacing18 get() = this[18]
    val spacing19 get() = this[19]
    val spacing20 get() = this[20]
    val spacing21 get() = this[21]
    val spacing22 get() = this[22]
    val spacing23 get() = this[23]
    val spacing24 get() = this[24]
    val spacing25 get() = this[25]
    val spacing26 get() = this[26]
    val spacing27 get() = this[27]
    val spacing28 get() = this[28]
    val spacing29 get() = this[29]
    val spacing30 get() = this[30]
    val spacing31 get() = this[31]
    val spacing32 get() = this[32]
    val spacing33 get() = this[33]
    val spacing34 get() = this[34]
    val spacing35 get() = this[35]
    val spacing36 get() = this[36]
    val spacing37 get() = this[37]
    val spacing38 get() = this[38]
    val spacing39 get() = this[39]
    val spacing40 get() = this[40]
    val spacing41 get() = this[41]
    val spacing42 get() = this[42]
    val spacing43 get() = this[43]
    val spacing44 get() = this[44]
    val spacing45 get() = this[45]
    val spacing46 get() = this[46]
    val spacing47 get() = this[47]
    val spacing48 get() = this[48]
    val spacing49 get() = this[49]
    val spacing50 get() = this[50]
    val spacing51 get() = this[51]
    val spacing52 get() = this[52]
    val spacing53 get() = this[53]
    val spacing54 get() = this[54]
    val spacing55 get() = this[55]
    val spacing56 get() = this[56]
    val spacing57 get() = this[57]
    val spacing58 get() = this[58]
    val spacing59 get() = this[59]
    val spacing60 get() = this[60]
    val spacing61 get() = this[61]
    val spacing62 get() = this[62]
    val spacing63 get() = this[63]
    val spacing64 get() = this[64]
    val spacing65 get() = this[65]
    val spacing66 get() = this[66]
    val spacing67 get() = this[67]
    val spacing68 get() = this[68]
    val spacing69 get() = this[69]
    val spacing70 get() = this[70]
    val spacing71 get() = this[71]
    val spacing72 get() = this[72]
    val spacing73 get() = this[73]
    val spacing74 get() = this[74]
    val spacing75 get() = this[75]
    val spacing76 get() = this[76]
    val spacing77 get() = this[77]
    val spacing78 get() = this[78]
    val spacing79 get() = this[79]
    val spacing80 get() = this[80]
    val spacing81 get() = this[81]
    val spacing82 get() = this[82]
    val spacing83 get() = this[83]
    val spacing84 get() = this[84]
    val spacing85 get() = this[85]
    val spacing86 get() = this[86]
    val spacing87 get() = this[87]
    val spacing88 get() = this[88]
    val spacing89 get() = this[89]
    val spacing90 get() = this[90]
    val spacing91 get() = this[91]
    val spacing92 get() = this[92]
    val spacing93 get() = this[93]
    val spacing94 get() = this[94]
    val spacing95 get() = this[95]
    val spacing96 get() = this[96]
    val spacing97 get() = this[97]
    val spacing98 get() = this[98]
    val spacing99 get() = this[99]
    val spacing100 get() = this[100]
}

private fun generateDimens(scale: Float): TunifyDimens {
    val spacing = (1..100).associateWith { (it * scale).dp }
    return TunifyDimens(spacingMap = spacing)
}

val CompactDimens = generateDimens(0.875f)
val MediumDimens = generateDimens(1.0f)
val ExpandedDimens = generateDimens(1.33f)