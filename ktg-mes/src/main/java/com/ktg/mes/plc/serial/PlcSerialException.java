package com.ktg.mes.plc.serial;

/**
 * 串口操作异常。
 *
 * @author ktg-mes
 */
public class PlcSerialException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PlcSerialException(String message) {
        super(message);
    }

    public PlcSerialException(String message, Throwable cause) {
        super(message, cause);
    }
}
