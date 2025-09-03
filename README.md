# 项目概述

本项目是 [j2mod](https://sourceforge.net/projects/j2mod/) 库的分支版本，最初源于 [jamod](http://jamod.sourceforge.net/) 项目。
该库经过了大量的重构和代码修复工作，并添加了完善的 JUnit 测试支持，确保库能够满足生产环境的使用要求。

本实现支持 Modbus TCP、UDP、RTU over TCP、Serial RTU 和 Serial ASCII 协议，并提供主站（Master）和从站（Slave）两种配置模式。
串行通信通过 [jSerialComm](http://fazecast.github.io/jSerialComm/) 实现，除了日志门面 [slf4j](https://www.slf4j.org/) 之外，不需要任何外部依赖。

**✨ v3.2.2+ 新特性**：完整支持 Java 模块系统（JPMS），提供合适的模块声明和增强的封装性。

有关库的使用说明，请访问 [wiki 文档](https://github.com/steveohara/j2mod/wiki) 

# 版本发布

## 稳定版本
稳定版本可从以下地址下载：

https://mvnrepository.com/artifact/com.ghgande/j2mod

## 快照版本
快照版本可从以下地址下载：

https://oss.sonatype.org/content/repositories/snapshots/com/ghgande/j2mod/

# 已知问题

* RTU over TCP 传输协议暂无单元测试覆盖
* 无法为 `ModbusSlave` 添加 `AbstractSerialTransportListener`，因此无法获知库在发送和接收之间切换的时机
* 需要重构以隐藏包组件，鼓励最佳实践的使用模式

# 项目依赖

* [jSerialComm](http://fazecast.github.io/jSerialComm/)  
  串行通信由 JSerialComm 处理，该库包含了大多数平台的本地实现。
* [slf4j](https://www.slf4j.org/)  
  日志门面，可与您的应用程序日志框架集成
* **Java 9+ （v3.2.1 及更早版本需要 JRE 1.8）**

## Java 模块系统支持

从 v3.2.2+ 版本开始，j2mod 完全模块化并支持 Java 平台模块系统（JPMS）：

- **模块名称**：`com.ghgande.j2mod`
- **自动模块名**：为非模块化项目提供支持
- **强封装性**：仅允许访问明确导出的包
- **明确依赖**：声明对 `org.slf4j` 和 `com.fazecast.jSerialComm` 的依赖
  
# 集成 j2mod

## Maven 依赖

### 标准方式 (适用于模块化和非模块化项目)
```xml
<dependency>
    <groupId>com.ghgande</groupId>
    <artifactId>j2mod</artifactId>
    <version>3.2.2-SNAPSHOT</version>
</dependency>
```

## Java 模块系统使用

### 在 module-info.java 中声明依赖

```java
module your.module.name {
    requires com.ghgande.j2mod;
    
    // 可选：如果需要传递依赖
    requires transitive com.ghgande.j2mod;
}
```

### 导出的包

j2mod 模块导出以下公共 API 包：

- `com.ghgande.j2mod.modbus` - 核心接口和常量
- `com.ghgande.j2mod.modbus.facade` - 高级门面 API（推荐使用）
- `com.ghgande.j2mod.modbus.io` - 传输层接口
- `com.ghgande.j2mod.modbus.msg` - Modbus 消息类型
- `com.ghgande.j2mod.modbus.net` - 网络连接管理
- `com.ghgande.j2mod.modbus.procimg` - 进程映像抽象
- `com.ghgande.j2mod.modbus.slave` - 从站实现
- `com.ghgande.j2mod.modbus.util` - 工具类

### 使用示例

```java
// 模块化项目中的使用
import com.ghgande.j2mod.modbus.facade.ModbusTCPMaster;
import com.ghgande.j2mod.modbus.procimg.Register;

public class ModbusClient {
    public void readHoldingRegisters() throws Exception {
        ModbusTCPMaster master = new ModbusTCPMaster("192.168.1.100", 502);
        master.connect();
        
        Register[] registers = master.readMultipleRegisters(1, 0, 10);
        // 处理读取的数据
        
        master.disconnect();
    }
}
```

## 向后兼容性

- **Java 8 用户**: 请继续使用 v3.2.1 及更早版本
- **非模块化项目**: v3.2.2+ 通过 `Automatic-Module-Name` 保持完全兼容
- **现有代码**: API 保持不变，无需修改现有代码

## 迁移指南

### 从 v3.2.1 升级到 v3.2.2+

1. **Java 版本**: 确保使用 Java 9 或更高版本
2. **模块化项目**: 在 `module-info.java` 中添加 `requires com.ghgande.j2mod;`
3. **非模块化项目**: 无需任何更改，继续使用 classpath

### 构建配置

如果使用 Maven 且启用了模块化：

```xml
<properties>
    <maven.compiler.source>9</maven.compiler.source>
    <maven.compiler.target>9</maven.compiler.target>
    <!-- 或使用 release 属性 -->
    <maven.compiler.release>9</maven.compiler.release>
</properties>
```

# 公告

## v3.2.2+ 主要变更

- ✨ **新特性**: 完整的 Java 模块系统支持
- 🔧 **构建**: 升级到 Java 9+，更新 Maven 插件版本
- 📦 **封装**: 更强的包封装，只导出公共 API
- 🔄 **兼容**: 保持向后兼容，支持非模块化项目
