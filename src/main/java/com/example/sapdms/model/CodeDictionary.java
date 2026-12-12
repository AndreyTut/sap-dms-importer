package com.example.sapdms.model;

import java.util.Locale;
import java.util.Map;

public class CodeDictionary {

    private final Map<String, Map<String, String>> mappings;

    public CodeDictionary(Map<String, Map<String, String>> mappings) {
        this.mappings = mappings;
    }

    public String resolve(String dictionary, String sourceCode) {
        if (dictionary == null || sourceCode == null) {
            return null;
        }

        Map<String, String> codes = mappings.get(dictionary.trim().toUpperCase(Locale.ROOT));
        if (codes == null) {
            return null;
        }
        return codes.get(sourceCode.trim().toUpperCase(Locale.ROOT));
    }
}
