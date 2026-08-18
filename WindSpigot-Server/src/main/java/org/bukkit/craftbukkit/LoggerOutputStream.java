package org.bukkit.craftbukkit;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;

public class LoggerOutputStream extends ByteArrayOutputStream {
	private final String separator = System.getProperty("line.separator");
	private final Logger logger;
	private final Level level;

	public LoggerOutputStream(Logger logger, Level level) {
		super();
		this.logger = logger;
		this.level = level;
	}

	@Override
	public void flush() throws IOException {
		synchronized (this) {
			super.flush();
			String record = new String(this.buf, 0, this.count, StandardCharsets.UTF_8);
			super.reset();

			if ((record.length() > 0) && (!record.equals(separator))) {
				logger.log(level, record);
			}
		}
	}
}
