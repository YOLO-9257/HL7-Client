# HL7-Client 配置指南

## 概述

HL7-Client支持通过`application.properties`文件进行详细配置。本文档介绍所有可用的配置选项及其用法。

## 基础配置

### 应用程序配置

```properties
# 应用程序名称
spring.application.name=HL7-Client

# 服务器端口（如果启用Web界面）
server.port=8080

# 日志级别
logging.level.com.hl7.client=DEBUG
logging.level.root=INFO
```

### 数据库配置

```properties
# H2数据库配置（默认）
spring.datasource.url=jdbc:h2:mem:hl7client
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA配置
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
```

## 网络通信配置

### 基础网络配置

```properties
# 连接超时时间（毫秒）
hl7.network.connect-timeout-ms=5000

# 最大重试次数
hl7.network.max-retries=3

# 重试间隔时间（毫秒）
hl7.network.retry-interval-ms=1000

# 读取超时时间（毫秒）
hl7.network.read-timeout-ms=30000

# 写入超时时间（毫秒）
hl7.network.write-timeout-ms=10000
```

### TCP配置

```properties
# 是否启用TCP_NODELAY（禁用Nagle算法）
hl7.network.tcp-no-delay=true

# 是否启用SO_KEEPALIVE（TCP保活）
hl7.network.keep-alive=true

# 接收缓冲区大小（字节）
hl7.network.receive-buffer-size=65536

# 发送缓冲区大小（字节）
hl7.network.send-buffer-size=65536
```

### 连接池配置

```properties
# 连接池大小
hl7.network.connection-pool-size=10

# 心跳间隔时间（毫秒）
hl7.network.heartbeat-interval-ms=30000

# 是否启用心跳检测
hl7.network.heartbeat-enabled=true

# 最大空闲时间（毫秒）
hl7.network.max-idle-time-ms=300000
```

## 消息处理配置

### 队列配置

```properties
# 消息处理间隔（毫秒）
hl7.message.process.interval=5000

# 消息队列最大大小
hl7.message.queue.max.size=1000

# 消息批处理大小
hl7.message.batch.size=50

# 消息缓冲区最大大小（字节）
hl7.message.buffer.max.size=1048576
```

### 超时配置

```properties
# 消息处理超时时间（毫秒）
hl7.message.process.timeout=30000

# 消息缓冲区超时时间（毫秒）
hl7.message.buffer.timeout=60000
```

## 设备配置

### 串口配置

```properties
# 默认波特率
hl7.serial.default.baud-rate=9600

# 默认数据位
hl7.serial.default.data-bits=8

# 默认停止位
hl7.serial.default.stop-bits=1

# 默认校验位（NONE, ODD, EVEN）
hl7.serial.default.parity=NONE
```

### 文件监控配置

```properties
# 文件监控目录
hl7.file.watch.directory=./data/input

# 文件过滤模式（正则表达式）
hl7.file.filter.pattern=.*\\.hl7$

# 是否递归监控子目录
hl7.file.watch.recursive=true
```

## 用户界面配置

### Swing界面配置

```properties
# 全局字体大小
hl7.ui.font.size=16

# 状态刷新间隔（毫秒）
hl7.ui.status.refresh.interval=1000

# 是否启用系统外观
hl7.ui.system.look.and.feel=true
```

### 主题配置

```properties
# 默认主题（LIGHT, DARK, HIGH_CONTRAST）
hl7.ui.theme.default=LIGHT

# 是否允许用户切换主题
hl7.ui.theme.user.changeable=true
```

## 安全配置

### 认证配置

```properties
# 是否启用认证
hl7.security.authentication.enabled=false

# 默认用户名
hl7.security.default.username=admin

# 默认密码
hl7.security.default.password=admin123
```

### SSL/TLS配置

```properties
# 是否启用SSL
hl7.security.ssl.enabled=false

# SSL密钥库路径
hl7.security.ssl.keystore.path=classpath:keystore.p12

# SSL密钥库密码
hl7.security.ssl.keystore.password=changeit

# SSL密钥库类型
hl7.security.ssl.keystore.type=PKCS12
```

## 监控配置

### 性能监控

```properties
# 是否启用性能监控
hl7.monitoring.performance.enabled=true

# 性能数据收集间隔（毫秒）
hl7.monitoring.performance.interval=60000

# 性能数据保留时间（小时）
hl7.monitoring.performance.retention.hours=24
```

### 健康检查

```properties
# 是否启用健康检查
hl7.monitoring.health.enabled=true

# 健康检查间隔（毫秒）
hl7.monitoring.health.interval=30000
```

## 日志配置

### 日志级别

```properties
# 根日志级别
logging.level.root=INFO

# HL7-Client日志级别
logging.level.com.hl7.client=DEBUG

# 网络通信日志级别
logging.level.com.hl7.client.infrastructure.adapter.network=DEBUG

# 消息处理日志级别
logging.level.com.hl7.client.application=INFO
```

### 日志输出

```properties
# 日志文件路径
logging.file.name=logs/hl7-client.log

# 日志文件最大大小
logging.file.max-size=10MB

# 日志文件最大历史数量
logging.file.max-history=30

# 控制台日志格式
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# 文件日志格式
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

## 开发配置

### 调试配置

```properties
# 是否启用调试模式
hl7.debug.enabled=false

# 是否保存原始消息
hl7.debug.save.raw.messages=true

# 调试数据保存路径
hl7.debug.data.path=./debug
```

### 测试配置

```properties
# 是否启用测试模式
hl7.test.mode.enabled=false

# 测试数据文件路径
hl7.test.data.path=./test-data

# 是否使用模拟设备
hl7.test.use.mock.devices=false
```

## 配置验证

系统启动时会自动验证配置的有效性：

- 数值范围检查
- 文件路径存在性检查
- 网络端口可用性检查
- 必需配置项检查

如果发现配置错误，系统会在启动时输出详细的错误信息并拒绝启动。

## 配置热更新

部分配置支持运行时热更新，无需重启应用程序：

- 日志级别
- 监控间隔
- 队列大小限制
- 超时时间

热更新可以通过管理界面或JMX接口进行。

## 最佳实践

1. **生产环境配置**：
   - 关闭调试模式
   - 设置合适的日志级别
   - 启用性能监控
   - 配置SSL加密

2. **开发环境配置**：
   - 启用调试模式
   - 设置详细日志级别
   - 使用内存数据库
   - 启用测试模式

3. **性能优化配置**：
   - 调整缓冲区大小
   - 优化批处理大小
   - 设置合适的超时时间
   - 启用连接池

4. **安全配置**：
   - 修改默认密码
   - 启用SSL/TLS
   - 限制网络访问
   - 定期更新证书
