package com.example.util

import java.text.DecimalFormat

object PersianUtils {
  private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

  fun toPersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(persianDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

  fun formatDecimal(value: Double, decimals: Int = 1): String {
    val pattern = if (decimals <= 0) "0" else "0." + "0".repeat(decimals)
    val formatted = DecimalFormat(pattern).format(value)
    return toPersianDigits(formatted.replace('.', '٫'))
  }
}
