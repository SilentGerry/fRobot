package frobot.types;

import java.util.Map;

/** Provisional C01 value representation. Preference map; no validation. */
public record Settings(Map<String, Value> preferences) {}
