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
 * Class implementing a <tt>ClearLogRegisterRequest</tt>.
 * This is a non-standard function code (0x66) for clearing log registers
 * from special devices.
 *
 * IMPORTANT: Each log entry is 8 bytes (equivalent to 4 standard Modbus registers).
 * The count parameter represents the number of log entries to clear, not standard registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ClearLogRegisterRequest extends ModbusRequest {

    // instance attributes
    private int reference;
    private int logEntryCount;  // Number of log entries to clear (each 8 bytes)

    /**
     * Constructs a new <tt>ClearLogRegisterRequest</tt> instance.
     */
    public ClearLogRegisterRequest() {
        super();
        setFunctionCode(Modbus.CLEAR_LOG_REGISTER);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>ClearLogRegisterRequest</tt> instance with a
     * given reference and count of log entries to be cleared.
     *
     * @param ref   the reference number of the log entry to start clearing from.
     * @param count the number of log entries to be cleared (each entry is 8 bytes).
     */
    public ClearLogRegisterRequest(int ref, int count) {
        super();
        setFunctionCode(Modbus.CLEAR_LOG_REGISTER);
        setDataLength(4);
        setReference(ref);
        setLogEntryCount(count);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new ClearLogRegisterResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        ClearLogRegisterResponse response;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. Clear log entries
        // Each log entry = 8 bytes = 4 standard registers
        // Implementation note: The actual clearing logic should be implemented
        // in the device/slave logic. Here we just verify the address is valid.
        try {
            int standardRegisterCount = logEntryCount * 4;
            Register[] regs = procimg.getRegisterRange(getReference(), standardRegisterCount);

            // Clear the registers (set to zero or device-specific clearing logic)
            for (Register reg : regs) {
                reg.setValue(0);
            }
        }
        catch (IllegalAddressException e) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (ClearLogRegisterResponse)getResponse();
        response.setReference(getReference());
        response.setLogEntryCount(getLogEntryCount());

        return response;
    }

    /**
     * Returns the reference of the log entry to start clearing from.
     *
     * @return the reference of the log entry as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the log entry to start clearing from.
     *
     * @param ref the reference of the log entry.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the number of log entries to be cleared.
     * Each log entry is 8 bytes.
     *
     * @return the number of log entries to be cleared as <tt>int</tt>.
     */
    public int getLogEntryCount() {
        return logEntryCount;
    }

    /**
     * Sets the number of log entries to be cleared.
     * Each log entry is 8 bytes.
     *
     * @param count the number of log entries to be cleared.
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
