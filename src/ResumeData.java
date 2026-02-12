import java.util.List;

/**
 * Everything the user entered on the form, collected in one place so the
 * preview, the validator and the tests all work from the same values.
 */
public record ResumeData(
        String name,
        String profile,
        String phone,
        String email,
        String url,
        String schoolYears,
        String schoolInfo,
        String degreeYears,
        String degreeInfo,
        List<String> skills,
        List<String> certificates,
        List<String> experience) {

    public ResumeData {
        name = clean(name);
        profile = clean(profile);
        phone = clean(phone);
        email = clean(email);
        url = clean(url);
        schoolYears = clean(schoolYears);
        schoolInfo = clean(schoolInfo);
        degreeYears = clean(degreeYears);
        degreeInfo = clean(degreeInfo);
        skills = cleanList(skills);
        certificates = cleanList(certificates);
        experience = cleanList(experience);
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static List<String> cleanList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .map(ResumeData::clean)
                .filter(v -> !v.isEmpty())
                .toList();
    }
}
