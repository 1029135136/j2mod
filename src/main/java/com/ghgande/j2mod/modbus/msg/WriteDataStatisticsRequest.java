/*
 * Copyright 2002-2016 jamod & j2mod development teams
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

public class WriteDataStatisticsRequest extends ModbusRequest {
    private int reference;
    private Register[] registers;

    public WriteDataStatisticsRequest() {
        setFunctionCode(Modbus.WRITE_DATA_STATISTICS);
        setDataLength(5);
    }

    public WriteDataStatisticsRequest(int first, Register[] registers) {
        setFunctionCode(Modbus.WRITE_DATA_STATISTICS);
        setReference(first);
        setRegisters(registers);
        setDataLength(5 + (registers == null ? 0 : registers.length * 2));
    }

    @Override
    public ModbusResponse getResponse() {
        return updateResponseWithHeader(new WriteDataStatisticsResponse());
    }

    @Override
    public ModbusResponse createResponse(AbstractModbusListener listener) {
        WriteDataStatisticsResponse response;
        Register[] regs;
        ProcessImage procimg = listener.getProcessImage(getUnitID());
        try {
            regs = procimg.getRegisterRange(getReference(), getWordCount());
            for (int i = 0; i < regs.length; i++) {
                regs[i].setValue(this.getRegister(i).getValue());
            }
        } catch (IllegalAddressException iaex) {
            return createExceptionResponse(Modbus.ILLEGAL_ADDRESS_EXCEPTION);
        }
        response = (WriteDataStatisticsResponse)getResponse();
        response.setReference(getReference());
        response.setWordCount(getWordCount());
        return response;
    }

    public int getReference() { return reference; }
    public void setReference(int ref) { this.reference = ref; }

    public synchronized Register[] getRegisters() {
        if (registers == null) return new Register[0];
        Register[] dest = new Register[registers.length];
        System.arraycopy(registers, 0, dest, 0, dest.length);
        return dest;
    }

    public synchronized void setRegisters(Register[] registers) {
        if (registers == null) {
            this.registers = null;
            setDataLength(5);
        } else {
            this.registers = Arrays.copyOf(registers, registers.length);
            setDataLength(5 + registers.length * 2);
        }
    }

    public Register getRegister(int index) {
        if (index < 0 || index >= getWordCount()) {
            throw new IndexOutOfBoundsException();
        }
        return registers[index];
    }

    public int getRegisterValue(int index) {
        return getRegister(index).toUnsignedShort();
    }

    public int getByteCount() { return getWordCount() * 2; }
    public int getWordCount() { return registers == null ? 0 : registers.length; }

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
        if (registers != null) len += registers.length * 2;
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
