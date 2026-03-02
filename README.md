# Resume Builder

A Java Swing desktop application for building a one-page resume from a form, previewing it, and printing it or saving it as a PDF.

## Overview

Resume Builder opens a form where you fill in your details section by section. Clicking **Create** checks your details and lays them out as a formatted resume. From the preview you can print it or save it as a PDF, and closing the preview takes you back to the form with everything you typed still there.

## Features

- **Resume form** with sections for:
  - Name and profile summary
  - Contact details: phone number, email and GitHub or website link
  - Education: school and degree details with years
  - Skills, certificates and experience (four entries each)
- **Hints instead of placeholder text**: empty fields show a grey hint that disappears while you type and never ends up on the resume. Text you have typed is never cleared by clicking a field.
- **Sample content**: skills, certificates, experience and education come pre-filled with example values you can edit.
- **Checks before creating**: Create lists anything that needs fixing in one message, such as a missing name, an email address that doesn't look right, a phone number with too few digits, a link that isn't a web address, education years like `2022-2019`, a profile too long for the page, or no skills.
- **Safe text handling**: characters such as `&`, `<` and `>` show exactly as typed, and empty entries are left off the resume instead of showing empty bullets.
- **Accent colour**: **Choose Color** sets the colour of the band behind your name and of the section headings on the resume.
- **Preview and edit**: the preview opens beside the form, and closing it returns you to the form to make changes.
- **Print / Save as PDF**: prints the resume on one A4 page, scaled evenly to fit. It is drawn as sharp vector output, so PDF printers save real, selectable text. A clear message appears if no printer is installed or printing fails.

## Design

The app uses its own **Oxblood and Brass** theme:

| Role | Colour |
| --- | --- |
| Header, accent band and headings | Oxblood `#6E1F2B` |
| Rules, markers and primary button | Brass `#B8892B` |
| Window background | Parchment `#FAF6EE` |
| Cards and resume page | White `#FFFFFF` |
| Text | Ink `#2A2324` |
| Borders | Line `#E3D7C3` |

Headings use a serif face (Georgia, with fallbacks to fonts present on every system) and the form uses a clean sans-serif. All colours and fonts live in `src/Theme.java`.

## Tech stack

- Java (project configured for Java 20, also builds on newer JDKs)
- Swing (forms designed with the NetBeans GUI Builder), `java.awt.print` for printing
- NetBeans / Apache Ant project (`build.xml`, `nbproject/`)

## Project structure

```
src/
├── Frame1.java             # Main window: resume input form (main class)
├── Frame1.form             # NetBeans GUI Builder layout
├── PrintFrame.java         # Resume preview and print / save as PDF
├── PrintFrame.form
├── ResumeData.java         # Everything entered on the form, trimmed and cleaned
├── ResumeValidator.java    # Checks the details before the resume is built
├── ResumeFormatter.java    # Escapes text and builds the HTML the preview shows
├── ResumePrintable.java    # Prints the resume on one evenly scaled page
├── PlaceholderSupport.java # Grey hints for empty fields
├── Theme.java              # Oxblood and Brass colours and fonts
└── illustrations/          # Phone and mail icons
test/
└── ResumeTests.java        # Self tests, run with "ant selftest"
build.xml                   # Ant build script
nbproject/                  # NetBeans project configuration
```

## Getting started

### Prerequisites

- JDK 20 or newer
- Apache NetBeans (recommended) or Apache Ant. The forms use NetBeans' AbsoluteLayout library, which NetBeans provides.

### Run in NetBeans

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/ResumeBuilder.git
   ```
2. In NetBeans, choose **File > Open Project** and select the `ResumeBuilder` folder.
3. Run the project (main class `Frame1`).

### Run from the command line

```bash
cd ResumeBuilder
ant run
```

### Run the tests

```bash
ant selftest
```

## Usage

1. Fill in or edit each section of the form.
2. Optionally click **Choose Color** to pick an accent colour.
3. Click **Create**. If anything needs fixing, a message lists it; otherwise the resume preview opens.
4. Click **Print / Save as PDF** and choose a printer, or a PDF printer such as "Microsoft Print to PDF", to save the file.
5. Close the preview to go back to the form and make changes.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
