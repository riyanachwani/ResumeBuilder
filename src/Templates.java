import java.util.List;

/** Every resume template the app offers, in the order the picker shows them. */
public final class Templates {

    private static final List<ResumeTemplate> ALL = List.of(
            new ClassicTemplate(),
            new SidebarTemplate(),
            new MinimalTemplate(),
            new ExecutiveTemplate(),
            new TimelineTemplate(),
            new DeveloperTemplate(),
            new ElegantTemplate());

    private Templates() {
    }

    public static List<ResumeTemplate> all() {
        return ALL;
    }

    /** Finds a template by its id, falling back to the first one. */
    public static ResumeTemplate byId(String id) {
        for (ResumeTemplate template : ALL) {
            if (template.id().equals(id)) {
                return template;
            }
        }
        return ALL.get(0);
    }
}
