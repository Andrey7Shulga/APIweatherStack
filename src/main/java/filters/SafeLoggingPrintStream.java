package filters;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public final class SafeLoggingPrintStream {

    private static final Pattern SECRET_PARAMETER = Pattern.compile(
            "(?i)([?&])(access_key|api_key|token|authorization)=([^&\\s]+)"
    );

    private static final PrintStream INSTANCE = new PrintStream(
            new RedactingOutputStream(System.out),
            true,
            StandardCharsets.UTF_8
    );

    private SafeLoggingPrintStream() {
    }

    public static PrintStream getInstance() {
        return INSTANCE;
    }

    private static class RedactingOutputStream extends OutputStream {

        private final PrintStream original;
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        private RedactingOutputStream(PrintStream original) {
            this.original = original;
        }

        @Override
        public synchronized void write(int value) {
            if (value == '\n') {
                flushLine();
                original.println();
            } else {
                buffer.write(value);
            }
        }

        @Override
        public synchronized void write(byte[] data, int offset, int length) {
            for (int i = offset; i < offset + length; i++) {
                write(data[i] & 0xff);
            }
        }

        @Override
        public synchronized void flush() {
            // Do not expose incomplete lines.
            original.flush();
        }

        @Override
        public synchronized void close() {
            if (buffer.size() > 0) {
                flushLine();
            }
            original.flush();
        }

        private void flushLine() {
            String line = buffer.toString(StandardCharsets.UTF_8);

            String safeLine = SECRET_PARAMETER.matcher(line)
                    .replaceAll("$1$2=***");

            original.print(safeLine);
            buffer.reset();
        }
    }
}
