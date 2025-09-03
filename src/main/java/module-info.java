/**
 * J2Mod - Java Modbus implementation
 * Supports Modbus TCP, UDP, RTU over TCP, Serial RTU and Serial ASCII
 * in both Master and Slave configurations.
 *
 * @author j2mod development team
 * @version 3.2.2
 */
module com.ghgande.j2mod {
    
    // External dependencies
    requires transitive org.slf4j;
    requires transitive com.fazecast.jSerialComm;
    
    // Java platform modules
    requires java.base;
    
    // Export public API packages
    exports com.ghgande.j2mod.modbus;
    exports com.ghgande.j2mod.modbus.facade;
    exports com.ghgande.j2mod.modbus.io;
    exports com.ghgande.j2mod.modbus.msg;
    exports com.ghgande.j2mod.modbus.net;
    exports com.ghgande.j2mod.modbus.procimg;
    exports com.ghgande.j2mod.modbus.slave;
    exports com.ghgande.j2mod.modbus.util;
    
    // Optional: Provide service implementations if needed
    // uses org.slf4j.spi.SLF4JServiceProvider;
    
    // Optional: Provide services if this module offers any SPI implementations
    // provides SomeServiceInterface with SomeServiceImplementation;
}