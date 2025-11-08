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
import com.ghgande.j2mod.modbus.procimg.Register;
import com.ghgande.j2mod.modbus.procimg.SimpleRegister;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

/**
 * Class implementing a <tt>ReadDeviceConfigResponse</tt>.
 * This is a non-standard function code (0x45) response for reading device
 * configuration from special devices.
 *
 * Each config register is 2 bytes, same as standard Modbus registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadDeviceConfigResponse extends ModbusResponse {

    // instance attributes
    private int byteCount;
    private Register[] registers;

    /**
     * Constructs a new <tt>ReadDeviceConfigResponse</tt> instance.
     */
    public ReadDeviceConfigResponse() {
        super();
        setFunctionCode(Modbus.READ_DEVICE_CONFIG);
    }

    /**
     * Constructs a new <tt>ReadDeviceConfigResponse</tt> instance.
     *
     * @param registers the Register[] holding device config registers.
     */
    public ReadDeviceConfigResponse(Register[] registers) {
        super();
        setFunctionCode(Modbus.READ_DEVICE_CONFIG);
        setDataLength(registers == null ? 0 : (registers.length * 2 + 1));
        this.registers = registers == null ? null : Arrays.copyOf(registers, registers.length);
        byteCount = registers == null ? 0 : (registers.length * 2);
    }

    public int getByteCount() {
        return byteCount;
    }

    public int getWordCount() {
        return byteCount / 2;
    }

    public Register getRegister(int index) {
        if (registers == null) {
            throw new IndexOutOfBoundsException("No registers defined!");
        }
        if (index < 0) {
            throw new IndexOutOfBoundsException("Negative index: " + index);
        }
        if (index >= getWordCount()) {
            throw new IndexOutOfBoundsException(index + " > " + getWordCount());
        }
        return registers[index];
    }

    public int getRegisterValue(int index) throws IndexOutOfBoundsException {
        return getRegister(index).toUnsignedShort();
    }

    public synchronized Register[] getRegisters() {
        if (registers == null) {
            return new Register[0];
        }
        Register[] dest = new Register[registers.length];
        System.arraycopy(registers, 0, dest, 0, dest.length);
        return dest;
    }

    public synchronized void setRegisters(Register[] registers) {
        byteCount = registers == null ? 0 : registers.length * 2;
        this.registers = registers == null ? null : Arrays.copyOf(registers, registers.length);
        setDataLength(byteCount + 1);
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.writeByte(byteCount);
        for (int k = 0; k < getWordCount(); k++) {
            dout.write(registers[k].toBytes());
        }
    }

    @Override
    public void readData(DataInput din) throws IOException {
        byteCount = din.readUnsignedByte();
        registers = new Register[getWordCount()];
        for (int k = 0; k < getWordCount(); k++) {
            registers[k] = new SimpleRegister(din.readByte(), din.readByte());
        }
        setDataLength(byteCount + 1);
    }

    @Override
    public byte[] getMessage() {
        byte[] result = new byte[getWordCount() * 2 + 1];
        int offset = 0;
        result[offset++] = (byte)byteCount;
        for (Register register : registers) {
            byte[] data = register.toBytes();
            result[offset++] = data[0];
            result[offset++] = data[1];
        }
        return result;
    }
}
