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
 * Class implementing a <tt>ReadDeviceConfigRequest</tt>.
 * This is a non-standard function code (0x45) for reading device configuration
 * from special devices.
 *
 * Each config register is 2 bytes, same as standard Modbus registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadDeviceConfigRequest extends ModbusRequest {

    // instance attributes
    private int reference;
    private int wordCount;

    /**
     * Constructs a new <tt>ReadDeviceConfigRequest</tt> instance.
     */
    public ReadDeviceConfigRequest() {
        super();
        setFunctionCode(Modbus.READ_DEVICE_CONFIG);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>ReadDeviceConfigRequest</tt> instance with a
     * given reference and count of words to be read.
     *
     * @param ref   the reference number of the config register to read from.
     * @param count the number of config registers to be read.
     */
    public ReadDeviceConfigRequest(int ref, int count) {
        super();
        setFunctionCode(Modbus.READ_DEVICE_CONFIG);
        setDataLength(4);
        setReference(ref);
        setWordCount(count);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new ReadDeviceConfigResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        ReadDeviceConfigResponse response;
        Register[] regs;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. get device config registers
        try {
            regs = procimg.getRegisterRange(getReference(), getWordCount());
        }
        catch (IllegalAddressException e) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (ReadDeviceConfigResponse)getResponse();
        response.setRegisters(regs);

        return response;
    }

    public int getReference() {
        return reference;
    }

    public void setReference(int ref) {
        this.reference = ref;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int count) {
        this.wordCount = count;
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.writeShort(reference);
        dout.writeShort(wordCount);
    }

    @Override
    public void readData(DataInput din) throws IOException {
        reference = din.readUnsignedShort();
        wordCount = din.readUnsignedShort();
    }

    @Override
    public byte[] getMessage() {
        byte[] result = new byte[4];

        result[0] = (byte)((reference >> 8) & 0xff);
        result[1] = (byte)(reference & 0xff);
        result[2] = (byte)((wordCount >> 8) & 0xff);
        result[3] = (byte)(wordCount & 0xff);

        return result;
    }
}
