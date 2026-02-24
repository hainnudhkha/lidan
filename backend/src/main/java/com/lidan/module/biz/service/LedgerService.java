package com.lidan.module.biz.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lidan.module.biz.entity.Ledger;
import com.lidan.module.biz.entity.Record;
import com.lidan.module.biz.mapper.LedgerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService extends ServiceImpl<LedgerMapper, Ledger> {

    @Autowired
    @Lazy
    private RecordService recordService;

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteLedger(Long id) {
        // 1. 删除关联的礼金记录
        recordService.lambdaUpdate().eq(Record::getLedgerId, id).remove();
        
        // 2. 删除礼单
        return this.removeById(id);
    }
}
