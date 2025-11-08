/*
 * Copyright 2002-2016 jamod & j2mod development teams
 */
package com.ghgande.j2mod.modbus.msg;

import com.ghgande.j2mod.modbus.Modbus;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class WriteScriptRegisterResponse extends ModbusResponse {
    private int wordCount;
    private int reference;

    public WriteScriptRegisterResponse() {
        super();
        setFunctionCode(Modbus.WRITE_SCRIPT_REGISTER);
        setDataLength(4);
    }

    public WriteScriptRegisterResponse(int reference, int wordCount) {
        super();
        setFunctionCode(Modbus.WRITE_SCRIPT_REGISTER);
        setDataLength(4);
        this.reference = reference;
        this.wordCount = wordCount;
    }

    public int getReference() { return reference; }
    public void setReference(int ref) { this.reference = ref; }
    public int getByteCount() { return wordCount * 2; }
    public int getWordCount() { return wordCount; }
    public void setWordCount(int count) { this.wordCount = count; }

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
