package com.ahead.newrelictest.complex.aspect;

import com.ahead.newrelictest.complex.config.LoggingProperties;
import jakarta.annotation.PostConstruct;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Set;
import java.util.regex.Pattern;

@Aspect
@Component
public class LoggingAspect {

	private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
	
	private static final ThreadLocal<Deque<CallContext>> callStack = ThreadLocal.withInitial(ArrayDeque::new);
	
	private static final Set<String> SENSITIVE_FIELDS = Set.of(
			"password", "passwd", "pwd", "secret", "token", "apikey", "api_key",
			"authorization", "auth", "credential", "credentials"
	);
	
	private static final Pattern SENSITIVE_PATTERN = Pattern.compile(
			"(password|passwd|pwd|secret|token|apikey|api_key|authorization|auth|credential)\\s*[:=]\\s*[^,\\s}]+",
			Pattern.CASE_INSENSITIVE
	);

	private final LoggingProperties properties;

	public LoggingAspect(LoggingProperties properties) {
		this.properties = properties;
	}

	@PostConstruct
	public void init() {
		log.info("LoggingAspect initialized - enabled: {}, level: {}", 
				properties.isEnabled(), properties.getLevel());
	}

	@Pointcut("execution(* com.ahead.newrelictest.complex.controller..*(..))")
	public void controllerMethods() {}

	@Pointcut("execution(* com.ahead.newrelictest.complex.service..*(..))")
	public void serviceMethods() {}

	@Pointcut("execution(* com.ahead.newrelictest.complex.repository..*(..))")
	public void repositoryMethods() {}

	@Pointcut("execution(* com.ahead.newrelictest.complex.config..*(..)) && !execution(* com.ahead.newrelictest.complex.config.LoggingProperties.*(..))")
	public void configMethods() {}

