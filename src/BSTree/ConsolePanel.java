package BSTree;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.DocumentFilter;

/**
 * Embedded interactive console panel inside the Swing application window.
 *
 * <p>Provides a fixed read-only menu header and an interactive text area wired
 * to standard input and output streams:
 * <ul>
 *   <li>Program output written to {@link #getOut()} is appended to the text area
 *       and locked against user edits.</li>
 *   <li>User input typed after the locked output region is submitted on Enter
 *       and exposed through {@link #getIn()}.</li>
 * </ul>
 */
public class ConsolePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String CHARSET = "UTF-8";

    private final JTextArea menuArea = new JTextArea();
    private final JTextArea outputArea = new JTextArea();
    private final QueueInputStream in = new QueueInputStream();
    private final PrintStream out;

    private int inputStart = 0;
    private boolean programmatic = false;

    /**
     * Constructs the console panel, configures the menu and output areas,
     * attaches input protection and key bindings, and initializes the output stream.
     */
    public ConsolePanel() {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Configure read-only fixed menu area at the top.
        menuArea.setEditable(false);
        menuArea.setFocusable(false);
        menuArea.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        menuArea.setBackground(new Color(238, 244, 255));
        menuArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(menuArea, BorderLayout.NORTH);

        // Configure interactive output and input text area.
        outputArea.setEditable(true);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        outputArea.setBackground(new Color(250, 250, 250));
        ((DefaultCaret) outputArea.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Lock all text written before inputStart so only user input can be modified.
        ((AbstractDocument) outputArea.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String s, AttributeSet a)
                    throws BadLocationException {
                if (programmatic || offset >= inputStart) {
                    super.insertString(fb, offset, s, a);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String s, AttributeSet a)
                    throws BadLocationException {
                if (programmatic || offset >= inputStart) {
                    super.replace(fb, offset, length, s, a);
                }
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length)
                    throws BadLocationException {
                if (programmatic || offset >= inputStart) {
                    super.remove(fb, offset, length);
                }
            }
        });

        // Submit the current input line when Enter is pressed.
        outputArea.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "submit");
        outputArea.getActionMap().put("submit", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                String text = outputArea.getText().substring(inputStart);
                appendNow("\n");
                in.feed(text + "\n");
            }
        });

        // Move caret to the end on mouse release to keep typing at the active input position.
        outputArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
            }
        });

        try {
            out = new PrintStream(new AreaOutputStream(), true, CHARSET);
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /**
     * Returns the {@link PrintStream} bound to this panel's output area, suitable
     * for use with {@link System#setOut(PrintStream)}.
     *
     * @return the output print stream
     */
    public PrintStream getOut() {
        return out;
    }

    /**
     * Returns the {@link InputStream} providing lines submitted by the user,
     * suitable for use with {@link System#setIn(InputStream)}.
     *
     * @return the console input stream
     */
    public InputStream getIn() {
        return in;
    }

    /**
     * Clears all text from the output area and resets the locked input offset.
     */
    public void clear() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                programmatic = true;
                outputArea.setText("");
                programmatic = false;
                inputStart = 0;
            }
        });
    }

    /**
     * Updates the text displayed in the fixed menu header without modifying the
     * output area.
     *
     * @param text the menu text to display
     */
    public void setMenu(final String text) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                menuArea.setText(text);
                revalidate();
                repaint();
            }
        });
    }

    /**
     * Requests keyboard focus for the interactive console text area.
     */
    public void focusInput() {
        outputArea.requestFocusInWindow();
    }

    /**
     * Schedules text to be appended to the output area on the Event Dispatch Thread.
     *
     * @param s the text to append
     */
    private void appendText(final String s) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                appendNow(s);
            }
        });
    }

    /**
     * Appends text directly to the output area and advances the locked input boundary.
     * Must be invoked on the Event Dispatch Thread.
     *
     * @param s the text to append
     */
    private void appendNow(String s) {
        programmatic = true;
        outputArea.append(s);
        programmatic = false;
        inputStart = outputArea.getDocument().getLength();
        outputArea.setCaretPosition(inputStart);
    }

    /**
     * Output stream that forwards written bytes as UTF-8 text to the console
     * output area.
     */
    private class AreaOutputStream extends OutputStream {

        /**
         * Writes a single byte to the console output area.
         *
         * @param b the byte to write
         */
        @Override
        public void write(int b) {
            write(new byte[]{(byte) b}, 0, 1);
        }

        /**
         * Writes a slice of bytes decoded as UTF-8 to the console output area.
         *
         * @param b the byte buffer
         * @param off the starting offset in the buffer
         * @param len the number of bytes to write
         */
        @Override
        public void write(byte[] b, int off, int len) {
            try {
                appendText(new String(b, off, len, CHARSET));
            } catch (UnsupportedEncodingException ex) {
                throw new IllegalStateException(ex);
            }
        }
    }

    /**
     * Blocking {@link InputStream} backed by a queue of bytes submitted from
     * the console UI.
     */
    private static class QueueInputStream extends InputStream {

        private final BlockingQueue<Integer> queue = new LinkedBlockingQueue<Integer>();

        /**
         * Enqueues the UTF-8 bytes of the given string for reading.
         *
         * @param s the input string to enqueue
         */
        void feed(String s) {
            try {
                for (byte b : s.getBytes(CHARSET)) {
                    queue.add(b & 0xFF);
                }
            } catch (UnsupportedEncodingException ex) {
                throw new IllegalStateException(ex);
            }
        }

        /**
         * Reads the next byte from the queue, blocking until input is available.
         *
         * @return the next byte as an unsigned integer (0-255), or {@code -1} if interrupted
         * @throws IOException if an I/O error occurs
         */
        @Override
        public int read() throws IOException {
            try {
                return queue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1;
            }
        }

        /**
         * Reads up to {@code len} bytes into the target buffer, blocking for the
         * first byte and then draining any immediately available bytes.
         *
         * @param b the destination byte array
         * @param off the starting offset in {@code b}
         * @param len the maximum number of bytes to read
         * @return the number of bytes read, or {@code -1} if interrupted before reading any byte
         * @throws IOException if an I/O error occurs
         */
        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (len == 0) {
                return 0;
            }
            int first = read();
            if (first == -1) {
                return -1;
            }
            b[off] = (byte) first;
            int count = 1;
            Integer next;
            while (count < len && (next = queue.poll()) != null) {
                b[off + count++] = (byte) next.intValue();
            }
            return count;
        }
    }
}
