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
 * Class implementing a <tt>ReadDataStatisticsRequest</tt>.
 * This is a non-standard function code (0x69) for reading data statistics
 * from special devices.
 *
 * IMPORTANT: Each data statistics entry is 8 bytes (equivalent to 4 standard Modbus registers).
 * The count parameter represents the number of data statistics entries, not standard registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadDataStatisticsRequest extends ModbusRequest {

    // instance attributes
    private int reference;
    private int dataStatisticsCount;  // Number of data statistics entries (each 8 bytes)

    /**
     * Constructs a new <tt>ReadDataStatisticsRequest</tt> instance.
     */
    public ReadDataStatisticsRequest() {
        super();
        setFunctionCode(Modbus.READ_DATA_STATISTICS);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>ReadDataStatisticsRequest</tt> instance with a
     * given reference and count of data statistics entries to be read.
     *
     * @param ref   the reference number of the data statistics entry to read from.
     * @param count the number of data statistics entries to be read (each entry is 8 bytes).
     */
    public ReadDataStatisticsRequest(int ref, int count) {
        super();
        setFunctionCode(Modbus.READ_DATA_STATISTICS);
        setDataLength(4);
        setReference(ref);
        setDataStatisticsCount(count);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new ReadDataStatisticsResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        ReadDataStatisticsResponse response;
        Register[] regs;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. get data statistics registers
        // Each data statistics entry = 8 bytes = 4 standard registers
        // So we need to read (dataStatisticsCount * 4) standard registers
        try {
            int standardRegisterCount = dataStatisticsCount * 4;
            regs = procimg.getRegisterRange(getReference(), standardRegisterCount);
        }
        catch (IllegalAddressException e) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (ReadDataStatisticsResponse)getResponse();
        response.setRegisters(regs);

        return response;
    }

    /**
     * Returns the reference of the data statistics entry to start reading from.
     *
     * @return the reference of the data statistics entry to start reading from as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the data statistics entry to start reading from.
     *
     * @param ref the reference of the data statistics entry to start reading from.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the number of data statistics entries to be read.
     * Each data statistics entry is 8 bytes.
     *
     * @return the number of data statistics entries to be read as <tt>int</tt>.
     */
    public int getDataStatisticsCount() {
        return dataStatisticsCount;
    }

    /**
     * Sets the number of data statistics entries to be read.
     * Each data statistics entry is 8 bytes.
     *
     * @param count the number of data statistics entries to be read.
     */
    public void setDataStatisticsCount(int count) {
        this.dataStatisticsCount = count;
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.writeShort(reference);
        dout.writeShort(dataStatisticsCount);
    }

    @Override
    public void readData(DataInput din) throws IOException {
        reference = din.readUnsignedShort();
        dataStatisticsCount = din.readUnsignedShort();
    }

    @Override
    public byte[] getMessage() {
        byte[] result = new byte[4];

        result[0] = (byte)((reference >> 8) & 0xff);
        result[1] = (byte)(reference & 0xff);
        result[2] = (byte)((dataStatisticsCount >> 8) & 0xff);
        result[3] = (byte)(dataStatisticsCount & 0xff);

        return result;
    }
}
