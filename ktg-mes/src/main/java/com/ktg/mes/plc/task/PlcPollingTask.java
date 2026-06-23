package com.ktg.mes.plc.task;

import com.ktg.mes.plc.config.PlcSerialProperties;
import com.ktg.mes.plc.service.IPlcCollectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * PLC 串口定时轮询任务。
 * 周期由 plc.serial.poll-interval 配置(ms)，需 plc.serial.enabled=true 才执行。
 *
 * @author ktg-mes
 */
@Component
public class PlcPollingTask {

    private static final Logger log = LoggerFactory.getLogger(PlcPollingTask.class);

    @Autowired
    private PlcSerialProperties serialProperties;

    @Autowired
    private IPlcCollectService plcCollectService;

    /**
     * 固定延迟轮询。fixedDelayString 支持读取配置占位符。
     */
    @Scheduled(fixedDelayString = "${plc.serial.poll-interval:5000}")
    public void poll() {
        if (!serialProperties.isEnabled()) {
            return;
        }
        try {
            plcCollectService.collectOnce();
        } catch (Exception e) {
            log.error("PLC 轮询任务异常: {}", e.getMessage());
        }
    }
}
