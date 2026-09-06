package com.kylin.common.weixin.pay;

import com.wechat.pay.java.service.transferbatch.TransferBatchService;
import com.wechat.pay.java.service.transferbatch.model.InitiateBatchTransferRequest;
import com.wechat.pay.java.service.transferbatch.model.InitiateBatchTransferResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * 商家转账
 * @author wuhao
 * @version 1.0 - 2025/1/16
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "la.weixin.pay", name = "enable", havingValue = "true")
public class TransferPayService {

    @Autowired
    private PayConfigService payConfigService;

    private TransferBatchService service;

    @PostConstruct
    public void initialize() {
        service = new TransferBatchService.Builder().config(payConfigService.getConfig()).build();
    }

    /** 发起商家转账 */
    public InitiateBatchTransferResponse initiateBatchTransfer(InitiateBatchTransferRequest request) {
        return service.initiateBatchTransfer(request);
    }

}
