package com.code.engine.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface TableDataService {
    Map<String, Object> getTableInfo(Long id);
    Page<Map<String, Object>> getTableData(Long id, Pageable pageable);
    Map<String, Object> createData(Long id, Map<String, Object> data);
    Map<String, Object> updateData(Long id, String dataId, Map<String, Object> data);
    void deleteData(Long id, String dataId);
    void importData(Long id, MultipartFile file);
    byte[] exportData(Long id);
} 