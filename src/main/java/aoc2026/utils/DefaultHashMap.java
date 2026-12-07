package aoc2026.utils;

import java.util.HashMap;

import it.unimi.dsi.fastutil.Function;

public class DefaultHashMap<K, V> extends HashMap<K, V> {
    private final Function<? super K, ? extends V> defaultMapper;

    public DefaultHashMap(Function<? super K, ? extends V> defaultMapper) {
        this.defaultMapper = defaultMapper;
    }

    @Override
    public V get(Object obj) {
        if (!containsKey(obj)) {
            @SuppressWarnings("unchecked")
            K key = (K) obj;

            V defaultValue = defaultMapper.apply(key);
            put(key, defaultValue);
            return defaultValue;
        }

        return super.get(obj);
    }
}