# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

j2mod is a Java Modbus protocol implementation library supporting TCP, UDP, RTU over TCP, Serial RTU and Serial ASCII in both Master and Slave configurations. This is a fork of the original jamod library that has been extensively refactored with production-ready code and comprehensive JUnit tests.

**Key Dependencies:**
- jSerialComm for serial communications
- slf4j for logging facade
- Java 8+ (JRE 1.8 minimum)

## Build System and Commands

The project uses **Maven** as the build system:

- **Build the project**: `mvn compile`
- **Run tests**: `mvn test`
- **Package**: `mvn package` (creates standard JAR)
- **Create distribution**: `mvn package` (also creates jar-with-dependencies via assembly plugin)
- **Clean**: `mvn clean`
- **Install locally**: `mvn install`
- **Deploy**: `mvn deploy` (requires proper credentials for Sonatype OSSRH)

The main class is `com.ghgande.j2mod.modbus.util.ModPoll` which provides a ModPoll-compatible command-line tool.

## Architecture and Code Structure

### Core Package Structure

**`com.ghgande.j2mod.modbus`** - Root package containing:
- `Modbus.java` - Core interface with protocol constants and function codes
- Exception classes (`ModbusException`, `ModbusIOException`, `ModbusSlaveException`)

**`facade`** - High-level facade classes for simplified API usage:
- `AbstractModbusMaster` - Base class for all master implementations with common functionality
- `ModbusTCPMaster` - TCP/IP master implementation
- `ModbusUDPMaster` - UDP master implementation  
- `ModbusSerialMaster` - Serial (RTU/ASCII) master implementation

**`io`** - Transport layer implementations:
- `AbstractModbusTransport` - Base transport class
- `ModbusTCPTransport`, `ModbusUDPTransport` - Network transports
- `ModbusSerialTransport`, `ModbusASCIITransport`, `ModbusRTUTransport` - Serial transports
- `ModbusTransaction` classes for request/response handling

**`msg`** - Modbus message implementations:
- `ModbusMessage` hierarchy for all request/response messages
- Individual message classes for each function code (ReadCoils, WriteCoils, etc.)
- Exception response classes

**`net`** - Network connection management:
- Listener classes for TCP/UDP/Serial slave implementations
- Connection handler classes for managing client connections
- Master connection classes for client-side connections

**`procimg`** - Process image abstractions:
- Register, InputRegister interfaces for data modeling
- ProcessImage interface for slave data representation
- BitVector for coil/discrete state handling

**`slave`** - Slave/server implementations
- Slave listener and handler classes

**`util`** - Utility classes:
- `ModPoll` - Command-line tool mimicking the standard ModPoll utility
- `BitVector` - Bit manipulation utilities
- `SerialParameters` - Serial port configuration

### Key Architectural Patterns

1. **Facade Pattern**: The facade package provides simplified high-level APIs hiding the complexity of transport, transactions, and message handling

2. **Strategy Pattern**: Different transport implementations (TCP, UDP, Serial RTU, ASCII) implement the same abstract transport interface

3. **Template Method**: AbstractModbusMaster defines the common workflow, with concrete implementations providing transport-specific details

4. **Factory Pattern**: Used for creating appropriate message types and transport instances

### Testing Infrastructure

All test files have been removed from the current working tree but the project supports comprehensive testing. The original test structure included:
- Unit tests for all major components
- Integration tests for TCP/UDP/Serial communication
- Mock and stub implementations for testing
- External tool integration tests using modpoll

### Development Notes

- **Java Version**: Now requires Java 9+ for module system support (previously Java 8+)
- **Module System**: Fully modularized with `module-info.java` 
- Uses Maven bundle plugin for OSGi compatibility
- Assembly plugin creates fat JARs with dependencies included
- Serial communication requires native libraries (provided by jSerialComm)
- Supports proxy configuration for network connections
- Thread-safe facade implementations with synchronized methods

## Java Module System Support

The project has been migrated to support Java Platform Module System (JPMS). Key changes:

### Module Declaration
- Module name: `com.ghgande.j2mod`
- Location: `src/main/java/module-info.java`
- Exports all public API packages
- Declares dependencies on `org.slf4j` and `com.fazecast.jSerialComm`

### Build Configuration Updates
- Maven Compiler Plugin updated to version 3.11.0
- Java target version changed from 8 to 9 (using `<release>9</release>`)
- Maven JAR Plugin updated to 3.3.0 with Automatic-Module-Name manifest entry

### Migration Considerations
- **Breaking Change**: Requires Java 9+ runtime
- All public packages are explicitly exported
- Dependencies are properly modularized
- Backward compatibility maintained for non-modular usage via Automatic-Module-Name