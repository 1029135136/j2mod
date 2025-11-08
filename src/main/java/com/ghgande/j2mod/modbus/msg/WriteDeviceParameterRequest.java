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
import com.ghgande.j2mod.modbus.procimg.SimpleRegister;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

/**
 * Class implementing a <tt>WriteDeviceParameterRequest</tt>.
 * This is a non-standard function code (0x44) for writing device parameters
 * to special devices.
 *
 * Each parameter register is 2 bytes, same as standard Modbus registers.
 *
 * @author j2mod development team
 * @version 2.0
 */
public class WriteDeviceParameterRequest extends ModbusRequest {

    private int reference;
    private Register[] registers;

    /**
     * Constructs a new <tt>WriteDeviceParameterRequest</tt> instance with a
     * given starting reference and values to be written.
     *
     * @param first     the address of the first parameter register to write to.
     * @param registers the registers to be written.
     */
    public WriteDeviceParameterRequest(int first, Register[] registers) {
        setFunctionCode(Modbus.WRITE_DEVICE_PARAMETER);
        setReference(first);
        setRegisters(registers);
        setDataLength(5 + (registers == null ? 0 : registers.length * 2));
    }

    /**
     * Constructs a new <tt>WriteDeviceParameterRequest</tt> instance.
     */
    public WriteDeviceParameterRequest() {
        setFunctionCode(Modbus.WRITE_DEVICE_PARAMETER);
        setDataLength(5);
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new WriteDeviceParameterResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        WriteDeviceParameterResponse response;
        Register[] regs;

        // 1. get process image
        ProcessImage procimg = listener.getProcessImage(getUnitID());

        // 2. get registers
        try {
            regs = procimg.getRegisterRange(getReference(), getWordCount());
            // 3. set Register values
            for (int i = 0; i < regs.length; i++) {
                regs[i].setValue(this.getRegister(i).getValue());
            }
        }
        catch (IllegalAddressException iaex) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }

        response = (WriteDeviceParameterResponse)getResponse();
        response.setReference(getReference());
        response.setWordCount(getWordCount());

        return response;
    }

    /**
     * Returns the reference of the register to start writing to
     * with this <tt>WriteDeviceParameterRequest</tt>.
     *
     * @return the reference of the register to start writing to as <tt>int</tt>.
     */
    public int getReference() {
        return reference;
    }

    /**
     * Sets the reference of the register to write to with this
     * <tt>WriteDeviceParameterRequest</tt>.
     *
     * @param ref the reference of the register to start writing to as an <tt>int</tt>.
     */
    public void setReference(int ref) {
        this.reference = ref;
    }

    /**
     * Returns the registers to be written with this
     * <tt>WriteDeviceParameterRequest</tt>.
     *
     * @return the registers to be written as <tt>Register[]</tt>.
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
     * Sets the registers to be written with this
     * <tt>WriteDeviceParameterRequest</tt>.
     *
     * @param registers the registers to be written as <tt>Register[]</tt>.
     */
    public synchronized void setRegisters(Register[] registers) {
        if (registers == null) {
            this.registers = null;
            setDataLength(5);
        }
        else {
            this.registers = Arrays.copyOf(registers, registers.length);
            setDataLength(5 + registers.length * 2);
        }
    }

    /**
     * Returns the <tt>Register</tt> at the given position.
     *
     * @param index the relative index of the <tt>Register</tt>.
     *
     * @return the register as <tt>Register</tt>.
     *
     * @throws IndexOutOfBoundsException if the index is out of bounds.
     */
    public Register getRegister(int index) throws IndexOutOfBoundsException {
        if (index < 0) {
            throw new IndexOutOfBoundsException(index + " < 0");
        }

        if (index >= getWordCount()) {
            throw new IndexOutOfBoundsException(index + " > " + getWordCount());
        }

        return registers[index];
    }

    /**
     * Returns the value of the specified register.
     *
     * @param index the index of the desired register.
     *
     * @return the value as an <tt>int</tt>.
     *
     * @throws IndexOutOfBoundsException if the index is out of bounds.
     */
    public int getRegisterValue(int index) throws IndexOutOfBoundsException {
        return getRegister(index).toUnsignedShort();
    }

    /**
     * Returns the number of bytes representing the values to be written.
     *
     * @return the number of bytes to be written as <tt>int</tt>.
     */
    public int getByteCount() {
        return getWordCount() * 2;
    }

    /**
     * Returns the number of words to be written.
     *
     * @return the number of words to be written as <tt>int</tt>.
     */
    public int getWordCount() {
        if (registers == null) {
            return 0;
        }
        return registers.length;
    }

    @Override
    public void writeData(DataOutput output) throws IOException {
        output.write(getMessage());
    }

    @Override
    public void readData(DataInput input) throws IOException {
        reference = input.readUnsignedShort();
        int registerCount = input.readUnsignedShort();
        int byteCount = input.readUnsignedByte();

        byte[] buffer = new byte[byteCount];
        input.readFully(buffer, 0, byteCount);

        int offset = 0;
        registers = new Register[registerCount];

        for (int register = 0; register < registerCount; register++) {
            registers[register] = new SimpleRegister(buffer[offset], buffer[offset + 1]);
            offset += 2;
        }
    }

    @Override
    public byte[] getMessage() {
        int len = 5;

        if (registers != null) {
            len += registers.length * 2;
        }

        byte[] result = new byte[len];
        int registerCount = registers != null ? registers.length : 0;

        result[0] = (byte)((reference >> 8) & 0xff);
        result[1] = (byte)(reference & 0xff);
        result[2] = (byte)((registerCount >> 8) & 0xff);
        result[3] = (byte)(registerCount & 0xff);
        result[4] = (byte)(registerCount * 2);

        int offset = 5;

        for (int i = 0; i < registerCount; i++) {
            byte[] bytes = registers[i].toBytes();
            result[offset++] = bytes[0];
            result[offset++] = bytes[1];
        }

        return result;
    }
}
