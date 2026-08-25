# Aspect-Based Logging for boot-complex

## Overview

The `boot-complex` project now includes comprehensive AOP-based logging that traces the full call path through the application. This feature provides detailed insights into method execution, parameters, return values, and execution times across all application layers.

## Features

✅ **Full Call Path Tracing** - Visualize the complete execution flow from controller to repository  
✅ **Configurable Severity** - Standard SLF4J levels (TRACE, DEBUG, INFO, WARN, ERROR)  
✅ **File Output** - Separate log files with rolling appenders (daily + size-based rotation)  
✅ **Layer-Specific Control** - Enable/disable logging per layer (controller, service, repository, config)  
✅ **Performance Metrics** - Execution time tracking for each method  
✅ **Sensitive Data Masking** - Automatic masking of passwords, tokens, and other sensitive fields  
✅ **Thread-Safe** - Uses ThreadLocal for proper call stack tracking in concurrent requests  

## Example Output

```
2026-08-04 10:25:51.655 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect - [0] --> CONTROLLER | OrderController.create(OrderRequest[customerId=1, items=[...]])
2026-08-04 10:25:51.656 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -   [1] --> SERVICE | OrderService.create(OrderRequest[customerId=1, items=[...]])
2026-08-04 10:25:51.656 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -     [2] --> REPOSITORY | CustomerRepository.findById(1)
2026-08-04 10:25:51.658 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -     [2] <-- REPOSITORY | CustomerRepository.findById returned: Optional[Customer@...] [time: 2ms]
2026-08-04 10:25:51.660 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -     [2] --> SERVICE | ProductService.adjustStock(1, -2)
2026-08-04 10:25:51.660 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -       [3] --> REPOSITORY | ProductRepository.findById(1)
2026-08-04 10:25:51.661 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -       [3] <-- REPOSITORY | ProductRepository.findById returned: Optional[Product@...] [time: 1ms]
2026-08-04 10:25:51.667 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -     [2] <-- SERVICE | ProductService.adjustStock returned: null [time: 7ms]
2026-08-04 10:25:51.674 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect -   [1] <-- SERVICE | OrderService.create returned: Order@... [time: 18ms]
2026-08-04 10:25:51.674 [http-nio-8080-exec-6] DEBUG c.a.n.complex.aspect.LoggingAspect - [0] <-- CONTROLLER | OrderController.create returned: Order@... [time: 18ms]
```

## Configuration

All aspect logging settings are configured in `application.properties`:

### Default Configuration

```properties
# Aspect Logging Configuration
app.logging.aspect.enabled=true
app.logging.aspect.level=DEBUG
app.logging.aspect.log-parameters=true
app.logging.aspect.log-return-value=true
app.logging.aspect.log-execution-time=true
app.logging.aspect.max-string-length=500
app.logging.aspect.layers.controller=true
app.logging.aspect.layers.service=true
app.logging.aspect.layers.repository=true
app.logging.aspect.layers.config=false

# Logging file configuration
logging.file.name=logs/boot-complex-aspect.log
logging.file.path=logs
```

### Configuration Options

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `app.logging.aspect.enabled` | boolean | `true` | Enable/disable aspect logging globally |
| `app.logging.aspect.level` | String | `DEBUG` | Log level (TRACE, DEBUG, INFO, WARN, ERROR) |
| `app.logging.aspect.log-parameters` | boolean | `true` | Log method parameters |
| `app.logging.aspect.log-return-value` | boolean | `true` | Log method return values |
| `app.logging.aspect.log-execution-time` | boolean | `true` | Log method execution time |
| `app.logging.aspect.max-string-length` | int | `500` | Maximum length for logged strings (truncated if longer) |
| `app.logging.aspect.layers.controller` | boolean | `true` | Enable logging for controller layer |
| `app.logging.aspect.layers.service` | boolean | `true` | Enable logging for service layer |
| `app.logging.aspect.layers.repository` | boolean | `true` | Enable logging for repository layer |
| `app.logging.aspect.layers.config` | boolean | `false` | Enable logging for config layer |

## Log Files

The application creates two separate log files:

1. **`logs/boot-complex-aspect.log`** - Contains only aspect trace logs
2. **`logs/boot-complex-app.log`** - Contains general application logs

