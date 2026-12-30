package edu.hm.hafner.echarts.line;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * Writes missing values (i.e., {@link Double#NaN}) as JSON {@code null}, since ECharts shows a gap for these values.
 *
 * @author Ullrich Hafner
 */
class MissingValueSerializer extends ValueSerializer<Double> {
    @Override
    public void serialize(final Double value, final JsonGenerator generator, final SerializationContext context) {
        if (value.isNaN()) {
            generator.writeNull();
        } else {
            generator.writeNumber(value);
        }
    }
}
