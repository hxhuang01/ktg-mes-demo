package com.ktg.mes.plc.protocol;

/**
 * PLC 协议异常(帧格式 / FCS / 结束码错误)。
 *
 * @author ktg-mes
 */
public class PlcProtocolException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PlcProtocolException(String message) {
        super(message);
    }

    public PlcProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}
