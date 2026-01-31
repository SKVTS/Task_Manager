package com.skillbox.controller.dto;

import java.util.Map;

public class AnalyticResultDto {
    private int[] dateArray; // [year, month, day, hour, minute, second, nanos]
    private String groupOption;
    private String aggregateOption;
    private String filterDescription;
    private Map<String, Object> data;

    public int[] getDateArray() { return dateArray; }
    public void setDateArray(int[] dateArray) { this.dateArray = dateArray; }

    public String getGroupOption() { return groupOption; }
    public void setGroupOption(String groupOption) { this.groupOption = groupOption; }

    public String getAggregateOption() { return aggregateOption; }
    public void setAggregateOption(String aggregateOption) { this.aggregateOption = aggregateOption; }

    public String getFilterDescription() { return filterDescription; }
    public void setFilterDescription(String filterDescription) { this.filterDescription = filterDescription; }

    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }
}
