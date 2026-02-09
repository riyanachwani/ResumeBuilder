# Resume Builder

A Java Swing desktop application for building a one-page resume from a form and printing it or saving it as a PDF.

## Overview

Resume Builder opens a form where you fill in your details section by section. Clicking **Create** lays the content out in a formatted resume preview, which you can then send to a printer or a "Save as PDF" print service.

## Features

- **Resume form** with sections for:
  - Name and profile description
  - Contact details: phone number, email and Git URL
  - Education: school and degree details with years
  - Skills, certificates and experience (four entries each)
- **Sample content**: fields come pre-filled with example values, and placeholder fields clear when clicked.
- **Theme colour**: **Choose Color** opens a colour picker to set the accent colour of the resume.
- **Formatted preview**: **Create** builds the resume layout (Profile, Contact, Education, Skills, Certificates and Experience sections).
- **Print / Save as PDF**: renders the resume panel to an image and opens the system print dialog, so it can be printed or saved as a PDF.

## Tech stack

- Java (project configured for Java 20)
- Swing (forms designed with the NetBeans GUI Builder), `java.awt.print` for printing
- NetBeans / Apache Ant project (`build.xml`, `nbproject/`)

## Project structure

```
src/
├── Frame1.java          # Main window: resume input form (main class)
├── Frame1.form          # NetBeans GUI Builder layout
├── PrintFrame.java      # Resume preview and print / save as PDF
├── PrintFrame.form
└── illustrations/       # Phone and mail icons
build.xml                # Ant build script
nbproject/               # NetBeans project configuration
```

## Getting started

### Prerequisites

- [JDK 20](https://www.oracle.com/java/technologies/downloads/) or newer
- [Apache NetBeans](https://netbeans.apache.org/download/index.html) (recommended) or Apache Ant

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

## Usage

1. Fill in or edit each section of the form.
2. Optionally click **Choose Color** to pick an accent colour.
3. Click **Create** to open the resume preview.
4. Click **Print/ Save as pdf** and choose a printer, or a PDF printer such as "Microsoft Print to PDF", to save the file.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
