package com.lidan.module.biz.controller;

import com.lidan.common.result.Result;
import com.lidan.module.biz.entity.Ledger;
import com.lidan.module.biz.service.LedgerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ledger")
@Slf4j
public class LedgerController {

    @Autowired
    private LedgerService ledgerService;

    @GetMapping("/list")
    public Result<List<Ledger>> list(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            // 兼容旧逻辑或作为管理员查看所有
            return Result.success(ledgerService.lambdaQuery().orderByDesc(Ledger::getCreateTime).list());
        }
        return Result.success(ledgerService.lambdaQuery()
                .eq(Ledger::getUserId, userId)
                .orderByDesc(Ledger::getCreateTime)
                .list());
    }

    @PostMapping("/create")
    public Result<Boolean> create(@RequestBody Ledger ledger) {
        log.info("创建礼单请求: {}", ledger);
        boolean result = ledgerService.save(ledger);
        if (result) {
            log.info("创建礼单成功, id: {}", ledger.getId());
        } else {
            log.error("创建礼单失败: {}", ledger);
        }
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Ledger> detail(@PathVariable Long id) {
        return Result.success(ledgerService.getById(id));
    }

    @GetMapping("/delete")
    public Result<Boolean> delete(@RequestParam Long id) {
        log.info("删除礼单请求, id: {}", id);
        boolean result = ledgerService.deleteLedger(id);
        if (result) {
            log.info("删除礼单成功, id: {}", id);
        } else {
            log.warn("删除礼单失败或不存在, id: {}", id);
        }
        return Result.success(result);
    }
}
