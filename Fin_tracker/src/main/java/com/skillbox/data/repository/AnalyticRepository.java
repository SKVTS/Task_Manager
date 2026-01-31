package com.skillbox.data.repository;

import com.skillbox.controller.dto.AnalyticResultDto;

import java.nio.file.Path;


public interface AnalyticRepository {


    void save(AnalyticResultDto dto, Path outputFile);
}