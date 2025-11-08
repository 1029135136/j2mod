/*
 * Copyright 2002-2016 jamod & j2mod development teams
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.ghgande.j2mod.modbus.msg;

import com.ghgande.j2mod.modbus.Modbus;
import com.ghgande.j2mod.modbus.net.AbstractModbusListener;
import com.ghgande.j2mod.modbus.procimg.IllegalAddressException;
import com.ghgande.j2mod.modbus.procimg.ProcessImage;
import com.ghgande.j2mod.modbus.procimg.Register;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * Class implementing a <tt>ReadLogRegisterRequest</tt>.
 * This is a non-standard function code (0x65) for reading log registers
 * from special devices.
 *
 * IMPORTANT: Each log entry is 8 bytes (equivalent to 4 standard Modbus registers).
 * The count parameter represents the number of log entries, not standard registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadLogRegisterRequest extends ModbusRequest {

    // instance attributes
    private int reference;
    private int logEntryCount;  // Number of log entries (each 8 bytes)

    /**
     * Constructs a new <tt>ReadLogRegisterRequest</tt> instance.
     */
    public ReadLogRegisterRequest() {
        super();
        setFunctionCode(Modbus.READ_LOG_REGISTER);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>ReadLogRegisterRequest</tt> instance with a
     * given reference and count of log entries to be read.
     *
     * @param ref   the reference number of the log entry to read from.
     * @param count the number of log entries to be read (each entry is 8 bytes).
     */
    public ReadLogRegisterRequest(int ref, int count) {
        super();
        setFunctionCode(Modbus.READ_LOG_REGISTER);
        setDataLength(4);
        setReference(ref);
        setLogEntryCount(count);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new ReadLogRegisterResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        ReadLogRegisterResponse response;
        Register[] regs;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. get log registers
        // Each log entry = 8 bytes = 4 standard registers
        // So we need to read (logEntryCount * 4) standard registers
        try {
            int standardRegisterCount = logEntryCount * 4;
            regs = procimg.getRegisterRange(getReference(), standardRegisterCount);
        }
        catch (IllegalAddressException e) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (ReadLogRegisterResponse)getResponse();
        response.setRegisters(regs);

        return response;
    }

    /**
     * Returns the reference of the log entry to start reading from.
     *
     * @return the reference of the log entry to start reading from as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the log entry to start reading from.
     *
     * @param ref the reference of the log entry to start reading from.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the number of log entries to be read.
     * Each log entry is 8 bytes.
     *
     * @return the number of log entries to be read as <tt>int</tt>.
     */
    public int getLogEntryCount() {
        return logEntryCount;
    }

    /**
     * Sets the number of log entries to be read.
     * Each log entry is 8 bytes.
     *
     * @param count the number of log entries to be read.
     */
    public void setLogEntryCount(int count) {
        this.logEntryCount = count;
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.writeShort(reference);
        dout.writeShort(logEntryCount);
    }

    @Override
    public void readData(DataInput din) throws IOException {
        reference = din.readUnsignedShort();
        logEntryCount = din.readUnsignedShort();
    }

    @Override
    public byte[] getMessage() {
        byte[] result = new byte[4];

        result[0] = (byte)((reference >> 8) & 0xff);
        result[1] = (byte)(reference & 0xff);
        result[2] = (byte)((logEntryCount >> 8) & 0xff);
        result[3] = (byte)(logEntryCount & 0xff);

        return result;
    }
}
