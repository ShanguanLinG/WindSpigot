package org.bukkit.craftbukkit.util;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.bukkit.craftbukkit.Main;

import com.mojang.util.QueueLogAppender;

import jline.console.ConsoleReader;

public class TerminalConsoleWriterThread implements Runnable {
	private static final Charset CONSOLE_CHARSET = Charset.forName(System.getProperty("terminal.encoding",
			System.getProperty("os.name", "").startsWith("Windows") ? "GBK" : StandardCharsets.UTF_8.name()));
	final private ConsoleReader reader;
	final private OutputStream output;

	public TerminalConsoleWriterThread(OutputStream output, ConsoleReader reader) {
		this.output = output;
		this.reader = reader;
	}

	@Override
	public void run() {
		String message;

		// Using name from log4j config in vanilla jar
		while (true) {
			message = QueueLogAppender.getNextLogEvent("TerminalConsole");
			if (message == null) {
				continue;
			}

			try {
				if (Main.useJline) {
					reader.print(ConsoleReader.RESET_LINE + "");
					reader.flush();
					output.write(message.getBytes(CONSOLE_CHARSET));
					output.flush();

					try {
						reader.drawLine();
					} catch (Throwable ex) {
						reader.getCursorBuffer().clear();
					}
					reader.flush();
				} else {
					output.write(message.getBytes(CONSOLE_CHARSET));
					output.flush();
				}
			} catch (IOException ex) {
				Logger.getLogger(TerminalConsoleWriterThread.class.getName()).log(Level.SEVERE, null, ex);
			}
		}
	}
}
