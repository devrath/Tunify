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
    val dimen1 get() = this[1]
    val dimen2 get() = this[2]
    val dimen3 get() = this[3]
    val dimen4 get() = this[4]
    val dimen5 get() = this[5]
    val dimen6 get() = this[6]
    val dimen7 get() = this[7]
    val dimen8 get() = this[8]
    val dimen9 get() = this[9]
    val dimen10 get() = this[10]
    val dimen11 get() = this[11]
    val dimen12 get() = this[12]
    val dimen13 get() = this[13]
    val dimen14 get() = this[14]
    val dimen15 get() = this[15]
    val dimen16 get() = this[16]
    val dimen17 get() = this[17]
    val dimen18 get() = this[18]
    val dimen19 get() = this[19]
    val dimen20 get() = this[20]
    val dimen21 get() = this[21]
    val dimen22 get() = this[22]
    val dimen23 get() = this[23]
    val dimen24 get() = this[24]
    val dimen25 get() = this[25]
    val dimen26 get() = this[26]
    val dimen27 get() = this[27]
    val dimen28 get() = this[28]
    val dimen29 get() = this[29]
    val dimen30 get() = this[30]
    val dimen31 get() = this[31]
    val dimen32 get() = this[32]
    val dimen33 get() = this[33]
    val dimen34 get() = this[34]
    val dimen35 get() = this[35]
    val dimen36 get() = this[36]
    val dimen37 get() = this[37]
    val dimen38 get() = this[38]
    val dimen39 get() = this[39]
    val dimen40 get() = this[40]
    val dimen41 get() = this[41]
    val dimen42 get() = this[42]
    val dimen43 get() = this[43]
    val dimen44 get() = this[44]
    val dimen45 get() = this[45]
    val dimen46 get() = this[46]
    val dimen47 get() = this[47]
    val dimen48 get() = this[48]
    val dimen49 get() = this[49]
    val dimen50 get() = this[50]
    val dimen51 get() = this[51]
    val dimen52 get() = this[52]
    val dimen53 get() = this[53]
    val dimen54 get() = this[54]
    val dimen55 get() = this[55]
    val dimen56 get() = this[56]
    val dimen57 get() = this[57]
    val dimen58 get() = this[58]
    val dimen59 get() = this[59]
    val dimen60 get() = this[60]
    val dimen61 get() = this[61]
    val dimen62 get() = this[62]
    val dimen63 get() = this[63]
    val dimen64 get() = this[64]
    val dimen65 get() = this[65]
    val dimen66 get() = this[66]
    val dimen67 get() = this[67]
    val dimen68 get() = this[68]
    val dimen69 get() = this[69]
    val dimen70 get() = this[70]
    val dimen71 get() = this[71]
    val dimen72 get() = this[72]
    val dimen73 get() = this[73]
    val dimen74 get() = this[74]
    val dimen75 get() = this[75]
    val dimen76 get() = this[76]
    val dimen77 get() = this[77]
    val dimen78 get() = this[78]
    val dimen79 get() = this[79]
    val dimen80 get() = this[80]
    val dimen81 get() = this[81]
    val dimen82 get() = this[82]
    val dimen83 get() = this[83]
    val dimen84 get() = this[84]
    val dimen85 get() = this[85]
    val dimen86 get() = this[86]
    val dimen87 get() = this[87]
    val dimen88 get() = this[88]
    val dimen89 get() = this[89]
    val dimen90 get() = this[90]
    val dimen91 get() = this[91]
    val dimen92 get() = this[92]
    val dimen93 get() = this[93]
    val dimen94 get() = this[94]
    val dimen95 get() = this[95]
    val dimen96 get() = this[96]
    val dimen97 get() = this[97]
    val dimen98 get() = this[98]
    val dimen99 get() = this[99]
    val dimen100 get() = this[100]
    val dimen300 get() = this[300]
}

private fun generateDimens(scale: Float): TunifyDimens {
    val spacing = (1..100).associateWith { (it * scale).dp }
    return TunifyDimens(spacingMap = spacing)
}

val CompactDimens = generateDimens(0.875f)
val MediumDimens = generateDimens(1.0f)
val ExpandedDimens = generateDimens(1.33f)