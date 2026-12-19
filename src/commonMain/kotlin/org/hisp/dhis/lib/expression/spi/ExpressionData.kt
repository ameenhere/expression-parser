package org.hisp.dhis.lib.expression.spi

/**
 * The value context used during expression evaluation.
 *
 *
 * These are the values plugged into the expression for data items, variables or the general context.
 */
data class ExpressionData(
    val programRuleVariableValues: Map<String, VariableValue>,
    val programVariableValues: Map<String, Any>,
    val supplementaryValues: Map<String, List<String>>,
    val dataItemValues: Map<DataItem, Any>,
    val namedValues: Map<String, Any>,
    /**
     * The values of program rule variables in the stored (saved) copy of the record being evaluated, as read by
     * `d2:storedValue` and `d2:hasStoredValue`. A variable that can have a stored value is always a key; its value
     * is a [VariableValue] without a value when there is no stored copy (a create) or the stored copy has no value.
     * A name that is not a key cannot be resolved, which is an error.
     */
    val storedProgramRuleVariableValues: Map<String, VariableValue>,
) {
    constructor() : this(mapOf(), mapOf(), mapOf(), mapOf(), mapOf(), mapOf())

    constructor(
        programRuleVariableValues: Map<String, VariableValue>,
        programVariableValues: Map<String, Any>,
        supplementaryValues: Map<String, List<String>>,
        dataItemValues: Map<DataItem, Any>,
        namedValues: Map<String, Any>,
    ) : this(programRuleVariableValues, programVariableValues, supplementaryValues, dataItemValues, namedValues, mapOf())
}
