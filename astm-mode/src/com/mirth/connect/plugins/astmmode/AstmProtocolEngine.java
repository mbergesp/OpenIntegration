package com.mirth.connect.plugins.astmmode;

import com.mirth.connect.plugins.astmmode.AstmLowLevelProtocolMode;
import com.mirth.connect.plugins.astmmode.AstmProtocolException;
import com.mirth.connect.plugins.astmmode.AstmProtocolListener;
import com.mirth.connect.plugins.astmmode.AstmProtocolProperties;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class AstmProtocolEngine {
    private static final int CR = 13;
    private static final int LF = 10;
    private static final long TERMINATOR_GRACE_MS = 200L;
    private final AstmProtocolProperties props;
    private final AstmProtocolListener listener;
    private final Charset charset;
    private static final String[] CONTROL_ABBREVIATIONS = new String[]{"NUL", "SOH", "STX", "ETX", "EOT", "ENQ", "ACK", "BEL", "BS", "TAB", "LF", "VT", "FF", "CR", "SO", "SI", "DLE", "DC1", "DC2", "DC3", "DC4", "NAK", "SYN", "ETB", "CAN", "EM", "SUB", "ESC", "FS", "GS", "RS", "US", "Space"};

    public AstmProtocolEngine(AstmProtocolProperties astmProtocolProperties, Charset charset, AstmProtocolListener astmProtocolListener) {
        this.props = astmProtocolProperties;
        this.charset = charset;
        this.listener = astmProtocolListener;
    }

    private void log(String string) {
        if (this.listener != null) {
            this.listener.onProtocolEvent(string);
        }
    }

    private static String formatByte(int n) {
        int n2 = n & 0xFF;
        if (n2 < CONTROL_ABBREVIATIONS.length) {
            return "<" + CONTROL_ABBREVIATIONS[n2] + ">";
        }
        if (n2 >= 33 && n2 <= 126) {
            return String.valueOf((char)n2);
        }
        return String.format("<0x%02X>", n2);
    }

    private static String formatBytes(byte[] byArray) {
        StringBuilder stringBuilder = new StringBuilder();
        for (byte by : byArray) {
            stringBuilder.append(AstmProtocolEngine.formatByte(by));
        }
        return stringBuilder.toString();
    }

    private void logByte(String string, int n) {
        this.log(string + ": " + AstmProtocolEngine.formatByte(n));
    }

    private void logFrame(String string, byte[] byArray) {
        this.log(string + ": " + AstmProtocolEngine.formatBytes(byArray));
    }

    public String receiveMessage(InputStream inputStream, OutputStream outputStream) throws IOException, AstmProtocolException {
        int n;
        int n2 = this.readByte(inputStream, "ENQ");
        this.logByte("R", n2);
        while (n2 != this.props.getEnquiryChar()) {
            this.log("Ignoring unexpected byte while idle waiting for ENQ: " + AstmProtocolEngine.formatByte(n2));
            n2 = this.readByte(inputStream, "ENQ");
            this.logByte("R", n2);
        }
        this.writeByte(outputStream, this.props.getPositiveAcknowledgementChar());
        this.logByte("S", this.props.getPositiveAcknowledgementChar());
        StringBuilder stringBuilder = new StringBuilder();
        int n3 = 1;
        int n4 = 0;
        while (true) {
            boolean bl;
            if ((n = this.readByte(inputStream, "frame or EOT")) == this.props.getEndOfTransmissionChar()) break;
            if (n == this.props.getEnquiryChar()) {
                this.logByte("R", n);
                if (this.props.isIgnoreServerSideCancel()) {
                    this.log("Received ENQ mid-transmission (restart), acknowledging and resetting buffer");
                    this.writeByte(outputStream, this.props.getPositiveAcknowledgementChar());
                    this.logByte("S", this.props.getPositiveAcknowledgementChar());
                    stringBuilder.setLength(0);
                    n3 = 1;
                    n4 = 0;
                    continue;
                }
                throw new AstmProtocolException("Unexpected ENQ received mid-transmission");
            }
            if (n != this.props.getStartOfFrameChar()) {
                if (n == CR || n == LF) {
                    this.log("Ignoring stray " + AstmProtocolEngine.formatByte(n) + " between frames");
                    continue;
                }
                if (!this.props.isUseStrictValidation()) continue;
                throw new AstmProtocolException("Expected STX but received 0x" + Integer.toHexString(n));
            }
            AstmFrame astmFrame = this.readFrame(inputStream, n);
            boolean bl2 = bl = astmFrame.checksumValid && (!this.props.isValidateFrameNumber() || astmFrame.frameNumber == n3);
            if (bl) {
                stringBuilder.append(astmFrame.text);
                this.writeByte(outputStream, this.props.getPositiveAcknowledgementChar());
                this.logByte("S", this.props.getPositiveAcknowledgementChar());
                n3 = (n3 + 1) % 8;
                n4 = 0;
                if (!astmFrame.last) continue;
                this.log("Received final frame of message");
                continue;
            }
            this.log("Frame validation failed (checksum=" + astmFrame.checksumValid + ", frameNumber=" + astmFrame.frameNumber + ", expected=" + n3 + "), attempt " + ++n4);
            if (n4 >= this.props.getMaxTransferAttempts()) {
                throw new AstmProtocolException("Exceeded maximum transfer attempts (" + this.props.getMaxTransferAttempts() + ") while receiving frame");
            }
            this.writeByte(outputStream, this.props.getNegativeAcknowledgementChar());
            this.logByte("S", this.props.getNegativeAcknowledgementChar());
        }
        this.logByte("R", n);
        this.log("Received EOT, transmission complete");
        return stringBuilder.toString();
    }

    public void sendMessage(InputStream inputStream, OutputStream outputStream, String string) throws IOException, AstmProtocolException {
        this.establish(inputStream, outputStream);
        try {
            if (this.props.getLowLevelProtocolMode() == AstmLowLevelProtocolMode.SINGLE_RECORD) {
                int n = 1;
                boolean bl = false;
                for (String string2 : string.split("\r", -1)) {
                    if (string2.isEmpty()) continue;
                    n = this.sendChunked(inputStream, outputStream, n, (string2 + "\r").getBytes(this.charset));
                    bl = true;
                }
                if (!bl) {
                    this.sendChunked(inputStream, outputStream, n, new byte[0]);
                }
            } else {
                this.sendChunked(inputStream, outputStream, 1, string.getBytes(this.charset));
            }
        }
        finally {
            try {
                this.writeByte(outputStream, this.props.getEndOfTransmissionChar());
                this.logByte("S", this.props.getEndOfTransmissionChar());
            }
            catch (IOException iOException) {
                this.log("Failed to send EOT: " + iOException.getMessage());
            }
        }
    }

    private int sendChunked(InputStream inputStream, OutputStream outputStream, int n, byte[] byArray) throws IOException, AstmProtocolException {
        int n2 = 0;
        boolean bl = false;
        while (n2 < byArray.length || !bl) {
            int n3 = Math.min(this.props.getMaxFrameContentLength(), byArray.length - n2);
            byte[] byArray2 = new byte[n3];
            System.arraycopy(byArray, n2, byArray2, 0, n3);
            boolean bl2 = (n2 += n3) >= byArray.length;
            this.sendFrame(inputStream, outputStream, n, byArray2, bl2);
            bl = true;
            n = (n + 1) % 8;
        }
        return n;
    }

    private void establish(InputStream inputStream, OutputStream outputStream) throws IOException, AstmProtocolException {
        int n = 0;
        while (true) {
            int n2;
            ++n;
            this.writeByte(outputStream, this.props.getEnquiryChar());
            this.logByte("S", this.props.getEnquiryChar());
            try {
                n2 = inputStream.read();
                this.logByte("R", n2);
            }
            catch (SocketTimeoutException socketTimeoutException) {
                n2 = -2;
            }
            if (n2 == this.props.getPositiveAcknowledgementChar()) {
                this.log("Connection established");
                return;
            }
            if (n >= this.props.getMaxTransferAttempts()) {
                throw new AstmProtocolException("Exceeded maximum transfer attempts (" + this.props.getMaxTransferAttempts() + ") establishing connection");
            }
            this.log("ENQ not acknowledged (response=" + n2 + "), retrying after contention timeout");
            try {
                Thread.sleep(Math.min(AstmProtocolEngine.clampSleep(this.props.getContentionTimeoutMs()), 2000L));
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new AstmProtocolException("Interrupted while waiting to retry connection establishment");
            }
        }
    }

    private static long clampSleep(long l) {
        return l <= 0L ? 0L : l;
    }

    private int readByte(InputStream inputStream, String string) throws IOException, AstmProtocolException {
        int n;
        try {
            n = inputStream.read();
        }
        catch (SocketTimeoutException socketTimeoutException) {
            throw new AstmProtocolException("Timed out waiting for " + string);
        }
        if (n < 0) {
            throw new AstmProtocolException("Connection closed while waiting for " + string);
        }
        return n;
    }

    private void writeByte(OutputStream outputStream, int n) throws IOException {
        outputStream.write(n);
        outputStream.flush();
    }

    private void sendFrame(InputStream inputStream, OutputStream outputStream, int n, byte[] byArray, boolean bl) throws IOException, AstmProtocolException {
        int n2 = 0;
        while (true) {
            int n3;
            ++n2;
            byte[] byArray2 = this.buildFrame(n, byArray, bl);
            outputStream.write(byArray2);
            outputStream.flush();
            this.logFrame("S", byArray2);
            try {
                n3 = inputStream.read();
                this.logByte("R", n3);
            }
            catch (SocketTimeoutException socketTimeoutException) {
                n3 = -2;
            }
            if (n3 == this.props.getPositiveAcknowledgementChar()) {
                return;
            }
            if (n2 >= this.props.getMaxTransferAttempts()) {
                throw new AstmProtocolException("Exceeded maximum transfer attempts (" + this.props.getMaxTransferAttempts() + ") sending frame #" + n);
            }
            this.log("Frame #" + n + " not acknowledged (response=" + n3 + "), retrying");
        }
    }

    private byte[] buildFrame(int n, byte[] byArray, boolean bl) {
        int n2 = bl ? this.props.getEndOfFrameChar() : this.props.getIntermediateFrameChar();
        byte[] byArray2 = this.props.getFrameTerminator().getBytes(this.charset);
        byte[] byArray3 = new byte[1 + byArray.length + 1];
        byArray3[0] = (byte)(48 + n);
        System.arraycopy(byArray, 0, byArray3, 1, byArray.length);
        byArray3[byArray3.length - 1] = (byte)n2;
        String string = this.props.isUseChecksum() ? this.props.getChecksumAlgorithm().compute(byArray3, 0, byArray3.length) : "";
        byte[] byArray4 = string.getBytes(this.charset);
        byte[] byArray5 = new byte[1 + byArray3.length + byArray4.length + byArray2.length];
        int n3 = 0;
        byArray5[n3++] = (byte)this.props.getStartOfFrameChar();
        System.arraycopy(byArray3, 0, byArray5, n3, byArray3.length);
        System.arraycopy(byArray4, 0, byArray5, n3 += byArray3.length, byArray4.length);
        System.arraycopy(byArray2, 0, byArray5, n3 += byArray4.length, byArray2.length);
        return byArray5;
    }

    private AstmFrame readFrame(InputStream inputStream, int n) throws IOException, AstmProtocolException {
        int n2;
        int n3;
        int n4;
        ByteArrayOutputStream byteArrayOutputStream;
        int n5;
        int n6;
        ByteArrayOutputStream byteArrayOutputStream2;
        block4: {
            byteArrayOutputStream2 = new ByteArrayOutputStream();
            byteArrayOutputStream2.write(n);
            n6 = this.readByte(inputStream, "frame number");
            byteArrayOutputStream2.write(n6);
            n5 = n6 - 48;
            byteArrayOutputStream = new ByteArrayOutputStream();
            n4 = -1;
            do {
                n3 = this.readByte(inputStream, "frame content");
                byteArrayOutputStream2.write(n3);
                if (n3 == this.props.getIntermediateFrameChar() || n3 == this.props.getEndOfFrameChar()) break block4;
                byteArrayOutputStream.write(n3);
            } while (!this.props.isUseStrictValidation() || byteArrayOutputStream.size() <= this.props.getMaxFrameContentLength());
            throw new AstmProtocolException("Frame content exceeded configured max length of " + this.props.getMaxFrameContentLength());
        }
        n4 = n3;
        byte[] byArray = new byte[1 + byteArrayOutputStream.size() + 1];
        byArray[0] = (byte)n6;
        System.arraycopy(byteArrayOutputStream.toByteArray(), 0, byArray, 1, byteArrayOutputStream.size());
        byArray[byArray.length - 1] = (byte)n4;
        boolean bl = true;
        if (this.props.isUseChecksum()) {
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < this.props.getChecksumByteLength(); ++i) {
                n2 = this.readByte(inputStream, "checksum");
                byteArrayOutputStream2.write(n2);
                stringBuilder.append((char)n2);
            }
            if (stringBuilder.indexOf("\r") >= 0 || stringBuilder.indexOf("\n") >= 0) {
                String msg = "Received " + AstmProtocolEngine.formatBytes(stringBuilder.toString().getBytes(StandardCharsets.ISO_8859_1)) + " where the checksum was expected: the instrument does not seem to send a checksum, disable Use Checksum. Frame received: " + AstmProtocolEngine.formatBytes(byteArrayOutputStream2.toByteArray());
                this.log(msg);
                throw new AstmProtocolException(msg);
            }
            String string = this.props.getChecksumAlgorithm().compute(byArray, 0, byArray.length);
            bl = string.equalsIgnoreCase(stringBuilder.toString());
        }
        this.readFrameTerminator(inputStream, byteArrayOutputStream2);
        this.logFrame("R", byteArrayOutputStream2.toByteArray());
        AstmFrame astmFrame = new AstmFrame();
        astmFrame.frameNumber = n5;
        astmFrame.text = byteArrayOutputStream.toString(this.charset.name());
        astmFrame.checksumValid = bl;
        astmFrame.last = n4 == this.props.getEndOfFrameChar();
        return astmFrame;
    }

    /**
     * Reads the bytes after the checksum. When the configured terminator is made only of CR/LF
     * (the usual case, default CR LF) any CR/LF combination sent by the instrument is accepted:
     * CR LF, CR alone, LF alone or LF CR. The instrument waits for our ACK after the terminator,
     * so after the first byte we only take the bytes that are already on the wire (short grace
     * period) instead of blocking until the frame timeout. Any other byte is reported with the
     * expected and received bytes so the mismatch can be diagnosed from the error alone.
     */
    private void readFrameTerminator(InputStream inputStream, ByteArrayOutputStream frameBytes) throws IOException, AstmProtocolException {
        String expected = this.props.getFrameTerminator() == null ? "" : this.props.getFrameTerminator();
        if (expected.isEmpty()) {
            return;
        }
        boolean lineBreakTerminator = true;
        for (int i = 0; i < expected.length(); ++i) {
            char c = expected.charAt(i);
            if (c == CR || c == LF) continue;
            lineBreakTerminator = false;
        }
        StringBuilder received = new StringBuilder();
        if (!lineBreakTerminator) {
            boolean ok = true;
            for (int i = 0; i < expected.length(); ++i) {
                int b = this.readByte(inputStream, "frame terminator");
                frameBytes.write(b);
                received.append((char)b);
                if (b != expected.charAt(i)) ok = false;
            }
            if (!ok && this.props.isUseStrictValidation()) {
                throw this.malformedTerminator(expected, received.toString(), frameBytes);
            }
            return;
        }
        int first = this.readByte(inputStream, "frame terminator");
        frameBytes.write(first);
        received.append((char)first);
        if (first != CR && first != LF) {
            if (this.props.isUseStrictValidation()) {
                throw this.malformedTerminator(expected, received.toString(), frameBytes);
            }
            for (int i = 1; i < expected.length(); ++i) {
                frameBytes.write(this.readByte(inputStream, "frame terminator"));
            }
            return;
        }
        // Take a second CR/LF only if it is already arriving (CR LF / LF CR); never wait for it.
        if (this.waitForAvailable(inputStream, TERMINATOR_GRACE_MS)) {
            int second = this.readByte(inputStream, "frame terminator");
            frameBytes.write(second);
            received.append((char)second);
            if (second != CR && second != LF && this.props.isUseStrictValidation()) {
                throw this.malformedTerminator(expected, received.toString(), frameBytes);
            }
        }
        if (!received.toString().equals(expected)) {
            this.log("Accepted frame terminator " + AstmProtocolEngine.formatBytes(received.toString().getBytes(StandardCharsets.ISO_8859_1)) + " (configured " + AstmProtocolEngine.formatBytes(expected.getBytes(StandardCharsets.ISO_8859_1)) + ")");
        }
    }

    private boolean waitForAvailable(InputStream inputStream, long timeoutMs) throws IOException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (true) {
            if (inputStream.available() > 0) {
                return true;
            }
            if (System.currentTimeMillis() >= deadline) {
                return false;
            }
            try {
                Thread.sleep(5L);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }

    private AstmProtocolException malformedTerminator(String expected, String received, ByteArrayOutputStream frameBytes) {
        String msg = "Malformed frame terminator: expected " + AstmProtocolEngine.formatBytes(expected.getBytes(StandardCharsets.ISO_8859_1)) + " at the end of the frame but received " + AstmProtocolEngine.formatBytes(received.getBytes(StandardCharsets.ISO_8859_1));
        char c = received.isEmpty() ? 0 : received.charAt(0);
        if (Character.digit(c, 16) >= 0) {
            msg = msg + (this.props.isUseChecksum() ? " (looks like extra checksum characters: check Checksum Byte Length)" : " (looks like a checksum: the instrument sends one, enable Use Checksum)");
        }
        msg = msg + ". Frame received: " + AstmProtocolEngine.formatBytes(frameBytes.toByteArray());
        this.log(msg);
        return new AstmProtocolException(msg);
    }

    private static class AstmFrame {
        int frameNumber;
        String text;
        boolean checksumValid;
        boolean last;

        private AstmFrame() {
        }
    }
}

