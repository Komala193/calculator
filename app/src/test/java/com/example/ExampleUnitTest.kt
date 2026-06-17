package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testExpressionParser_basicArithmetic() {
    val parser1 = ExpressionParser("12 + 5 × 3")
    assertEquals(27.0, parser1.parse(), 0.001)

    val parser2 = ExpressionParser("24 ÷ 3 - 2")
    assertEquals(6.0, parser2.parse(), 0.001)
  }

  @Test
  fun testExpressionParser_parentheses() {
    val parser = ExpressionParser("(12 + 8) × 3")
    assertEquals(60.0, parser.parse(), 0.001)
  }

  @Test
  fun testExpressionParser_decimals() {
    val parser = ExpressionParser("2.5 × 4 + 1.25")
    assertEquals(11.25, parser.parse(), 0.001)
  }

  @Test
  fun testExpressionParser_percentagesAndModulo() {
    // 50% = 0.5, so 4 * 0.5 = 2.0
    val parserPct = ExpressionParser("4 × 50%")
    assertEquals(2.0, parserPct.parse(), 0.001)

    // Modulo
    val parserMod = ExpressionParser("10 % 3")
    assertEquals(1.0, parserMod.parse(), 0.001)
  }

  @Test
  fun testExpressionParser_negativeNumbers() {
    val parser = ExpressionParser("-5 + 12")
    assertEquals(7.0, parser.parse(), 0.001)
  }
}
