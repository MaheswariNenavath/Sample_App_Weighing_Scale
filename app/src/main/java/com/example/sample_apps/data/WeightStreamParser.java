package com.example.sample_apps.data;

import java.util.Locale;

public class WeightStreamParser {
    private final StringBuilder buffer = new StringBuilder();

    public String onData(String incoming) {
        if (incoming == null || incoming.isEmpty()) {
            return null;
        }

        buffer.append(incoming);
        String latestWeight = null;

        while (buffer.indexOf("\n") >= 0) {
            int index = buffer.indexOf("\n");
            String line = buffer.substring(0, index).trim();
            buffer.delete(0, index + 1);

            line = line.replaceAll("[^0-9.]", "");
            if (line.isEmpty()) {
                continue;
            }

            try {
                double weight = Double.parseDouble(line);
                if (!line.contains(".")) {
                    weight = weight / 1000;
                }
                latestWeight = String.format(Locale.US, "%.3f", weight);
            } catch (Exception ignored) {
                // Ignore malformed line and continue parsing.
            }
        }

        return latestWeight;
    }
}
