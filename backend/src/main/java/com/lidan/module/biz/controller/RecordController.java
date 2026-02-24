package com.lidan.module.biz.controller;

import com.lidan.common.result.Result;
import com.lidan.module.biz.entity.Record;
import com.lidan.module.biz.service.RecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/record")
@Slf4j
public class RecordController {

    @Autowired
    private RecordService recordService;

    @GetMapping("/list")
    public Result<List<Record>> list(@RequestParam Long ledgerId, @RequestParam(required = false) String keyword) {
        return Result.success(recordService.lambdaQuery()
                .eq(Record::getLedgerId, ledgerId)
                .like(keyword != null && !keyword.isEmpty(), Record::getGuestName, keyword)
                .orderByDesc(Record::getCreateTime)
                .list());
    }

    @GetMapping("/detail")
    public Result<Record> detail(@RequestParam Long id) {
        return Result.success(recordService.getById(id));
    }

    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Record record) {
        log.info("添加礼金记录请求: {}", record);
        boolean result = recordService.saveRecord(record);
        if (result) {
            log.info("添加礼金记录成功, id: {}", record.getId());
        } else {
            log.error("添加礼金记录失败: {}", record);
        }
        return Result.success(result);
    }

    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Record record) {
        log.info("更新礼金记录请求: {}", record);
        boolean result = recordService.updateRecord(record);
        if (result) {
            log.info("更新礼金记录成功, id: {}", record.getId());
        } else {
            log.error("更新礼金记录失败: {}", record);
        }
        return Result.success(result);
    }

    @GetMapping("/delete")
    public Result<Boolean> delete(@RequestParam Long id) {
        log.info("删除礼金记录请求, id: {}", id);
        boolean result = recordService.deleteRecord(id);
        if (result) {
            log.info("删除礼金记录成功, id: {}", id);
        } else {
            log.warn("删除礼金记录失败或不存在, id: {}", id);
        }
        return Result.success(result);
    }
}
