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
 * Class implementing a <tt>ReadScriptRegisterResponse</tt>.
 * This is a non-standard function code (0x67) response for reading log registers
 * from special devices.
 *
 * IMPORTANT: Each script entry is 8 bytes (equivalent to 4 standard Modbus registers).
 * The internal storage uses Register[] where each 4 consecutive registers represent
 * one script entry.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class ReadScriptRegisterResponse extends ModbusResponse {

    // instance attributes
    private int byteCount;
    private Register[] registers;  // Each 4 registers = 1 script entry (8 bytes)

    /**
     * Constructs a new <tt>ReadScriptRegisterResponse</tt> instance.
     */
    public ReadScriptRegisterResponse() {
        super();
        setFunctionCode(Modbus.READ_SCRIPT_REGISTER);
    }

    /**
     * Constructs a new <tt>ReadScriptRegisterResponse</tt> instance.
     *
     * @param registers the Register[] holding script data.
     *                  Every 4 registers represent one 8-byte script entry.
     */
    public ReadScriptRegisterResponse(Register[] registers) {
        super();
        setFunctionCode(Modbus.READ_SCRIPT_REGISTER);
        setDataLength(registers == null ? 0 : (registers.length * 2 + 1));
        this.registers = registers == null ? null : Arrays.copyOf(registers, registers.length);
        byteCount = registers == null ? 0 : (registers.length * 2);
    }

    /**
     * Returns the number of bytes in the response data.
     * This equals the number of script entries × 8.
     *
     * @return the number of bytes as <tt>int</tt>.
     */
    public int getByteCount() {
        return byteCount;
    }

    /**
     * Returns the number of script entries in the response.
     * Each script entry is 8 bytes (4 standard registers).
     *
     * @return the number of script entries as <tt>int</tt>.
     */
    public int getScriptCount() {
        return byteCount / 8;
    }

    /**
     * Returns the number of standard registers (each 2 bytes).
     *
     * @return the number of standard registers as <tt>int</tt>.
     */
    public int getRegisterCount() {
        return byteCount / 2;
    }

    /**
     * Returns a specific script entry as a byte array.
     * Each script entry is 8 bytes.
     *
     * @param index the index of the script entry (0-based).
     * @return an 8-byte array representing the script entry.
     * @throws IndexOutOfBoundsException if the index is out of bounds.
     */
    public byte[] getScriptEntry(int index) {
        if (registers == null) {
            throw new IndexOutOfBoundsException("No script entries defined!");
        }

        if (index < 0) {
            throw new IndexOutOfBoundsException("Negative index: " + index);
        }

        if (index >= getScriptCount()) {
            throw new IndexOutOfBoundsException(index + " >= " + getScriptCount());
        }

        // Each script entry = 4 registers = 8 bytes
        byte[] logEntry = new byte[8];
        int registerIndex = index * 4;

        for (int i = 0; i < 4; i++) {
            byte[] regBytes = registers[registerIndex + i].toBytes();
            logEntry[i * 2] = regBytes[0];
            logEntry[i * 2 + 1] = regBytes[1];
        }

        return logEntry;
    }

    /**
     * Returns the <tt>Register</tt> at the given position.
     *
     * @param index the index of the <tt>Register</tt>.
     * @return the register as <tt>Register</tt>.
     * @throws IndexOutOfBoundsException if the index is out of bounds.
     */
    public Register getRegister(int index) {
        if (registers == null) {
            throw new IndexOutOfBoundsException("No registers defined!");
        }

        if (index < 0) {
            throw new IndexOutOfBoundsException("Negative index: " + index);
        }

        if (index >= getRegisterCount()) {
            throw new IndexOutOfBoundsException(index + " >= " + getRegisterCount());
        }

        return registers[index];
    }

    /**
     * Returns the value of the register at the given position
     * interpreted as unsigned short.
     *
     * @param index the index of the register.
     * @return the value as <tt>int</tt>.
     * @throws IndexOutOfBoundsException if the index is out of bounds.
     */
    public int getRegisterValue(int index) throws IndexOutOfBoundsException {
        return getRegister(index).toUnsignedShort();
    }

    /**
     * Returns the reference to the array of registers.
     *
     * @return a <tt>Register[]</tt> instance.
     */
    public synchronized Register[] getRegisters() {
        if (registers == null) {
            return new Register[0];
        }
        Register[] dest = new Register[registers.length];
        System.arraycopy(registers, 0, dest, 0, dest.length);
        return dest;
    }

    /**
     * Sets the entire block of registers for this response.
     *
     * @param registers Array of registers to use.
     *                  Every 4 registers represent one 8-byte script entry.
     */
    public synchronized void setRegisters(Register[] registers) {
        byteCount = registers == null ? 0 : registers.length * 2;
        this.registers = registers == null ? null : Arrays.copyOf(registers, registers.length);
        setDataLength(byteCount + 1);
    }

    @Override
    public void writeData(DataOutput dout) throws IOException {
        dout.writeByte(byteCount);

        for (int k = 0; k < getRegisterCount(); k++) {
            dout.write(registers[k].toBytes());
        }
    }

    @Override
    public void readData(DataInput din) throws IOException {
        byteCount = din.readUnsignedByte();

        registers = new Register[getRegisterCount()];

        for (int k = 0; k < getRegisterCount(); k++) {
            registers[k] = new SimpleRegister(din.readByte(), din.readByte());
        }

        setDataLength(byteCount + 1);
    }

    @Override
    public byte[] getMessage() {
        byte[] result = new byte[getRegisterCount() * 2 + 1];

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
