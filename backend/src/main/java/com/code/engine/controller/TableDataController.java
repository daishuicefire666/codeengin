package com.code.engine.controller;

import com.code.engine.service.TableDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/table")
@CrossOrigin
public class TableDataController {

    @Autowired
    private TableDataService tableDataService;

    @GetMapping("/{id}/info")
    public ResponseEntity<Map<String, Object>> getTableInfo(@PathVariable Long id) {
        return ResponseEntity.ok(tableDataService.getTableInfo(id));
    }

    @GetMapping("/{id}/data")
    public ResponseEntity<Page<Map<String, Object>>> getTableData(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(tableDataService.getTableData(id, PageRequest.of(page, size)));
    }

    @PostMapping("/{id}/data")
    public ResponseEntity<Map<String, Object>> createData(
            @PathVariable Long id,
            @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(tableDataService.createData(id, data));
    }

    @PutMapping("/{id}/data/{dataId}")
    public ResponseEntity<Map<String, Object>> updateData(
            @PathVariable Long id,
            @PathVariable String dataId,
            @RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(tableDataService.updateData(id, dataId, data));
    }

    @DeleteMapping("/{id}/data/{dataId}")
    public ResponseEntity<Void> deleteData(
            @PathVariable Long id,
            @PathVariable String dataId) {
        tableDataService.deleteData(id, dataId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/import")
    public ResponseEntity<Void> importData(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        tableDataService.importData(id, file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportData(@PathVariable Long id) {
        byte[] data = tableDataService.exportData(id);
        return ResponseEntity.ok()
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .header("Content-Disposition", "attachment; filename=data.xlsx")
                .body(data);
    }
} 