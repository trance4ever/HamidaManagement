package com.qsl.controller;

import com.qsl.common.JwtUtil;
import com.qsl.common.Result;
import com.qsl.dto.IncomingPartDetailDeleteRequest;
import com.qsl.entity.IncomingPartDetail;
import com.qsl.mapper.IncomingPartDetailMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/incomingpartdetail")
public class IncomingPartDetailController {

    private static final int PAGE_SIZE = 10;

    private final IncomingPartDetailMapper incomingPartDetailMapper;
    private final JwtUtil jwtUtil;

    public IncomingPartDetailController(IncomingPartDetailMapper incomingPartDetailMapper, JwtUtil jwtUtil) {
        this.incomingPartDetailMapper = incomingPartDetailMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(value = "page_no", defaultValue = "0") Integer pageNo,
                                            @RequestParam(value = "project_no", required = false) String projectNo,
                                            @RequestParam(value = "drawing_no", required = false) String drawingNo,
                                            @RequestParam(value = "is_used", required = false) Integer isUsed,
                                            @RequestParam(value = "token", required = false) String tokenParam,
                                            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(3001, "jwt令牌无效", null);
        }

        int safePageNo = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int offset = safePageNo * PAGE_SIZE;

        Long total = incomingPartDetailMapper.countByCondition(projectNo, drawingNo, isUsed);
        List<IncomingPartDetail> rows = incomingPartDetailMapper.selectPageByCondition(
                projectNo, drawingNo, isUsed, offset, PAGE_SIZE
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("page_no", safePageNo);
        payload.put("page_size", PAGE_SIZE);
        payload.put("total", total);
        payload.put("records", rows);
        return new Result<>(0, "success", payload);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> importData(@RequestParam("file") MultipartFile file,
                                      @RequestParam(value = "token", required = false) String tokenParam,
                                      @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(3001, "jwt令牌无效", null);
        }
        if (file == null || file.isEmpty()) {
            return new Result<>(3004, "模板文件错误", null);
        }

        String originalFileName = file.getOriginalFilename();
        String fileName = originalFileName == null ? "" : originalFileName.toLowerCase();
        if (!(fileName.endsWith(".xlsx") || fileName.endsWith(".xls"))) {
            return new Result<>(3004, "模板文件错误", null);
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null || sheet.getPhysicalNumberOfRows() <= 1) {
                return new Result<>(3002, "文件内不存在数据", null);
            }

            DataFormatter formatter = new DataFormatter();
            Row header = sheet.getRow(0);
            if (!isTemplateHeaderValid(header, formatter)) {
                return new Result<>(3004, "模板文件错误", null);
            }

            List<IncomingPartDetail> items = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || isEmptyRow(row, formatter)) {
                    continue;
                }
                IncomingPartDetail item = parseRow(row, formatter);
                if (item == null) {
                    return new Result<>(3003, "文件内某行数据错误", null);
                }
                items.add(item);
            }

            if (items.isEmpty()) {
                return new Result<>(3002, "文件内不存在数据", null);
            }

            int inserted = 0;
            for (IncomingPartDetail item : items) {
                inserted += incomingPartDetailMapper.insert(item);
            }
            return new Result<>(0, "success", inserted);
        } catch (Exception e) {
            return new Result<>(3004, "模板文件错误", null);
        }
    }

    @PostMapping("/delete")
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> delete(@RequestBody IncomingPartDetailDeleteRequest request,
                                  @RequestParam(value = "token", required = false) String tokenParam,
                                  @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(3001, "jwt令牌无效", null);
        }
        if (request == null) {
            return new Result<>(3005, "记录不存在", null);
        }

        List<Integer> recordIds = request.getRecordIds();
        List<String> projectNos = request.getProjectNos();
        boolean hasRecordIds = recordIds != null && !recordIds.isEmpty();
        boolean hasProjectNos = projectNos != null && !projectNos.isEmpty();
        if (hasRecordIds == hasProjectNos) {
            return new Result<>(3005, "记录不存在", null);
        }

        if (hasRecordIds) {
            List<Integer> safeRecordIds = recordIds == null ? new ArrayList<>() : recordIds;
            if (safeRecordIds.stream().anyMatch(id -> id == null)) {
                return new Result<>(3005, "记录不存在", null);
            }
            Set<Integer> uniqueSet = new LinkedHashSet<>(safeRecordIds);
            List<Integer> uniqueIds = new ArrayList<>(uniqueSet);
            Long count = incomingPartDetailMapper.countByRecordIds(uniqueIds);
            if (count == null || count != uniqueIds.size()) {
                return new Result<>(3005, "记录不存在", null);
            }
            int deleted = incomingPartDetailMapper.deleteByRecordIds(uniqueIds);
            return new Result<>(0, "success", deleted);
        }

        List<String> safeProjectNos = projectNos == null ? new ArrayList<>() : projectNos;
        if (safeProjectNos.stream().anyMatch(p -> p == null || p.isBlank())) {
            return new Result<>(3005, "记录不存在", null);
        }
        Set<String> uniqueSet = new LinkedHashSet<>();
        for (String projectNo : safeProjectNos) {
            uniqueSet.add(projectNo.trim());
        }
        List<String> uniqueProjectNos = new ArrayList<>(uniqueSet);
        Long count = incomingPartDetailMapper.countByProjectNos(uniqueProjectNos);
        if (count == null || count == 0) {
            return new Result<>(3005, "记录不存在", null);
        }
        int deleted = incomingPartDetailMapper.deleteByProjectNos(uniqueProjectNos);
        return new Result<>(0, "success", deleted);
    }

    private String extractToken(String tokenParam, String authorizationHeader) {
        if (tokenParam != null && !tokenParam.isBlank()) {
            return tokenParam.trim();
        }
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }
        String prefix = "Bearer ";
        if (authorizationHeader.startsWith(prefix)) {
            return authorizationHeader.substring(prefix.length()).trim();
        }
        return authorizationHeader.trim();
    }

    private boolean isTemplateHeaderValid(Row header, DataFormatter formatter) {
        if (header == null) {
            return false;
        }
        String c0 = readCellString(header.getCell(0), formatter);
        String c1 = readCellString(header.getCell(1), formatter);
        String c2 = readCellString(header.getCell(2), formatter);
        String c3 = readCellString(header.getCell(3), formatter);
        String c4 = readCellString(header.getCell(4), formatter);

        return ("项目号".equals(c0) || "project_no".equalsIgnoreCase(c0))
                && ("图号".equals(c1) || "drawing_no".equalsIgnoreCase(c1))
                && ("配件名称".equals(c2) || "part_name".equalsIgnoreCase(c2))
                && ("数量".equals(c3) || "quantity".equalsIgnoreCase(c3))
                && ("是否使用".equals(c4) || "is_used".equalsIgnoreCase(c4));
    }

    private IncomingPartDetail parseRow(Row row, DataFormatter formatter) {
        String projectNo = readCellString(row.getCell(0), formatter);
        String drawingNo = readCellString(row.getCell(1), formatter);
        String partName = readCellString(row.getCell(2), formatter);
        String quantityText = readCellString(row.getCell(3), formatter);
        String isUsedText = readCellString(row.getCell(4), formatter);

        if (projectNo.isBlank() || drawingNo.isBlank() || quantityText.isBlank() || isUsedText.isBlank()) {
            return null;
        }

        Integer quantity = parseInteger(quantityText);
        Integer isUsed = parseInteger(isUsedText);
        if (quantity == null || isUsed == null || quantity < 0 || (isUsed != 0 && isUsed != 1)) {
            return null;
        }

        IncomingPartDetail detail = new IncomingPartDetail();
        detail.setProjectNo(projectNo);
        detail.setDrawingNo(drawingNo);
        detail.setPartName(partName);
        detail.setQuantity(quantity);
        detail.setCreateTime(null);
        detail.setIsUsed(isUsed);
        return detail;
    }

    private boolean isEmptyRow(Row row, DataFormatter formatter) {
        for (int i = 0; i <= 4; i++) {
            if (!readCellString(row.getCell(i), formatter).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String readCellString(Cell cell, DataFormatter formatter) {
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell).trim();
    }

    private Integer parseInteger(String value) {
        try {
            if (value == null) {
                return null;
            }
            String clean = value.trim();
            if (clean.isEmpty()) {
                return null;
            }
            if (clean.contains(".")) {
                double d = Double.parseDouble(clean);
                if (d != Math.floor(d)) {
                    return null;
                }
                return (int) d;
            }
            return Integer.parseInt(clean);
        } catch (Exception e) {
            return null;
        }
    }
}
