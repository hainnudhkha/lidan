package com.lidan.module.biz.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lidan.module.biz.entity.Ledger;
import com.lidan.module.biz.entity.Record;
import com.lidan.module.biz.mapper.RecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class RecordService extends ServiceImpl<RecordMapper, Record> {

    @Autowired
    @Lazy
    private LedgerService ledgerService;

    @Transactional(rollbackFor = Exception.class)
    public boolean saveRecord(Record record) {
        // 1. 保存记录
        boolean saved = this.save(record);
        if (!saved) {
            return false;
        }

        // 2. 更新礼单统计数据
        Ledger ledger = ledgerService.getById(record.getLedgerId());
        if (ledger != null) {
            // 处理 null 值
            int currentTotalCount = ledger.getTotalCount() == null ? 0 : ledger.getTotalCount();
            BigDecimal currentTotalAmount = ledger.getTotalAmount() == null ? BigDecimal.ZERO : ledger.getTotalAmount();
            BigDecimal recordAmount = record.getAmount() == null ? BigDecimal.ZERO : record.getAmount();

            ledger.setTotalCount(currentTotalCount + 1);
            ledger.setTotalAmount(currentTotalAmount.add(recordAmount));
            ledgerService.updateById(ledger);
        }

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRecord(Long id) {
        Record record = this.getById(id);
        if (record == null) {
            return false;
        }

        // 1. 删除记录
        boolean removed = this.removeById(id);
        if (!removed) {
            return false;
        }

        // 2. 更新礼单统计数据 (回滚)
        Ledger ledger = ledgerService.getById(record.getLedgerId());
        if (ledger != null) {
            int currentTotalCount = ledger.getTotalCount() == null ? 0 : ledger.getTotalCount();
            BigDecimal currentTotalAmount = ledger.getTotalAmount() == null ? BigDecimal.ZERO : ledger.getTotalAmount();
            BigDecimal recordAmount = record.getAmount() == null ? BigDecimal.ZERO : record.getAmount();

            // 确保不出现负数
            int newTotalCount = Math.max(0, currentTotalCount - 1);
            BigDecimal newTotalAmount = currentTotalAmount.subtract(recordAmount);
            if (newTotalAmount.compareTo(BigDecimal.ZERO) < 0) {
                newTotalAmount = BigDecimal.ZERO;
            }

            ledger.setTotalCount(newTotalCount);
            ledger.setTotalAmount(newTotalAmount);
            ledgerService.updateById(ledger);
        }

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateRecord(Record record) {
        // 先获取旧记录用于计算差额，必须在更新前获取
        Record oldRecord = this.getById(record.getId());
        if (oldRecord == null) {
            return false;
        }
        
        // 保存旧金额
        BigDecimal oldAmount = oldRecord.getAmount() == null ? BigDecimal.ZERO : oldRecord.getAmount();
        Long ledgerId = oldRecord.getLedgerId();

        // 1. 更新记录
        boolean updated = this.updateById(record);
        if (!updated) {
            return false;
        }

        // 2. 更新礼单统计数据 (差额修正)
        Ledger ledger = ledgerService.getById(ledgerId);
        if (ledger != null) {
            BigDecimal currentTotalAmount = ledger.getTotalAmount() == null ? BigDecimal.ZERO : ledger.getTotalAmount();
            BigDecimal newAmount = record.getAmount() == null ? BigDecimal.ZERO : record.getAmount();

            // 新总额 = 原总额 - 旧金额 + 新金额
            BigDecimal newTotalAmount = currentTotalAmount.subtract(oldAmount).add(newAmount);
            if (newTotalAmount.compareTo(BigDecimal.ZERO) < 0) {
                newTotalAmount = BigDecimal.ZERO;
            }

            ledger.setTotalAmount(newTotalAmount);
            ledgerService.updateById(ledger);
        }

        return true;
    }
}
