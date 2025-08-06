package com.kylin.common.weixin.pay;

import com.kylin.common.weixin.common.config.PayProperties;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import com.wechat.pay.java.service.refund.model.Refund;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 退款服务
 * 
 * @author wuhao
 * @version 1.0 - 2024/12/23
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "la.weixin.pay", name = "enable", havingValue = "true")
public class RefundPayService {

    @Autowired
    private PayProperties payProperties;

    @Autowired
    private PayConfigService payConfigService;

    private RefundService service;

    @PostConstruct
    public void initialize() {
        log.info("初始化微信支付退款服务");
        service = new RefundService.Builder().config(payConfigService.getConfig()).build();
        log.info("微信支付退款服务初始化完成");
    }

    /**
     * 退款
     * @param outTradeNo 订单号
     * @param outRefundNo 退款单号
     * @param reason  退款原因
     * @param totalFee 订单金额
     * @param refundFee 退款金额
     *
     * @author wuhao
     */
    public Refund create(String outTradeNo, String outRefundNo, String reason, Long totalFee, Long refundFee) {
        CreateRequest request = new CreateRequest();
        request.setOutTradeNo(outTradeNo);
        request.setOutRefundNo(outRefundNo);
        // 退款原因
        request.setReason(reason);
        AmountReq amount = new AmountReq();
        amount.setRefund(refundFee);
        amount.setTotal(refundFee);
        amount.setCurrency("CNY");
        request.setAmount(amount);
        request.setNotifyUrl(payProperties.getRefundNotifyUrl());
        return service.create(request);
    }

}
