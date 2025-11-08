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
 * Class implementing a <tt>ReadVersionRegisterRequest</tt>.
 * This is a non-standard function code (0x42) for reading device software
 * and hardware version information from special devices.
 *
 * The request can optionally specify a reference address and word count,
 * allowing flexible version information retrieval.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadVersionRegisterRequest extends ModbusRequest {

    // instance attributes
    private int reference;
    private int wordCount;

    /**
     * Constructs a new <tt>ReadVersionRegisterRequest</tt> instance.
     * Default constructor creates a request with reference 0 and word count 0,
     * which typically requests all available version information.
     */
    public ReadVersionRegisterRequest() {
        super();
        setFunctionCode(Modbus.READ_VERSION_REGISTER);
        setDataLength(4);
        this.reference = 0;
        this.wordCount = 0;
    }

    /**
     * Constructs a new <tt>ReadVersionRegisterRequest</tt> instance with a
     * given reference and count of words to be read.
     *
     * @param ref   the reference number of the version register to read from.
     * @param count the number of words to be read.
     */
    public ReadVersionRegisterRequest(int ref, int count) {
        super();
        setFunctionCode(Modbus.READ_VERSION_REGISTER);
        setDataLength(4);
        setReference(ref);
        setWordCount(count);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new ReadVersionRegisterResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        ReadVersionRegisterResponse response;
        Register[] regs;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. get version registers
        // Note: The actual implementation depends on how version information
        // is stored in your ProcessImage. You may need to implement a custom
        // method in ProcessImage for version registers.
        try {
            // For devices that store version info in regular register space
            regs = procimg.getRegisterRange(getReference(), getWordCount());
        }
        catch (IllegalAddressException e) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (ReadVersionRegisterResponse)getResponse();
        response.setRegisters(regs);

        return response;
    }

    /**
     * Returns the reference of the register to start reading from with this
     * <tt>ReadVersionRegisterRequest</tt>.
     *
     * @return the reference of the register to start reading from as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the register to start reading from with this
     * <tt>ReadVersionRegisterRequest</tt>.
     *
     * @param ref the reference of the register to start reading from.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the number of words to be read with this
     * <tt>ReadVersionRegisterRequest</tt>.
     *
     * @return the number of words to be read as <tt>int</tt>.
     */
    public int getWordCount() {
        return wordCount;
    }

    /**
     * Sets the number of words to be read with this
     * <tt>ReadVersionRegisterRequest</tt>.
     *
     * @param count the number of words to be read.
     */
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
