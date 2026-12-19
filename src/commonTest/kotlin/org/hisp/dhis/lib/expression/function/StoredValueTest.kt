package org.hisp.dhis.lib.expression.function

import org.hisp.dhis.lib.expression.Expression
import org.hisp.dhis.lib.expression.ExpressionMode
import org.hisp.dhis.lib.expression.spi.ExpressionData
import org.hisp.dhis.lib.expression.spi.IllegalExpressionException
import org.hisp.dhis.lib.expression.spi.ValueType
import org.hisp.dhis.lib.expression.spi.VariableValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Tests the `d2:storedValue` and `d2:hasStoredValue` functions, which read the value a program rule variable has in
 * the stored copy of the record being evaluated.
 */
internal class StoredValueTest {

    private val current = mapOf(
        "fow" to string("FOW-2"),
        "loc" to string("LOC-2"),
        "count" to VariableValue(ValueType.NUMBER).copy(value = "3"))

    private val stored = mapOf(
        "fow" to string("FOW-1"),
        "loc" to VariableValue(ValueType.STRING),
        "count" to VariableValue(ValueType.NUMBER).copy(value = "3"))

    /** A create: every variable that can have a stored value is known but has none. */
    private val create = mapOf(
        "fow" to VariableValue(ValueType.STRING),
        "loc" to VariableValue(ValueType.STRING),
        "count" to VariableValue(ValueType.NUMBER))

    @Test
    fun testStoredValue_AllArgumentForms() {
        assertEquals("FOW-1", evaluate("d2:storedValue('fow')", stored))
        assertEquals("FOW-1", evaluate("d2:storedValue(\"fow\")", stored))
        assertEquals("FOW-1", evaluate("d2:storedValue(#{fow})", stored))
    }

    @Test
    fun testStoredValue_IsTypedLikeTheVariable() {
        // the same result as reading the current value, as both are 3
        assertEquals(evaluate("#{count}", stored), evaluate("d2:storedValue('count')", stored))
        assertEquals(4.0, evaluate("d2:storedValue('count') + 1", stored))
        assertEquals(true, evaluate("d2:storedValue('count') == #{count}", stored))
    }

    @Test
    fun testStoredValue_ComparedWithCurrentValue() {
        assertEquals(true, evaluate("d2:storedValue('fow') != #{fow}", stored))
        assertEquals(false, evaluate("d2:storedValue('fow') == #{fow}", stored))
    }

    @Test
    fun testStoredValue_NoValue() {
        assertEquals("", evaluate("d2:concatenate(d2:storedValue('loc'))", stored))
        assertEquals("", evaluate("d2:concatenate(d2:storedValue('fow'))", create))
    }

    @Test
    fun testHasStoredValue() {
        assertEquals(true, evaluate("d2:hasStoredValue('fow')", stored))
        assertEquals(true, evaluate("d2:hasStoredValue(#{fow})", stored))
        assertEquals(false, evaluate("d2:hasStoredValue('loc')", stored))
        assertEquals(false, evaluate("d2:hasStoredValue('fow')", create))
        assertEquals(false, evaluate("d2:hasStoredValue('count')", create))
    }

    @Test
    fun testHasStoredValue_ReadsStoredNotCurrent() {
        // the current value of loc is set, its stored value is not
        assertEquals(true, evaluate("d2:hasValue('loc')", stored))
        assertEquals(false, evaluate("d2:hasStoredValue('loc')", stored))
    }

    @Test
    fun testStoredValue_UnknownVariableIsAnError() {
        assertFailsWith<IllegalExpressionException> { evaluate("d2:storedValue('nope')", stored) }
        assertFailsWith<IllegalExpressionException> { evaluate("d2:hasStoredValue('nope')", stored) }
        // no stored values provided at all is not the same as a create
        assertFailsWith<IllegalExpressionException> { evaluate("d2:hasStoredValue('fow')", mapOf()) }
    }

    @Test
    fun testStoredValue_ProgramVariableIsAnError() {
        assertFailsWith<IllegalExpressionException> { evaluate("d2:storedValue(V{event_date})", stored) }
    }

    @Test
    fun testCollectProgramRuleVariableNames() {
        assertEquals(setOf("fow"),
            Expression("d2:storedValue('fow')", ExpressionMode.RULE_ENGINE_CONDITION).collectProgramRuleVariableNames())
        assertEquals(setOf("fow"),
            Expression("d2:hasStoredValue(#{fow})", ExpressionMode.RULE_ENGINE_CONDITION).collectProgramRuleVariableNames())
    }

    @Test
    fun testFunctions_OnlyInRuleEngineModes() {
        val conditionFunctions = Expression.getFunctions(ExpressionMode.RULE_ENGINE_CONDITION).map { it.function.getName() }
        assertTrue("d2:storedValue" in conditionFunctions)
        assertTrue("d2:hasStoredValue" in conditionFunctions)
        val piFunctions = Expression.getFunctions(ExpressionMode.PROGRAM_INDICATOR_EXPRESSION).map { it.function.getName() }
        assertTrue("d2:storedValue" !in piFunctions)
    }

    @Test
    fun testNormalise() {
        assertEquals("d2:hasStoredValue('fow') && d2:storedValue(#{fow}) != #{fow}",
            Expression("d2:hasStoredValue('fow') && d2:storedValue(#{fow}) != #{fow}",
                ExpressionMode.RULE_ENGINE_CONDITION).normalise())
    }

    private fun evaluate(expression: String, storedValues: Map<String, VariableValue>): Any? {
        val data = ExpressionData().copy(
            programRuleVariableValues = current,
            storedProgramRuleVariableValues = storedValues)
        return Expression(expression, ExpressionMode.RULE_ENGINE_ACTION).evaluate({ _: String -> null }, data)
    }

    private fun string(value: String) = VariableValue(ValueType.STRING).copy(value = value)
}
