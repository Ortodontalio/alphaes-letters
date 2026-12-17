package com.ortodontalio.alphaesletters.util;

import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.NonNull;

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
    public @NonNull List<String> getPossibleValues() {
        return values;
    }

    @Override
    public @NonNull String getName(@NonNull String value) {
        return value;
    }

    @Override
    public @NonNull Optional<String> getValue(@NonNull String name) {
        return values.stream().filter(val -> val.equals(name)).findFirst();
    }

    @Override
    public int getInternalIndex(@NonNull String value) {
        return values.indexOf(value);
    }
}