Both files use rolling appenders:
- **Daily rollover** - New file created each day
- **Size-based rollover** - New file when current file reaches 10MB
- **Retention** - Keeps 30 days of history
- **Total size cap** - Maximum 1GB total size (oldest files deleted when exceeded)

## Usage Examples

### Production Configuration (Minimal Logging)

For production environments, you may want to reduce logging verbosity:

```properties
app.logging.aspect.enabled=true
app.logging.aspect.level=INFO
app.logging.aspect.log-parameters=false
app.logging.aspect.log-return-value=false
app.logging.aspect.log-execution-time=true
app.logging.aspect.layers.controller=true
app.logging.aspect.layers.service=true
app.logging.aspect.layers.repository=false
app.logging.aspect.layers.config=false
```

### Development Configuration (Maximum Detail)

For development and debugging:

```properties
app.logging.aspect.enabled=true
app.logging.aspect.level=TRACE
app.logging.aspect.log-parameters=true
app.logging.aspect.log-return-value=true
app.logging.aspect.log-execution-time=true
app.logging.aspect.layers.controller=true
app.logging.aspect.layers.service=true
app.logging.aspect.layers.repository=true
app.logging.aspect.layers.config=true
```

### Disable Aspect Logging

To completely disable aspect logging:

```properties
app.logging.aspect.enabled=false
```

## Understanding the Log Format

Each log entry follows this pattern:

```
[depth] --> LAYER | ClassName.methodName(parameters)
[depth] <-- LAYER | ClassName.methodName returned: value [time: Xms]
```

- **`[depth]`** - Call stack depth (0 = top level, 1 = nested, etc.)
- **`-->`** - Method entry
- **`<--`** - Method exit
- **`<X>`** - Exception thrown
- **`LAYER`** - Application layer (CONTROLLER, SERVICE, REPOSITORY, CONFIG)
- **Indentation** - Visual representation of call nesting

## Sensitive Data Masking

The aspect automatically masks sensitive data in logs. The following patterns are detected and masked:

- `password`, `passwd`, `pwd`
- `secret`, `token`, `apikey`, `api_key`
- `authorization`, `auth`
- `credential`, `credentials`

Example:
```
Input:  {"username": "admin", "password": "secret123"}
Output: {"username": "admin", "password=***MASKED***"}
```

## Performance Considerations

1. **Overhead** - AOP adds overhead to every method call. In development, this is negligible. In production, consider:
   - Disabling repository layer logging (can be very chatty)
   - Reducing log level to INFO or WARN
   - Disabling parameter/return value logging

2. **Log Volume** - Full tracing generates significant log data. The rolling appenders help manage this, but monitor disk usage in production.

3. **Async Logging** - The logback configuration uses async appenders for better performance.

## Implementation Details

### Files Created

- **`LoggingAspect.java`** - Main aspect implementation with @Around advice
- **`LoggingProperties.java`** - Configuration properties class
- **`logback-spring.xml`** - Logback configuration with rolling file appenders

### Files Modified

- **`pom.xml`** - Added Spring AOP and AspectJ dependencies
- **`BootComplexApplication.java`** - Enabled configuration properties
- **`application.properties`** - Added aspect logging configuration

## Troubleshooting

### Aspect not working

1. Check that `app.logging.aspect.enabled=true`
2. Verify the log level allows DEBUG messages
3. Check startup logs for "LoggingAspect initialized" message

### No logs in file

1. Verify the `logs/` directory was created
2. Check file permissions
3. Verify `logging.file.path` and `logging.file.name` properties

### Too many logs

1. Increase `app.logging.aspect.level` to INFO or WARN
2. Disable repository layer: `app.logging.aspect.layers.repository=false`
3. Disable parameter logging: `app.logging.aspect.log-parameters=false`

### Performance issues

1. Disable aspect logging in production: `app.logging.aspect.enabled=false`
2. Or reduce to minimal configuration (see Production Configuration above)

## Support

For issues or questions about aspect logging, refer to:
- Spring AOP documentation: https://docs.spring.io/spring-framework/reference/core/aop.html
- Logback documentation: https://logback.qos.ch/manual/
