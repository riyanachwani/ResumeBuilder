# Resume Builder

A Java Swing desktop app for writing a one-page resume. You fill it in section by section, and the real A4 page updates beside you as you type, in whichever of seven templates you pick.

![The Resume Builder studio](docs/screenshots/studio.png)

## How it works

The window is laid out like a document editor:

- **Section rail (left):** the six parts of a resume, numbered in order: Personal details, Summary, Experience, Education, Skills and Certificates. Each one shows how far it has got ("4 roles", "28 words") and turns green when it is complete, or amber with a count when something in it needs fixing.
- **Step editor (middle):** one section at a time, with labelled fields and **Back** and **Next** buttons to move through the steps.
- **Live page (right):** the resume as it will print, on a white A4 sheet. It redraws with every keystroke and says whether everything still fits on one page.
- **Template strip:** small pages above the live page, each drawn with *your* resume, so you can compare designs at a glance and switch with one click.

## Features

- **Seven templates**, all drawn as vector graphics so print and PDF output stay sharp:

  | Template | Look |
  | --- | --- |
  | Classic | Centred serif name and a single column with fine rules |
  | Sidebar | A coloured column with contact details, skill pills and certificates |
  | Minimal | Large light name, with section labels in a left margin |
  | Executive | A dark header band, with a tinted side panel for education and skills |
  | Timeline | Jobs and studies down a dated line, with an initials badge |
  | Developer | Code-style headings, a key and value contact table and skill tags |
  | Elegant | A centred serif letterhead with spaced capitals and diamond markers |

  ![All seven templates](docs/screenshots/templates.png)

- **Accent colours:** each template has its own colour. Seven tested swatches and a colour picker let you choose any other.
- **As many jobs and schools as you need:** each entry is a card you can add, move up or down, or remove.

  ![Experience cards](docs/screenshots/experience.png)

- **Skill tags:** type a skill and press Enter (commas add several at once), click a tag to remove it, or add one from the suggestions.
- **Summary counter:** a live character count against the 600-character limit.
- **Fix-it notes:** problems show right under the section's title, for example an email address that doesn't look right, a phone number with too few digits, a link that isn't a web address, education years like `2022-2019`, or a job without a role.

  ![Fix-it notes](docs/screenshots/fix-it-notes.png)

- **Resume strength:** a score out of 100 at the foot of the rail, with the most useful next step, such as "Grow the summary to two or three sentences".
- **Save and open:** resumes are saved as `.resume` files, together with the template and accent colour. **New** starts blank or from a filled-in example.
- **Autosave:** work in progress is kept in `~/.resumebuilder/` and reopens on the next start, so closing the app or a crash doesn't lose anything. The app also asks before you lose unsaved changes.
- **Export:**
  - **Print or save as PDF** on A4. PDF printers produce real, selectable text.
  - **Save as PNG image** at three times screen resolution.
  - **Save as plain text** or **Copy as plain text**, for job sites and application forms that read resumes automatically.

  Before exporting, the app lists anything that still needs fixing and warns if the resume runs past one page.
- **Keyboard shortcuts:** Ctrl+N new, Ctrl+O open, Ctrl+S save, Ctrl+P print (Cmd on macOS).

## Design

The studio has its own **Charcoal and Cyan** look, so the app's chrome never competes with the resume:

| Role | Colour |
| --- | --- |
| Desk behind the page | Charcoal `#15171B` |
| Top bar and section rail | Graphite `#1D2025` |
| Actions, focus and the selected step | Cyan `#22B8CF` |
| Editing panel | Mist `#F4F5F7` |
| Text | Ink `#1B1D21` |
| Complete / needs work | Green `#2FA36B` / Amber `#E0A100` |

All of the studio's colours and fonts live in `src/Studio.java`. Each template keeps its own colours in its own class.

## Tech stack

- Java (configured for Java 20, also builds on newer JDKs), with no outside libraries
- Swing, with hand-written layouts and custom-painted components
- `java.awt.print` for printing, `javax.imageio` for PNG export
- NetBeans / Apache Ant project (`build.xml`, `nbproject/`)

## Project structure

```
src/
├── ResumeStudio.java       # Main window: top bar, section rail, step editor and live page (main class)
├── SectionRail.java        # Numbered sections with progress and the strength score
├── SectionEditor.java      # Base class for one step of the editor
├── PersonalEditor.java     # Step 1: name, headline and contact details
├── SummaryEditor.java      # Step 2: summary with a character counter
├── ExperienceEditor.java   # Step 3: job cards
├── EducationEditor.java    # Step 4: school cards
├── SkillsEditor.java       # Step 5: skill tags and suggestions
├── CertificatesEditor.java # Step 6: one line per certificate
├── EntryList.java          # Cards you can add, reorder and remove
├── LivePage.java           # The A4 page beside the editor
├── TemplateStrip.java      # Template thumbnails drawn with your resume
├── AccentPicker.java       # Accent colour swatches
├── Resume.java             # The resume itself: contact details, jobs, schools, skills and certificates
├── Draft.java              # The resume while it is being edited
├── ResumeValidator.java    # Checks, each pointing to the section it belongs to
├── ResumeScore.java        # Resume strength and the next tip
├── ResumeStore.java        # Saves and opens .resume files
├── PlainTextResume.java    # Plain-text version for job sites
├── TemplatePrintable.java  # Prints a template on A4 and renders it to an image
├── ResumeTemplate.java     # The template interface
├── Templates.java          # The list of templates
├── Typesetter.java         # Text layout for templates: wrapping, fitting and font fallbacks
├── *Template.java          # Classic, Sidebar, Minimal, Executive, Timeline, Developer, Elegant
└── Studio.java, StudioButton.java, HintField.java, Chip.java, Form.java, ...  # Studio look and controls
test/
└── ResumeTests.java        # Self tests, run with "ant selftest"
docs/screenshots/           # Pictures used in this README
```

## Getting started

### Prerequisites

- JDK 20 or newer
- Apache NetBeans or Apache Ant (optional: the app needs no outside libraries)

### Run in NetBeans

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/ResumeBuilder.git
   ```
2. In NetBeans, choose **File > Open Project** and select the `ResumeBuilder` folder.
3. Run the project (main class `ResumeStudio`).

### Run from the command line

With Ant:

```bash
cd ResumeBuilder
ant run
```

Or with the JDK alone:

```bash
cd ResumeBuilder
javac -d out src/*.java
java -cp out ResumeStudio
```

### Run the tests

```bash
ant selftest
```

Or without Ant:

```bash
javac -d out src/*.java test/ResumeTests.java
java -Djava.awt.headless=true -cp out ResumeTests
```

## Usage

1. Work through the sections on the left, or click any of them to jump straight there.
2. Watch the page on the right. Click a thumbnail to try another template, and a swatch to change the accent colour.
3. Fix anything marked in amber, and use the strength score's tip to round the resume off.
4. Click **Save** to keep a `.resume` file you can open and edit later.
5. Click **Export** to print, save a PDF, save a PNG or get a plain-text copy.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
