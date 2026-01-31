package com.skillbox.data.model;

public class Recurring {
    private RecurrencePattern pattern;
    private int occurrences; // количество повторений

    public Recurring() {}

    public RecurrencePattern getPattern() { return pattern; }
    public void setPattern(RecurrencePattern pattern) { this.pattern = pattern; }

    public int getOccurrences() { return occurrences; }
    public void setOccurrences(int occurrences) { this.occurrences = occurrences; }
}