	@Around("controllerMethods()")
	public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
		if (!properties.isEnabled() || !properties.getLayers().isController()) {
			return joinPoint.proceed();
		}
		return logMethodExecution(joinPoint, "CONTROLLER");
	}

	@Around("serviceMethods()")
	public Object aroundService(ProceedingJoinPoint joinPoint) throws Throwable {
		if (!properties.isEnabled() || !properties.getLayers().isService()) {
			return joinPoint.proceed();
		}
		return logMethodExecution(joinPoint, "SERVICE");
	}

	@Around("repositoryMethods()")
	public Object aroundRepository(ProceedingJoinPoint joinPoint) throws Throwable {
		if (!properties.isEnabled() || !properties.getLayers().isRepository()) {
			return joinPoint.proceed();
		}
		return logMethodExecution(joinPoint, "REPOSITORY");
	}

	@Around("configMethods()")
	public Object aroundConfig(ProceedingJoinPoint joinPoint) throws Throwable {
		if (!properties.isEnabled() || !properties.getLayers().isConfig()) {
			return joinPoint.proceed();
		}
		return logMethodExecution(joinPoint, "CONFIG");
	}

	private Object logMethodExecution(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
		Deque<CallContext> stack = callStack.get();
		int depth = stack.size();
		String indent = getIndent(depth);
		
		MethodSignature signature = (MethodSignature) joinPoint.getSignature();
		Method method = signature.getMethod();
		String className = joinPoint.getTarget().getClass().getSimpleName();
		String methodName = method.getName();
		Object[] args = joinPoint.getArgs();
		
		CallContext context = new CallContext(className, methodName, layer);
		stack.push(context);
		
		try {
			logEntry(indent, depth, className, methodName, args, layer);
			
			long startTime = System.currentTimeMillis();
			Object result = joinPoint.proceed();
			long executionTime = System.currentTimeMillis() - startTime;
			
			logExit(indent, depth, className, methodName, result, executionTime, layer);
			
			return result;
		} catch (Throwable throwable) {
			logException(indent, depth, className, methodName, throwable, layer);
			throw throwable;
		} finally {
			stack.pop();
			if (stack.isEmpty()) {
				callStack.remove();
			}
		}
	}

	private void logEntry(String indent, int depth, String className, String methodName, 
			Object[] args, String layer) {
		if (!shouldLog()) {
			return;
		}
		
		StringBuilder message = new StringBuilder();
		message.append(indent).append("[").append(depth).append("] --> ")
				.append(layer).append(" | ")
				.append(className).append(".").append(methodName).append("(");
		
		if (properties.isLogParameters() && args != null && args.length > 0) {
			message.append(formatArguments(args));
		}
		
		message.append(")");
		
		logMessage(message.toString());
	}

	private void logExit(String indent, int depth, String className, String methodName, 
			Object result, long executionTime, String layer) {
		if (!shouldLog()) {
			return;
		}
		
		StringBuilder message = new StringBuilder();
		message.append(indent).append("[").append(depth).append("] <-- ")
				.append(layer).append(" | ")
				.append(className).append(".").append(methodName);
		
		if (properties.isLogReturnValue()) {
			message.append(" returned: ").append(formatValue(result));
		}
		
		if (properties.isLogExecutionTime()) {
			message.append(" [time: ").append(executionTime).append("ms]");
		}
		
		logMessage(message.toString());
	}

	private void logException(String indent, int depth, String className, String methodName, 
			Throwable throwable, String layer) {
		if (!shouldLog()) {
			return;
		}
		
		StringBuilder message = new StringBuilder();
		message.append(indent).append("[").append(depth).append("] <X> ")
				.append(layer).append(" | ")
				.append(className).append(".").append(methodName)
				.append(" threw: ").append(throwable.getClass().getSimpleName())
				.append(": ").append(throwable.getMessage());
		
		logMessage(message.toString());
	}

	private String formatArguments(Object[] args) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < args.length; i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(formatValue(args[i]));
		}
		return sb.toString();
	}

	private String formatValue(Object value) {
		if (value == null) {
			return "null";
		}
		
		String stringValue;
		if (value.getClass().isArray()) {
			if (value instanceof Object[]) {
				stringValue = Arrays.toString((Object[]) value);
			} else if (value instanceof int[]) {
				stringValue = Arrays.toString((int[]) value);
			} else if (value instanceof long[]) {
				stringValue = Arrays.toString((long[]) value);
			} else if (value instanceof double[]) {
				stringValue = Arrays.toString((double[]) value);
			} else if (value instanceof boolean[]) {
				stringValue = Arrays.toString((boolean[]) value);
			} else if (value instanceof byte[]) {
				stringValue = Arrays.toString((byte[]) value);
			} else if (value instanceof char[]) {
				stringValue = Arrays.toString((char[]) value);
			} else if (value instanceof float[]) {
				stringValue = Arrays.toString((float[]) value);
			} else if (value instanceof short[]) {
				stringValue = Arrays.toString((short[]) value);
			} else {
				stringValue = value.toString();
			}
		} else {
			stringValue = value.toString();
		}
		
		stringValue = maskSensitiveData(stringValue);
		
		if (stringValue.length() > properties.getMaxStringLength()) {
			stringValue = stringValue.substring(0, properties.getMaxStringLength()) + "... (truncated)";
		}
		
		return stringValue;
	}

	private String maskSensitiveData(String value) {
		return SENSITIVE_PATTERN.matcher(value).replaceAll("$1=***MASKED***");
	}

	private String getIndent(int depth) {
		return "  ".repeat(depth);
	}

	private boolean shouldLog() {
		String level = properties.getLevel().toUpperCase();
		return switch (level) {
			case "TRACE" -> log.isTraceEnabled();
			case "DEBUG" -> log.isDebugEnabled();
			case "INFO" -> log.isInfoEnabled();
			case "WARN" -> log.isWarnEnabled();
			case "ERROR" -> log.isErrorEnabled();
			default -> log.isDebugEnabled();
		};
	}

	private void logMessage(String message) {
		String level = properties.getLevel().toUpperCase();
		switch (level) {
			case "TRACE" -> log.trace(message);
			case "DEBUG" -> log.debug(message);
			case "INFO" -> log.info(message);
			case "WARN" -> log.warn(message);
			case "ERROR" -> log.error(message);
			default -> log.debug(message);
		}
	}

	private static class CallContext {
		private final String className;
		private final String methodName;
		private final String layer;

		public CallContext(String className, String methodName, String layer) {
			this.className = className;
			this.methodName = methodName;
			this.layer = layer;
		}
	}
}
