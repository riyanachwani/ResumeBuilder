import java.util.function.Consumer;
import javax.swing.JTextField;

/** Step 1: name, headline and how to get in touch. */
class PersonalEditor extends SectionEditor {

    private final JTextField name = HintField.field("Riya Nachwani");
    private final JTextField headline = HintField.field("Software Engineer");
    private final JTextField email = HintField.field("you@example.com");
    private final JTextField phone = HintField.field("+91 98765 43210");
    private final JTextField location = HintField.field("City, Country");
    private final JTextField website = HintField.field("github.com/you");
    private boolean loading;

    PersonalEditor() {
        super(ResumeValidator.Section.PERSONAL, "Personal details",
                "The top of the page. Recruiters look here first.");
        bind(name, v -> draft.name = v);
        bind(headline, v -> draft.headline = v);
        bind(email, v -> draft.email = v);
        bind(phone, v -> draft.phone = v);
        bind(location, v -> draft.location = v);
        bind(website, v -> draft.website = v);
        Form form = new Form()
                .full("Full name", name)
                .full("Headline", headline)
                .pair("Email", email, "Phone", phone)
                .pair("Location", location, "Website or portfolio", website);
        add(Scrolls.plain(form.end()));
    }

    private void bind(JTextField field, Consumer<String> setter) {
        HintField.onChange(field, () -> {
            setter.accept(field.getText());
            if (!loading) {
                changed();
            }
        });
    }

    @Override
    void fill() {
        loading = true;
        name.setText(draft.name);
        headline.setText(draft.headline);
        email.setText(draft.email);
        phone.setText(draft.phone);
        location.setText(draft.location);
        website.setText(draft.website);
        loading = false;
    }

    @Override
    String summary() {
        return draft.name.isBlank() ? "Name and contact" : draft.name.strip();
    }
}
