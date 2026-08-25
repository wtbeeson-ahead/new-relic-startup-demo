package com.ahead.newrelictest.complex.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.logging.aspect")
public class LoggingProperties {

	private boolean enabled = true;
	private String level = "DEBUG";
	private boolean logParameters = true;
	private boolean logReturnValue = true;
	private boolean logExecutionTime = true;
	private int maxStringLength = 500;
	private LayerConfig layers = new LayerConfig();

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getLevel() {
		return level;
	}

	public void setLevel(String level) {
		this.level = level;
	}

	public boolean isLogParameters() {
		return logParameters;
	}

	public void setLogParameters(boolean logParameters) {
		this.logParameters = logParameters;
	}

	public boolean isLogReturnValue() {
		return logReturnValue;
	}

	public void setLogReturnValue(boolean logReturnValue) {
		this.logReturnValue = logReturnValue;
	}

	public boolean isLogExecutionTime() {
		return logExecutionTime;
	}

	public void setLogExecutionTime(boolean logExecutionTime) {
		this.logExecutionTime = logExecutionTime;
	}

	public int getMaxStringLength() {
		return maxStringLength;
	}

	public void setMaxStringLength(int maxStringLength) {
		this.maxStringLength = maxStringLength;
	}

	public LayerConfig getLayers() {
		return layers;
	}

	public void setLayers(LayerConfig layers) {
		this.layers = layers;
	}

	public static class LayerConfig {
		private boolean controller = true;
		private boolean service = true;
		private boolean repository = true;
		private boolean config = false;

		public boolean isController() {
			return controller;
		}

		public void setController(boolean controller) {
			this.controller = controller;
		}

		public boolean isService() {
			return service;
		}

		public void setService(boolean service) {
			this.service = service;
		}

		public boolean isRepository() {
			return repository;
		}

		public void setRepository(boolean repository) {
			this.repository = repository;
		}

		public boolean isConfig() {
			return config;
		}

		public void setConfig(boolean config) {
			this.config = config;
		}
	}
}
