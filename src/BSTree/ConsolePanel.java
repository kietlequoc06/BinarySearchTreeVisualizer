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
 * Màn hình "console" nằm ngay trong cửa sổ Java.
 *
 * Cách hoạt động: - System.out -> chữ được ghi vào khung này (xem
 * AreaOutputStream) - System.in -> chữ người dùng gõ ngay sau "Choice: " rồi
 * nhấn Enter sẽ được đưa cho Scanner trong Main (xem QueueInputStream)
 *
 * Chỉ có MỘT khung chữ duy nhất (JTextArea): + Phần chương trình in ra : bị
 * khóa, không sửa/xóa được + Phần sau dòng cuối cùng : người dùng gõ được
 * (giống console thật)
 */
public class ConsolePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String CHARSET = "UTF-8";

    private final JTextArea menuArea = new JTextArea();   //khung menu cố định phía trên
    // Khung hiển thị + nhập liệu
    private final JTextArea outputArea = new JTextArea();

    // Hàng đợi chứa các byte người dùng đã gõ, Scanner sẽ đọc từ đây
    private final QueueInputStream in = new QueueInputStream();

    // PrintStream để gán cho System.setOut(...)
    private final PrintStream out;

    // Vị trí bắt đầu được phép gõ. Mọi chữ có vị trí < inputStart là chữ của
    // chương trình, bị khóa. Giá trị này được cập nhật mỗi khi chương trình in thêm chữ.
    private int inputStart = 0;

    // true  = chương trình đang tự ghi chữ (bỏ qua bộ lọc khóa)
    // false = người dùng đang gõ (áp dụng bộ lọc khóa)
    private boolean programmatic = false;

    public ConsolePanel() {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        // [NEW] Khung menu: chỉ đọc, luôn nằm trên cùng, cao vừa đúng số dòng
        menuArea.setEditable(false);
        menuArea.setFocusable(false);
        menuArea.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        menuArea.setBackground(new Color(238, 244, 255));
        menuArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(menuArea, BorderLayout.NORTH);

        // Cấu hình khung chữ 
        outputArea.setEditable(true);               // cho phép gõ (bị giới hạn bởi bộ lọc bên dưới)
        outputArea.setLineWrap(true);               // tự xuống dòng khi dài
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        outputArea.setBackground(new Color(250, 250, 250));
        // Luôn tự cuộn xuống cuối khi có chữ mới
        ((DefaultCaret) outputArea.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        //Bộ lọc: chỉ cho sửa phía sau inputStart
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
                // Chặn Backspace/Delete xóa vào phần chữ của chương trình
                if (programmatic || offset >= inputStart) {
                    super.remove(fb, offset, length);
                }
            }
        });

        // Nhấn Enter: gửi phần vừa gõ cho Scanner
        outputArea.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "submit");
        outputArea.getActionMap().put("submit", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                // Lấy đúng phần người dùng vừa gõ (từ inputStart tới cuối)
                String text = outputArea.getText().substring(inputStart);
                appendNow("\n");           // xuống dòng giống console thật
                in.feed(text + "\n");      // đưa cho Scanner đang chờ trong Main
            }
        });

        //Click chuột đâu cũng đưa con trỏ về cuối để gõ tiếp
        outputArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
            }
        });

        // ---------- Tạo PrintStream trỏ vào khung chữ ----------
        try {
            out = new PrintStream(new AreaOutputStream(), true, CHARSET);
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /**
     * Dùng cho System.setOut(...) : println/print sẽ hiện trong khung này.
     */
    public PrintStream getOut() {
        return out;
    }

    /**
     * Dùng cho System.setIn(...) : Scanner sẽ đọc chữ người dùng gõ trong khung
     * này.
     */
    public InputStream getIn() {
        return in;
    }

    /**
     * Xóa sạch màn hình (gọi mỗi khi người dùng chọn chức năng mới).
     */
    public void clear() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                programmatic = true;      // cho phép xóa phần chữ bị khóa
                outputArea.setText("");
                programmatic = false;
                inputStart = 0;
            }
        });
    }

    /**
     * [NEW] Đổi nội dung khung menu (không đụng tới khung output).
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
     * Đưa con trỏ vào khung để người dùng gõ được ngay khi mở chương trình.
     */
    public void focusInput() {
        outputArea.requestFocusInWindow();
    }

    /**
     * Thêm chữ của chương trình vào cuối khung (luôn chạy trên luồng giao
     * diện).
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
     * Ghi chữ vào cuối khung, rồi đánh dấu "từ đây trở đi là chỗ người dùng
     * gõ". Chỉ được gọi trên luồng giao diện (trong invokeLater hoặc trong sự
     * kiện phím).
     */
    private void appendNow(String s) {
        programmatic = true;
        outputArea.append(s);
        programmatic = false;
        inputStart = outputArea.getDocument().getLength();
        outputArea.setCaretPosition(inputStart);
    }

    // OutputStream -> khung chữ
    // Mọi thứ Main in ra bằng System.out sẽ đi qua class này
    private class AreaOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            write(new byte[]{(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            try {
                appendText(new String(b, off, len, CHARSET));
            } catch (UnsupportedEncodingException ex) {
                throw new IllegalStateException(ex);
            }
        }
    }

    // Chữ người dùng gõ -> InputStream cho Scanner
    private static class QueueInputStream extends InputStream {

        private final BlockingQueue<Integer> queue = new LinkedBlockingQueue<Integer>();

        /**
         * Đưa chữ người dùng vừa gõ vào hàng đợi cho Scanner đọc.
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
         * Đọc 1 byte: chờ (block) tới khi người dùng gõ xong và nhấn Enter.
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
         * Scanner đọc theo mảng: chờ byte đầu, rồi lấy thêm những byte đang có
         * sẵn.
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
