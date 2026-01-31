package com.skillbox.data.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skillbox.controller.dto.AnalyticResultDto;
import com.skillbox.exception.DataReadException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class JsonAnalyticRepository implements AnalyticRepository {

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Override
    public void save(AnalyticResultDto dto, Path outputFile) {
        if (dto == null) throw new IllegalArgumentException("dto is null");
        try {
            ObjectNode root = mapper.createObjectNode();

            int[] date = dto.getDateArray();
            ArrayNode arr = mapper.createArrayNode();
            if (date != null) {
                for (int v : date) arr.add(v);
            }
            root.set("date", arr);
            root.put("groupOption", dto.getGroupOption() == null ? "" : dto.getGroupOption());
            root.put("aggregateOption", dto.getAggregateOption() == null ? "" : dto.getAggregateOption());
            root.put("filter", dto.getFilterDescription() == null ? "" : dto.getFilterDescription());

            ObjectNode dataNode = mapper.createObjectNode();
            if (dto.getData() != null) {
                dto.getData().forEach((k, v) -> {
                    if (v == null) dataNode.putNull(k);
                    else if (v instanceof Integer) dataNode.put(k, (Integer) v);
                    else if (v instanceof Long) dataNode.put(k, (Long) v);
                    else if (v instanceof Double) dataNode.put(k, (Double) v);
                    else if (v instanceof Float) dataNode.put(k, (Float) v);
                    else if (v instanceof java.math.BigDecimal) dataNode.putPOJO(k, v);
                    else dataNode.put(k, v.toString());
                });
            }
            root.set("data", dataNode);

            Path parent = outputFile.getParent();
            if (parent != null) Files.createDirectories(parent);
            mapper.writerWithDefaultPrettyPrinter().writeValue(outputFile.toFile(), root);
        } catch (IOException e) {
            throw new DataReadException("Failed to write analytic JSON to " + outputFile, e);
        }
    }
}