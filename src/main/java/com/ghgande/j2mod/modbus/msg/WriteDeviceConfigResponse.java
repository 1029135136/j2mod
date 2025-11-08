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
 * Class implementing a <tt>WriteDeviceConfigResponse</tt>.
 * This is a non-standard function code (0x46) response for writing device
 * configuration to special devices.
 *
 * The response echoes back the starting address and the number of registers written.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class WriteDeviceConfigResponse extends ModbusResponse {

    // instance attributes
    private int wordCount;
    private int reference;

    /**
     * Constructs a new <tt>WriteDeviceConfigResponse</tt> instance.
     */
    public WriteDeviceConfigResponse() {
        super();
        setFunctionCode(Modbus.WRITE_DEVICE_CONFIG);
        setDataLength(4);
    }

    /**
     * Constructs a new <tt>WriteDeviceConfigResponse</tt> instance.
     *
     * @param reference the offset to start writing from.
     * @param wordCount the number of words (registers) written.
     */
    public WriteDeviceConfigResponse(int reference, int wordCount) {
        super();
        setFunctionCode(Modbus.WRITE_DEVICE_CONFIG);
        setDataLength(4);
        this.reference = reference;
        this.wordCount = wordCount;
    }

    public int getReference() {
        return reference;
    }

    public void setReference(int ref) {
        this.reference = ref;
    }

    public int getByteCount() {
        return wordCount * 2;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int count) {
        this.wordCount = count;
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.write(getMessage());
    }

    @Override
    public void readData(DataInput din) throws IOException {
        setReference(din.readUnsignedShort());
        setWordCount(din.readUnsignedShort());
        setDataLength(4);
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
