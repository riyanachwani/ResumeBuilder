import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Step 6: certificates and courses, one per line. */
class CertificatesEditor extends SectionEditor {

    private final JPanel rows = new JPanel();
    private final List<JTextField> fields = new ArrayList<>();
    private boolean loading;

    CertificatesEditor() {
        super(ResumeValidator.Section.CERTIFICATES, "Certificates",
                "Courses and certificates, with who issued them.");
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        setBody(new Form().full("Certificates", rows).end());
    }

    private void write() {
        draft.certificates.clear();
        for (JTextField f : fields) {
            draft.certificates.add(f.getText());
        }
        if (!loading) {
            changed();
        }
    }

    @Override
    void fill() {
        loading = true;
        fields.clear();
        for (String c : draft.certificates) {
            fields.add(newField(c));
        }
        loading = false;
        rebuild();
    }

    private JTextField newField(String text) {
        JTextField f = HintField.field("Java Programming, Great Learning");
        f.setText(text);
        HintField.onChange(f, this::write);
        f.addActionListener(e -> addRow());
        return f;
    }

    private void addRow() {
        JTextField f = newField("");
        fields.add(f);
        rebuild();
        write();
        f.requestFocusInWindow();
    }

    private void rebuild() {
        rows.removeAll();
        for (JTextField f : fields) {
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(f, BorderLayout.CENTER);
            StudioButton remove = new StudioButton("Remove", StudioButton.Kind.LINK);
            remove.setForeground(Studio.DANGER);
            remove.addActionListener(e -> {
                fields.remove(f);
                rebuild();
                write();
            });
            row.add(remove, BorderLayout.EAST);
            row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            rows.add(row);
            rows.add(Box.createVerticalStrut(8));
        }
        StudioButton add = new StudioButton("+  Add a certificate", StudioButton.Kind.SECONDARY);
        add.addActionListener(e -> addRow());
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setOpaque(false);
        addRow.setAlignmentX(LEFT_ALIGNMENT);
        addRow.add(add);
        addRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, add.getPreferredSize().height));
        rows.add(addRow);
        rows.revalidate();
        rows.repaint();
    }

    @Override
    String summary() {
        long n = draft.certificates.stream().filter(c -> !c.isBlank()).count();
        return n == 0 ? "Optional" : n + (n == 1 ? " certificate" : " certificates");
    }
}
