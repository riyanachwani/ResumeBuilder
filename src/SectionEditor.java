import java.awt.BorderLayout;
import javax.swing.JPanel;

/**
 * One step of the editor, such as Personal or Experience. It shows the
 * fields for its part of the resume, fills them from the draft, writes
 * changes straight back into it and then calls the change listener.
 */
abstract class SectionEditor extends JPanel {

    final ResumeValidator.Section section;
    final String title;
    final String hint;
    Runnable onChange = () -> { };
    Draft draft = new Draft();

    SectionEditor(ResumeValidator.Section section, String title, String hint) {
        super(new BorderLayout());
        this.section = section;
        this.title = title;
        this.hint = hint;
        setOpaque(false);
    }

    /** Shows the draft's values in the fields. */
    final void load(Draft draft) {
        this.draft = draft;
        fill();
    }

    abstract void fill();

    /** A few words for the section rail, like "3 roles". */
    abstract String summary();

    void changed() {
        onChange.run();
    }
}
