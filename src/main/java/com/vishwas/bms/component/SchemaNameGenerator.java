package com.vishwas.bms.component;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.UUID;

@Component
public class SchemaNameGenerator {

    public String generate(String companyName) {
        String base = Normalizer.normalize(companyName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")             // strip accents
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")         // anything else becomes _
                .replaceAll("^_+|_+$", "");            // trim underscores
        if (base.isEmpty() || !Character.isLetter(base.charAt(0))) {
            base = "t_" + base;
        }
        if (base.length() > 30) base = base.substring(0, 30);

        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "tenant_" + base + "_" + suffix;        // max ~47 chars, under Postgres's 63 limit
    }
}
