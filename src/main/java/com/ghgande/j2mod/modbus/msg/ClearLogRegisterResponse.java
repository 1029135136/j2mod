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

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * Class implementing a <tt>ClearLogRegisterResponse</tt>.
 * This is a non-standard function code (0x66) response for clearing log registers
 * from special devices.
 *
 * The response echoes back the starting address and the number of log entries cleared.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ClearLogRegisterResponse extends ModbusResponse {

    // instance attributes
    private int logEntryCount;  // Number of log entries cleared
    private int reference;

    /**
     * Constructs a new <tt>ClearLogRegisterResponse</tt> instance.
     */
    public ClearLogRegisterResponse() {
        super();
        setFunctionCode(Modbus.CLEAR_LOG_REGISTER);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>ClearLogRegisterResponse</tt> instance.
     *
     * @param reference the offset where clearing started.
     * @param logEntryCount the number of log entries that were cleared.
     */
    public ClearLogRegisterResponse(int reference, int logEntryCount) {
        super();
        setFunctionCode(Modbus.CLEAR_LOG_REGISTER);
        setDataLength(4);
        this.reference = reference;
        this.logEntryCount = logEntryCount;
    }

    /**
     * Returns the reference of the first log entry that was cleared.
     *
     * @return the reference as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the first log entry that was cleared.
     *
     * @param ref the reference as <tt>int</tt>.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the number of log entries that were cleared.
     * Each log entry is 8 bytes.
     *
     * @return the number of log entries as <tt>int</tt>.
     */
    public int getLogEntryCount() {
        return logEntryCount;
    }

    /**
     * Sets the number of log entries that were cleared.
     * Each log entry is 8 bytes.
     *
     * @param count the number of log entries as <tt>int</tt>.
     */
    public void setLogEntryCount(int count) {
        this.logEntryCount = count;
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.write(getMessage());
    }

    @Override
    public void readData(DataInput din) throws IOException {
        setReference(din.readUnsignedShort());
        setLogEntryCount(din.readUnsignedShort());
        setDataLength(4);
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
