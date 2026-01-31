package com.skillbox.data.model;


import java.util.Map;


public class Analytic {
    private int[] dateArray;
    private String groupOption;
    private String aggregateOption;
    private String filter;
    private Map<String, Object> data;

    public Analytic() {}

    public int[] getDateArray() { return dateArray; }
    public void setDateArray(int[] dateArray) { this.dateArray = dateArray; }

    public String getGroupOption() { return groupOption; }
    public void setGroupOption(String groupOption) { this.groupOption = groupOption; }

    public String getAggregateOption() { return aggregateOption; }
    public void setAggregateOption(String aggregateOption) { this.aggregateOption = aggregateOption; }

    public String getFilter() { return filter; }
    public void setFilter(String filter) { this.filter = filter; }

    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }
}
