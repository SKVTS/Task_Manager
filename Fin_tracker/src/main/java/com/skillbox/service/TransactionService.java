package com.skillbox.service;

import com.skillbox.controller.dto.AnalyticResultDto;
import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;

import java.nio.file.Path;
import java.util.Map;


public interface TransactionService {

    Map<String, Object> analyze(TransactionFilterDto filter, GroupOption groupOption, AggregateOption aggregateOption);

    void saveAnalysis(Map<String, Object> data,
                      TransactionFilterDto filter,
                      GroupOption groupOption,
                      AggregateOption aggregateOption,
                      Path outputPath);
}
