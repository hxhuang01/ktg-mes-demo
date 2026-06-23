package com.ktg.mes.plc.controller;

import com.ktg.common.core.controller.BaseController;
import com.ktg.common.core.domain.AjaxResult;
import com.ktg.mes.plc.domain.PlcDataPoint;
import com.ktg.mes.plc.serial.PlcSerialClient;
import com.ktg.mes.plc.service.IPlcCollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * PLC 串口采集调试 Controller。
 *
 * @author ktg-mes
 */
@RestController
@RequestMapping("/mes/plc")
public class PlcCollectController extends BaseController {

    @Autowired
    private IPlcCollectService plcCollectService;

    @Autowired
    private PlcSerialClient serialClient;

    /**
     * 按默认配置手动触发一次采集。
     */
    @PostMapping("/collect")
    public AjaxResult collect() {
        PlcDataPoint point = plcCollectService.collectOnce();
        return point.isSuccess() ? AjaxResult.success(point) : AjaxResult.error(point.getError(), point);
    }

    /**
     * 指定地址手动读取一次。
     */
    @PostMapping("/read")
    public AjaxResult read(@RequestParam(defaultValue = "RD") String command,
                           @RequestParam(defaultValue = "0000") String address,
                           @RequestParam(defaultValue = "0001") String wordCount) {
        PlcDataPoint point = plcCollectService.collect(command, address, wordCount);
        return point.isSuccess() ? AjaxResult.success(point) : AjaxResult.error(point.getError(), point);
    }

    /**
     * 获取最近一次采集结果。
     */
    @GetMapping("/latest")
    public AjaxResult latest() {
        return AjaxResult.success(plcCollectService.getLatest());
    }

    /**
     * 查询串口连接状态。
     */
    @GetMapping("/status")
    public AjaxResult status() {
        return AjaxResult.success("open", serialClient.isOpen());
    }
}
