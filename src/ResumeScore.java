import java.util.ArrayList;
import java.util.List;

/**
 * A rough "resume strength" out of 100 and the next most useful thing to
 * add. It rewards a complete, readable resume rather than a long one.
 */
public final class ResumeScore {

    /** The score and tips, the first tip being the one worth doing next. */
    public record Result(int score, List<String> tips) {
        public String nextTip() {
            return tips.isEmpty() ? "Looks complete. Pick a template and export it." : tips.get(0);
        }
    }

    private ResumeScore() {
    }

    public static Result of(Resume r) {
        int score = 0;
        List<String> tips = new ArrayList<>();

        if (!r.name().isBlank()) {
            score += 10;
        } else {
            tips.add("Add your name.");
        }
        if (ResumeValidator.isValidEmail(r.email())) {
            score += 10;
        } else {
            tips.add("Add an email address recruiters can reply to.");
        }
        if (!r.headline().isBlank()) {
            score += 5;
        } else {
            tips.add("Add a headline, like the role you want.");
        }
        if (!r.phone().isBlank() || !r.website().isBlank()) {
            score += 5;
        } else {
            tips.add("Add a phone number or a portfolio link.");
        }

        int words = r.summary().isBlank() ? 0 : r.summary().strip().split("\\s+").length;
        if (words >= 20) {
            score += 15;
        } else if (words > 0) {
            score += 7;
            tips.add("Grow the summary to two or three sentences.");
        } else {
            tips.add("Write a short summary under your name.");
        }

        if (!r.jobs().isEmpty()) {
            score += 15;
            boolean described = r.jobs().stream().allMatch(j -> !j.details().isBlank());
            if (described) {
                score += 10;
            } else {
                tips.add("Say what you did in each role, in a line or two.");
            }
        } else {
            tips.add("Add a job, internship or project.");
        }

        if (!r.schools().isEmpty()) {
            score += 10;
        } else {
            tips.add("Add your education.");
        }

        int skills = r.skills().size();
        if (skills >= 5) {
            score += 10;
        } else if (skills > 0) {
            score += 5;
            tips.add("List at least five skills.");
        } else {
            tips.add("Add your skills.");
        }

        if (!r.certificates().isEmpty()) {
            score += 5;
        }

        List<ResumeValidator.Problem> problems = ResumeValidator.check(r);
        if (problems.isEmpty()) {
            score += 5;
        } else {
            tips.add(0, problems.get(0).message());
        }
        return new Result(Math.min(100, score), List.copyOf(tips));
    }
}
