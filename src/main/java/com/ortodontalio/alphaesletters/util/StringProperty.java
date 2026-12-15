package com.ortodontalio.alphaesletters.util;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;

public class StringProperty extends Property<String> {

    private final List<String> values;

    protected StringProperty(String name, List<String> values) {
        super(name, String.class);
        this.values = values;
    }

    public static StringProperty of(String name, List<String> values) {
        return new StringProperty(name, values);
    }

    @Override
    public List<String> getPossibleValues() {
        return values;
    }

    @Override
    public String getName(String value) {
        return value;
    }

    @Override
    public Optional<String> getValue(String name) {
        return values.stream().filter(val -> val.equals(name)).findFirst();
    }

    @Override
    public int getInternalIndex(String value) {
        return values.indexOf(value);
    }
}
