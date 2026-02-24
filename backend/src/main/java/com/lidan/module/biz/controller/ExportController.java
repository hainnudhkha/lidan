package com.lidan.module.biz.controller;

import com.alibaba.excel.EasyExcel;
import com.lidan.module.biz.entity.Ledger;
import com.lidan.module.biz.entity.Record;
import com.lidan.module.biz.service.LedgerService;
import com.lidan.module.biz.service.RecordService;
import com.lidan.module.biz.vo.ExportRecordVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/export")
@Slf4j
public class ExportController {

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private RecordService recordService;

    @GetMapping("/ledger")
    public void exportLedger(@RequestParam Long ledgerId, HttpServletResponse response) throws IOException {
        log.info("收到导出礼单请求, ledgerId: {}", ledgerId);
        Ledger ledger = ledgerService.getById(ledgerId);
        if (ledger == null) {
            log.warn("导出失败, 礼单不存在: {}", ledgerId);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Ledger not found");
            return;
        }

        // 获取记录数据
        List<Record> records = recordService.lambdaQuery()
                .eq(Record::getLedgerId, ledgerId)
                .orderByDesc(Record::getCreateTime)
                .list();
        log.info("查询到 {} 条记录", records.size());

        // 转换为导出对象
        List<ExportRecordVO> data = records.stream().map(record -> {
            ExportRecordVO vo = new ExportRecordVO();
            BeanUtils.copyProperties(record, vo);
            // 这里可能需要处理 Date 转换，MyBatis-Plus 可能是 LocalDateTime
            // 如果 Record 中的 createTime 是 LocalDateTime，BeanUtils 可能会报错或者需要转换
            // 这里假设 Record 中使用的是 LocalDateTime，我们需要手动转换一下或者修改 VO 类型
            // 为了简化，我们先看看 Record 定义
            return vo;
        }).collect(Collectors.toList());

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode(ledger.getTitle() + "_礼单明细", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 写入 Excel
        EasyExcel.write(response.getOutputStream(), ExportRecordVO.class)
                .sheet("礼金记录")
                .doWrite(data);
    }
}
