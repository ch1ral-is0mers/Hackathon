"""Builds the FOP project report for StudyMate (Track 1, Team SGDW)."""
import os

import report_base as base
from report_base import (BODY, BLUE, GREY, NAVY, caption, code_block, figure, heading,
                         numbered, para, table, toc_page, Cm, Inches, Pt, RGBColor)
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOTS = os.path.join(ROOT, "docs", "screenshots")
FIGS = os.path.join(ROOT, "docs", "figures")
OUT = os.path.join(ROOT, "docs", "OCC6_T1_StudyMate_TeamSGGW_Report.docx")


def setup():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Cm(21.0)
    section.page_height = Cm(29.7)
    section.top_margin = Cm(2.0)
    section.bottom_margin = Cm(1.8)
    section.left_margin = Cm(2.2)
    section.right_margin = Cm(2.2)
    section.different_first_page_header_footer = True

    normal = doc.styles["Normal"]
    normal.font.name = BODY
    normal.font.size = Pt(10.5)
    normal.paragraph_format.space_after = Pt(6)
    rpr = normal.element.get_or_add_rPr()
    fonts = rpr.find(qn("w:rFonts"))
    if fonts is None:
        fonts = OxmlElement("w:rFonts")
        rpr.append(fonts)
    fonts.set(qn("w:eastAsia"), BODY)

    footer = section.footer.paragraphs[0]
    footer.text = ""
    footer.paragraph_format.tab_stops.add_tab_stop(Cm(16.6), 2)
    left = footer.add_run("FOP WIX1002  |  StudyMate: A Smart Quiz and Study Tutor")
    left.font.size = Pt(8)
    left.font.color.rgb = GREY
    footer.add_run("\t")
    base.add_page_number(footer)
    for run in footer.runs:
        run.font.size = Pt(8)
        run.font.color.rgb = GREY
    return doc


def cover(doc):
    for _ in range(2):
        doc.add_paragraph()
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("UNIVERSITI MALAYA")
    run.bold = True
    run.font.size = Pt(16)
    run.font.color.rgb = NAVY
    for text in ("Faculty of Computer Science and Information Technology",
                 "Fundamentals of Programming (FOP)"):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = p.add_run(text)
        run.font.size = Pt(10.5)

    doc.add_paragraph()
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("PROJECT REPORT")
    run.bold = True
    run.font.size = Pt(28)
    run.font.color.rgb = NAVY

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("StudyMate: A Smart Quiz and Study Tutor")
    run.italic = True
    run.font.size = Pt(15)
    doc.add_paragraph()

    info = [
        ("Track", "1 - Student Learning & Education"),
        ("Group name", "Team SGGW"),
        ("Group number", "OCC6"),
        ("Lecturer", "Nurul Binti Japar"),
        ("Backend", "Java (Java 17)"),
        ("Frontend tool", "Java Swing"),
        ("Submission date", "10/12/2026"),
        ("Video link", "[Paste unlisted video link here]"),
    ]
    t = doc.add_table(rows=0, cols=2)
    for label, value in info:
        cells = t.add_row().cells
        cells[0].width = Cm(5.0)
        cells[1].width = Cm(11.0)
        base.cell_text(cells[0], label, bold=True, size=10.5)
        base.cell_text(cells[1], value, size=10.5)
    doc.add_paragraph()

    p = doc.add_paragraph()
    run = p.add_run("Group Members")
    run.bold = True
    run.font.size = Pt(11)
    p.paragraph_format.space_before = Pt(6)

    table(doc, ["No.", "Full Name", "Matric No.", "Role"],
          [["1", "Chen Hongliang", "25007586", "Member"],
           ["2", "Tang Jizhi", "25007562", "Member"]],
          [1.4, 7.6, 4.4, 3.4], font=10)


def numbered_list(doc, items):
    for index, text in enumerate(items, start=1):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(0.9)
        p.paragraph_format.first_line_indent = Cm(-0.55)
        p.paragraph_format.space_after = Pt(3)
        run = p.add_run("%d.  %s" % (index, text))
        run.font.size = Pt(10.5)


def body(doc):
    heading(doc, "1. Introduction", 1)

    heading(doc, "1.1 Project Overview", 2)
    para(doc,
         "First-year programming students learn Java by reading notes and doing past-year "
         "questions, but a PDF answer sheet only says which option is correct. It does not say "
         "why the other option was tempting, which concept the student misunderstood, or what to "
         "revise next. StudyMate is a desktop study tutor that closes that loop: a student picks a "
         "topic and a difficulty, answers a short quiz, and receives an explanation for every "
         "wrong answer that names the misconception, shows the correct answer and quotes the "
         "concept note to review.")
    para(doc,
         "The system is built for the Fundamentals of Programming course under Track 1, Student "
         "Learning and Education. The backend is written entirely in Java 17 with plain arrays and "
         "counters instead of collections, two abstract class hierarchies with overridden methods, "
         "seven custom exception types and plain-text persistence. The front end is a Java Swing "
         "application that calls one backend facade for every action, so the quiz rules, the score "
         "calculation, the AI explanations and the file writes all happen in Java rather than in "
         "the interface.")
    para(doc,
         "After each attempt the student sees accuracy per topic and can ask the tutor to review "
         "the whole attempt. A lecturer role maintains the question bank, and every table is "
         "reloaded from seven text files when the program restarts.")

    heading(doc, "1.2 Objectives", 2)
    numbered_list(doc, [
        "Let students practise Java questions by topic and difficulty, with instant marking.",
        "Explain every wrong answer with the misconception attached to that option, the correct "
        "answer and the concept note to review.",
        "Track accuracy per topic and per attempt so the student knows what to revise next.",
        "Give lecturers a maintained question bank and the ability to add new questions.",
        "Persist all data in human-readable text files and restore the state after a restart.",
    ])

    heading(doc, "1.3 Scope and User Roles", 2)
    para(doc,
         "StudyMate has two roles. The role switch in the header changes what the interface "
         "allows, and the backend enforces the same rule again, so a user cannot bypass it.")
    table(doc,
          ["Role", "Who", "Can do"],
          [["Student",
            "Registered students (demo accounts S2024001-S2024005)",
            "Choose a topic and difficulty, take a quiz, submit one answer per question, read the "
            "AI explanation, review attempts, export a study summary."],
           ["Lecturer",
            "Course lecturer (demo accounts E4410, E4411)",
            "Browse the whole bank, add multiple-choice questions, and switch to a student view to "
            "check the practice flow."]],
          [2.6, 6.4, 8.2], caption="Table 1.1 - User roles and permissions")
    para(doc, "Table 1.2 lists the business rules and the code that enforces each one.")
    table(doc,
          ["#", "Business rule", "Enforced in"],
          [["BR1", "Only a registered student can start a quiz; only a lecturer can add questions.",
            "TutorFacade.startQuiz, addQuestion; PermissionDeniedException"],
           ["BR2", "A quiz has 1-15 questions and the chosen topic must contain enough questions for "
                   "the requested size.",
            "TutorFacade.startQuiz; NotEnoughQuestionsException"],
           ["BR3", "Each question is answered exactly once; an empty answer is rejected.",
            "TutorFacade.answer; QuizSession.isAnswered"],
           ["BR4", "A quiz can only be finished when every question is answered, and a finished quiz "
                   "cannot be submitted again.",
            "TutorFacade.finish; AttemptClosedException"],
           ["BR5", "Short answers are checked case-insensitively after trimming and ignoring "
                   "punctuation.",
            "ShortAnswerQuestion.isCorrect"],
           ["BR6", "A question id must be unique and the topic must exist before a question is added.",
            "TutorFacade.addQuestion; InvalidInputException, RecordNotFoundException"],
           ["BR7", "Question prompts and options may not contain '|' or '~' because those separate "
                   "the fields in questions.txt.",
            "TutorFacade.requireSafe; DataFileException on load"],
           ["BR8", "The score is correct answers divided by questions, and it is written to "
                   "attempts.txt with the date and time.",
            "TutorFacade.finish; QuizAttempt"]],
          [1.3, 9.3, 6.6], caption="Table 1.2 - Business rules and where they are enforced")

    heading(doc, "2. System Design", 1)

    heading(doc, "2.1 Class Diagram", 2)
    para(doc,
         "The system has two object hierarchies. User is the abstract parent of Student and "
         "Lecturer, and Question is the abstract parent of the three question types. Question "
         "declares isCorrect, correctAnswerText and misconceptionFor, and each subclass supplies "
         "its own version. Figure 2.1 shows the domain model.")
    figure(doc, os.path.join(FIGS, "class_diagram_domain.png"),
           "Figure 2.1 - Domain class diagram: the User and Question hierarchies plus the data "
           "classes", width_in=6.4)
    para(doc,
         "Figure 2.2 shows the backend classes. TutorFacade is the only class the Swing screens "
         "call; TutorData owns the arrays, TextStore reads and writes the text files, and "
         "TutorEngine builds the explanations.")
    figure(doc, os.path.join(FIGS, "class_diagram_backend.png"),
           "Figure 2.2 - Backend classes: facade, array store, text persistence and explanation "
           "engine", width_in=6.4)

    heading(doc, "2.2 Class Descriptions", 2)
    table(doc,
          ["Class", "Type", "Purpose / responsibility"],
          [["User", "Abstract class", "Shared identity (id, name, e-mail) and the abstract methods "
                                      "roleLabel() and canManageQuestions()."],
           ["Student", "Subclass of User", "Programme and year; cannot manage questions."],
           ["Lecturer", "Subclass of User", "Department and office; may add questions."],
           ["Question", "Abstract class", "Question id, topic, difficulty, prompt, concept note; "
                                          "declares isCorrect, correctAnswerText, "
                                          "misconceptionFor and detailRecord."],
           ["MultipleChoiceQuestion", "Subclass of Question", "Four options, the correct index and "
                                                              "one misconception note per option."],
           ["TrueFalseQuestion", "Subclass of Question", "True/false answer with a reason for each "
                                                         "wrong direction."],
           ["ShortAnswerQuestion", "Subclass of Question", "Accepted keywords and a hint; matching "
                                                           "ignores case and punctuation."],
           ["Topic", "Entity", "Topic id, name and description used by the filters."],
           ["KnowledgeNote", "Entity", "Concept note quoted by the tutor: title, keywords and "
                                       "body."],
           ["QuizAttempt", "Entity", "One finished quiz: score, answers and time stamp."],
           ["TutorData", "Repository", "Every table as an array plus a counter, with add, find and "
                                       "filter operations."],
           ["TextStore", "Persistence", "Loads and saves the seven files, validates every line and "
                                        "writes through a temporary file."],
           ["TutorFacade", "Service layer", "Quiz rules, scoring, lecturer permission, AI calls and "
                                            "the study summary export."],
           ["TutorEngine", "AI", "Explains a wrong answer and retrieves concept notes by keyword."],
           ["TutorReply", "Value object", "Explanation text, confidence, matched keywords and the "
                                          "quoted note."]],
          [3.4, 3.4, 10.0], font=8.5, caption="Table 2.1 - Class descriptions")

    heading(doc, "2.3 Inheritance and Polymorphism", 2)
    para(doc,
         "User stores the identity of every account and declares two behaviours. Student returns "
         "false from canManageQuestions() and Lecturer returns true, so the interface and the "
         "facade both ask the object instead of comparing role strings.")
    para(doc,
         "Question is the main example of polymorphism. The facade and the quiz screen only use "
         "the parent type: they call isCorrect(answer) and misconceptionFor(answer) without "
         "knowing which subclass is in the array. MultipleChoiceQuestion compares the selected "
         "letter with its correct index, TrueFalseQuestion compares the boolean, and "
         "ShortAnswerQuestion normalises the text and looks for any accepted keyword.")
    code_block(doc,
               "Question question = data.questionAt(i);\n"
               "boolean correct = question.isCorrect(given);      // subclass version runs\n"
               "String why = question.misconceptionFor(given);    // option-specific feedback\n"
               "String right = question.correctAnswerText();      // formatted for the type")
    para(doc,
         "The same design keeps the quiz runner simple: it builds a radio button for each entry of "
         "question.choices(), and a short-answer question simply returns an empty array. Adding a "
         "new question type therefore needs one new subclass and one line in Question.parse, while "
         "the quiz, the bank, the attempt review and the report keep working.")

    heading(doc, "2.4 Data Files", 2)
    para(doc,
         "All state lives in seven pipe-delimited text files. The first field is a record type, so "
         "a malformed line can be reported with its file and line number.")
    table(doc,
          ["File", "Format", "Example line"],
          [["students.txt", "STUDENT|matric|name|email|programme|year",
            "STUDENT|S2024001|Aina Sofea binti Rahman|ainasofea@siswa.um.edu.my|Information "
            "Systems|2"],
           ["lecturers.txt", "LECTURER|id|name|email|department|office",
            "LECTURER|E4410|Dr. Farah binti Osman|farah.osman@um.edu.my|Faculty of Computer "
            "Science|Room 3.12"],
           ["topics.txt", "TOPIC|id|name|description",
            "TOPIC|T02|Loops and Arrays|for, while, do-while and single and two dimensional "
            "arrays."],
           ["questions.txt", "QUESTION|type|id|topicId|difficulty|prompt|conceptId|explanation|detail",
            "QUESTION|MCQ|Q001|T01|EASY|Which keyword declares a constant that cannot be "
            "reassigned?|N01|final marks a variable...|var;final;const;static;...;B"],
           ["notes.txt", "NOTE|id|topicId|title|keywords|body",
            "NOTE|N01|T01|The final keyword|final,constant,reassign,immutable|A final variable can "
            "be assigned only once..."],
           ["attempts.txt", "ATTEMPT|id|matric|topicId|date|time|correct|total|answers",
            "ATTEMPT|A-1001|S2024001|T01|2026-12-02|10:15|3|6|Q001:B;Q002:TRUE;..."],
           ["activity.txt", "LOG|timestamp|message",
            "LOG|2026-12-10 16:07|Aina Sofea started a 5-question quiz on Java Basics"]],
          [2.7, 6.0, 8.1], font=7.5,
          caption="Table 2.2 - Text tables, formats and example records")
    para(doc,
         "The loader checks the number of fields for every record and wraps a bad line in a "
         "DataFileException that names the file and the line. Saving builds the new content, "
         "writes it to a .tmp file and then replaces the old file with a move, so a crash during a "
         "save cannot leave a half-written table. study-summary.txt is added when a student exports "
         "a report.")

    heading(doc, "3. Implementation Details", 1)

    heading(doc, "3.1 Use of Arrays (No Collections)", 2)
    para(doc,
         "TutorData stores every table as a plain array plus an int counter. No ArrayList, HashMap "
         "or other java.util collection is used anywhere in the project. When an array is full it "
         "is copied into an array twice the size:")
    code_block(doc,
               "private Question[] questions = new Question[8];\n"
               "private int questionCount;\n\n"
               "public void addQuestion(Question question) {\n"
               "    if (questionCount == questions.length) {\n"
               "        Question[] bigger = new Question[questions.length * 2];\n"
               "        for (int i = 0; i < questions.length; i++) {\n"
               "            bigger[i] = questions[i];\n"
               "        }\n"
               "        questions = bigger;\n"
               "    }\n"
               "    questions[questionCount] = question;\n"
               "    questionCount++;\n"
               "}")
    para(doc,
         "Lookup is a loop from 0 to count. Filtering by topic and difficulty builds a new compact "
         "array (TutorData.questionsFor), attempts are sorted newest-first with an insertion sort "
         "on a copy, and every getter such as allQuestions() returns a copy so a screen cannot "
         "change the database behind the facade's back. The GUI table model also stores a "
         "String[][], built from those copies.")

    heading(doc, "3.2 Key Methods and Business Rules", 2)
    table(doc,
          ["Method", "What it does / which rule it enforces"],
          [["TutorFacade.startQuiz",
            "Validates the student, the topic, the quiz size and the number of available "
            "questions, then builds a QuizSession with the chosen questions (BR1, BR2)."],
           ["TutorFacade.answer",
            "Rejects a closed quiz, a question outside the session, a second answer and an empty "
            "answer, records the answer and asks the engine for the explanation (BR3)."],
           ["TutorFacade.finish",
            "Requires every question to be answered, counts the correct answers, creates the "
            "attempt, saves it and closes the session (BR4, BR8)."],
           ["TutorFacade.addQuestion",
            "Checks the lecturer role, unique id, existing topic and reserved characters, then "
            "saves the question (BR1, BR6, BR7)."],
           ["TutorFacade.askTutor",
            "Detects an \"explain Qxxx\" command or retrieves a concept note, logs the answer and "
            "saves."],
           ["TutorFacade.explainAttempt",
            "Checks ownership of the attempt, rebuilds the wrong answers and returns one review "
            "reply."],
           ["TutorFacade.exportSummary",
            "Writes totals, mastery per topic and the attempt history to study-summary.txt."],
           ["TextStore.save",
            "Serialises all seven tables and replaces the old files through temporary files."]],
          [4.6, 12.4], font=8.5, caption="Table 3.1 - Key methods and the rules they enforce")
    para(doc, "The finish method is the place where the score rule lives, so the GUI cannot "
              "invent a result:")
    code_block(doc,
               "if (session.answeredCount() < session.size()) {\n"
               "    throw new InvalidInputException(\"answer\", \"Answer all questions first.\");\n"
               "}\n"
               "int correct = 0;\n"
               "for (int i = 0; i < session.size(); i++) {\n"
               "    Question question = session.getQuestions()[i];\n"
               "    if (question.isCorrect(session.answerFor(i))) {\n"
               "        correct++;\n"
               "    }\n"
               "}\n"
               "QuizAttempt attempt = new QuizAttempt(data.nextAttemptId(), matric, topicId,\n"
               "        LocalDate.now().toString(), LocalTime.now().format(CLOCK), correct,\n"
               "        session.size(), session.answersCopy());\n"
               "data.addAttempt(attempt);\n"
               "session.close();\n"
               "commit(\"finished \" + id + \" (\" + correct + \"/\" + session.size() + \")\");")

    heading(doc, "3.3 Custom Exception Handling", 2)
    para(doc,
         "Six custom exceptions extend a common LearningException base class, so the GUI catches "
         "one type and still shows a specific message with the exception class name.")
    table(doc,
          ["Exception", "When it is thrown", "Where it is caught / handled"],
          [["NotEnoughQuestionsException",
            "A quiz asks for more questions than the topic (and difficulty) contains.",
            "TutorFacade.startQuiz; the practice screen shows the error dialog."],
           ["PermissionDeniedException",
            "A student tries to add a question, or a user reviews another student's attempt.",
            "TutorFacade.addQuestion / explainAttempt; caught by the screens."],
           ["AttemptClosedException",
            "A second submit of the same quiz, or an answer after finishing.",
            "TutorFacade.answer / finish."],
           ["InvalidInputException",
            "Empty answer, bad quiz size, duplicate question id, reserved characters, missing "
            "fields.",
            "Every validation method in TutorFacade."],
           ["RecordNotFoundException",
            "Unknown topic, question or attempt id.",
            "TutorFacade lookups and the bank detail screen."],
           ["DataFileException", "Missing file, malformed line or unwritable folder.",
            "TextStore load/save; Application start-up and the Data files screen."],
           ["LearningException", "Base class for all of the above.",
            "Dialogs.error(Component, LearningException)."]],
          [4.2, 7.0, 5.8], font=8.5,
          caption="Table 3.2 - Custom exceptions and where they are handled")
    para(doc,
         "Every action follows the same pattern, and the dialog prints the concrete exception "
         "class so the marker can see that the custom type was really thrown and caught:")
    code_block(doc,
               "try {\n"
               "    AnswerResult result = facade.answer(session, questionId, given);\n"
               "    showFeedback(result);\n"
               "} catch (LearningException ex) {\n"
               "    Dialogs.error(this, ex);   // message + \"tutor.exception.<Type>\"\n"
               "}")

    heading(doc, "3.4 File Input and Output", 2)
    para(doc,
         "On start-up TutorFacade.initialize asks TextStore to load the seven files. If the data "
         "folder is empty the program seeds five students, two lecturers, four topics, 24 "
         "questions, 11 concept notes, six attempts and some activity lines, then saves them. After "
         "loading it adds a line such as \"System started: loaded 5 students, 24 questions, 11 "
         "concept notes, 6 attempts from data\" so the activity list itself proves the state was "
         "restored.")
    para(doc,
         "Every mutation calls commit(), which appends an activity line and calls TextStore.save. "
         "Saving writes each table with a StringBuilder to a temporary file and then moves it over "
         "the target, attempting an atomic move first. Reading uses Files.readString and splits the "
         "text into a String[], so no collection object is involved.")
    code_block(doc,
               "Files.writeString(temp, content, StandardCharsets.UTF_8);\n"
               "try {\n"
               "    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,\n"
               "            StandardCopyOption.ATOMIC_MOVE);\n"
               "} catch (IOException atomicFailed) {\n"
               "    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);\n"
               "}")

    heading(doc, "3.5 Frontend and Connection to the Backend", 2)
    para(doc,
         "The front end is a Java Swing application. A dark sidebar switches between six screens "
         "(Dashboard, Practice, Question bank, AI tutor, Progress and Data files) held in a "
         "CardLayout; a header shows the page title, the role switch and the date; a status bar "
         "reports the result of the last action. Rounded panels, hand-painted buttons and vector "
         "glyphs keep the look consistent without any image files.")
    para(doc,
         "The connection to the backend is deliberately narrow. Screens never touch TutorData or "
         "the text files; they call TutorFacade, receive model objects or arrays and render them. A "
         "button press therefore travels through five layers:")
    numbered_list(doc, [
        "The Swing control calls a facade method, for example answer(session, id, given).",
        "TutorFacade validates the request and throws a custom exception when a rule fails.",
        "On success it updates the model, appends an activity line and calls TextStore.save.",
        "It returns the result object (AnswerResult, QuizAttempt, TutorReply) to the screen.",
        "The screen refreshes its labels and tables from fresh array copies and shows a status "
        "message.",
    ])
    para(doc,
         "The quiz runner keeps only presentation state (the selected radio button and the current "
         "index); the question order, the answers and the score live in QuizSession and the facade. "
         "The role switch only changes what the interface enables, and TutorFacade still refuses a "
         "student who tries to add a question, which is the evidence that the front end is a view "
         "rather than the brain of the system.")

    heading(doc, "3.6 AI Feature", 2)
    para(doc,
         "The AI feature is an explanation engine that runs entirely inside the Java backend, so "
         "it works offline. It has two jobs: explain a single wrong answer, and answer free "
         "questions by retrieving a concept note.")
    numbered_list(doc, [
        "Every question stores the concept note it belongs to and one misconception text per "
        "option.",
        "When the student submits a wrong answer, the engine quotes the misconception for that "
        "option, shows the correct answer and appends the note body.",
        "Free questions are tokenised, stop words are removed, plurals are folded and every note "
        "is scored by its keywords.",
        "Confidence = 0.30 + 0.20 x matched + 0.10 x coverage, capped at 0.96; below 0.50 the tutor "
        "asks a clarifying question instead of guessing.",
    ])
    para(doc,
         "The result is explainable: the reply shows the confidence, the concept note it quoted "
         "and the reason the chosen option is wrong. Table 3.3 shows three real examples.")
    table(doc,
          ["Input", "Result"],
          [["Q001 answered \"A. var\"",
            "Wrong: \"var infers a type but the variable can still be reassigned\"; correct answer "
            "B. final; key idea from the note The final keyword (90% confidence)."],
           ["\"What does the final keyword do?\"",
            "Retrieved note The final keyword with 53% confidence (matched: final, constant, "
            "reassign)."],
           ["\"explain Q014\"",
            "Full question explanation with the correct signature rule and the note Overriding and "
            "overloading at 93% confidence."]],
          [6.6, 10.4], font=8.5, caption="Table 3.3 - Example tutor inputs and outputs")
    para(doc,
         "The limitation is that the explanation is authored, not generated: it is only as good as "
         "the misconception and note text in the data files. A natural next step is to generate "
         "extra hints with a language model through the Java HTTP client while keeping the same "
         "TutorReply contract and the offline fallback.")

    heading(doc, "4. Screenshots of Output", 1)
    para(doc,
         "All screenshots were captured from the running application with the demo data set: five "
         "students, two lecturers, four topics, 24 questions, 11 concept notes and seven attempts. "
         "The dashboard shows the student's progress and what to revise next.")
    figure(doc, os.path.join(SHOTS, "01_dashboard.png"),
           "Figure 4.1 - Dashboard: KPI cards, mastery by topic, recent attempts and next step",
           width_in=6.2)
    para(doc, "A quiz is configured from the Practice screen with a topic, a difficulty and a "
              "question count.")
    figure(doc, os.path.join(SHOTS, "02_practice_setup.png"),
           "Figure 4.2 - Practice setup with topic, difficulty and question count",
           width_in=5.6)
    figure(doc, os.path.join(SHOTS, "03_quiz_question.png"),
           "Figure 4.3 - Quiz runner: one question at a time with the progress bar",
           width_in=6.2)
    para(doc,
         "After submitting a wrong answer the tutor explains the misconception, shows the correct "
         "answer and quotes the concept note, with the confidence and the note name.")
    figure(doc, os.path.join(SHOTS, "04_quiz_feedback.png"),
           "Figure 4.4 - AI explanation after a wrong answer (90% confidence)",
           width_in=6.2)
    figure(doc, os.path.join(SHOTS, "05_quiz_summary.png"),
           "Figure 4.5 - Quiz summary with the score and per-question result",
           width_in=6.2)
    para(doc, "The question bank shows every question with its answer, explanation and concept "
              "note; a lecturer can add a new question from here.")
    figure(doc, os.path.join(SHOTS, "06_question_bank.png"),
           "Figure 4.6 - Question bank with the detail card for Q014",
           width_in=6.2)
    para(doc, "The tutor also answers free questions and can explain any question by id.")
    figure(doc, os.path.join(SHOTS, "07_tutor.png"),
           "Figure 4.7 - AI tutor answering a concept question and explaining Q014",
           width_in=6.2)
    para(doc,
         "Progress lists every attempt and can ask the tutor to review all wrong answers of the "
         "selected attempt; the study summary is exported as a text file.")
    figure(doc, os.path.join(SHOTS, "08_progress.png"),
           "Figure 4.8 - Progress: attempt history, mastery, attempt review and export",
           width_in=6.2)
    para(doc,
         "The Data files screen proves the file I/O: it lists the seven tables with their record "
         "counts and shows the raw text of the selected one.")
    figure(doc, os.path.join(SHOTS, "09_data_files.png"),
           "Figure 4.9 - Live view of questions.txt with 24 records",
           width_in=6.2)
    para(doc, "Two examples of the custom exceptions being thrown and caught by the GUI:")
    figure(doc, os.path.join(SHOTS, "10_error_questions.png"),
           "Figure 4.10 - NotEnoughQuestionsException: 15 questions requested, 6 available",
           width_in=4.2)
    figure(doc, os.path.join(SHOTS, "11_error_permission.png"),
           "Figure 4.11 - PermissionDeniedException: a non-lecturer tries to add a question",
           width_in=4.2)

    doc.add_page_break()
    heading(doc, "5. Requirements Checklist", 1)
    para(doc, "Table 5.1 maps each requirement from the brief to the evidence in this report.")
    table(doc,
          ["#", "Requirement", "Done?", "Evidence (figure / section)"],
          [["1", "Backend written in Java", "Yes",
            "src/tutor (model, data, service, ai, ui); all rules in TutorFacade (Section 3.2)."],
           ["2", "GUI frontend connected to the backend", "Yes",
            "Java Swing; Figures 4.1-4.5; one facade call per action (Section 3.5)."],
           ["3", "Plain arrays with counters (no Collections)", "Yes",
            "TutorData; code in Section 3.1; no java.util collection in the source."],
           ["4", "Inheritance and polymorphism", "Yes",
            "User and Question hierarchies; Figures 2.1-2.2; Section 2.3."],
           ["5", "Custom exceptions thrown and caught", "Yes",
            "Six exceptions plus a base class; Table 3.2; Figures 4.10-4.11."],
           ["6", "Data saved to and reloaded from files", "Yes",
            "TextStore; Table 2.2; Figures 4.9 and the restart line in 3.4."],
           ["7", "AI feature", "Yes",
            "TutorEngine; Figures 4.4 and 4.7; Section 3.6."],
           ["8", "All planned features working", "Yes",
            "Manual test pass in Appendix A: quiz, scoring, bank, tutor and reports."]],
          [1.0, 5.2, 1.8, 9.0], font=8.5, caption="Table 5.1 - Requirements checklist")

    heading(doc, "6. Challenges Faced", 1)
    table(doc,
          ["Challenge", "How it was solved"],
          [["Explaining a wrong answer without a language model.",
            "Each option stores its own misconception and every question links to a concept note; "
            "the engine only assembles the pieces, so the reply is deterministic and offline."],
           ["Keeping the quiz state consistent when the user navigates away.",
            "The selected answer and the index live in QuizSession and the facade; the screen "
            "re-reads them, and a closed session rejects further answers."],
           ["Storing questions of three different types in one text file.",
            "One record type per line, a common header and a type-specific detail tail; the parser "
            "reports the file and line when a field is missing."],
           ["Choosing a fair 'next step' for the dashboard.",
            "Accuracy is computed per topic from the attempt array and the weakest topic with at "
            "least one attempt is suggested."]],
          [7.2, 9.8], font=8.5, caption="Table 6.1 - Main challenges and solutions")

    heading(doc, "7. Conclusion", 1)
    para(doc,
         "StudyMate meets the FOP requirements with a Java backend and a Swing front end: two "
         "inheritance hierarchies, plain arrays with counters, six custom exception types and seven "
         "text files that restore the whole state after a restart. The application covers the "
         "complete study loop, from choosing a topic to reading an explanation, reviewing an "
         "attempt and exporting a summary.")
    para(doc,
         "The AI feature adds practical value without leaving Java: it explains the misconception "
         "behind a wrong option, quotes the note to revise and reports its confidence. In future "
         "work the explanation could be generated by a language model, the question types could "
         "grow to code tracing, and a lecturer dashboard could aggregate class accuracy per "
         "question.")

    heading(doc, "8. Individual Contribution", 1)
    table(doc,
          ["Member name", "Matric No.", "Tasks / classes completed"],
          [["Chen Hongliang", "25007586",
            "Domain model (User, Student, Lecturer, Question family), quiz facade and scoring, "
            "integration, final testing."],
           ["Tang Jizhi", "25007562",
            "Swing screens (dashboard, practice, bank, tutor, progress), AI explanation engine, "
            "text persistence, screenshots and report."]],
          [4.4, 3.6, 9.0], font=8.5, caption="Table 8.1 - Individual contribution")

    heading(doc, "9. References", 1)
    refs = [
        "Oracle. (2024). Java Platform, Standard Edition 17 API Specification. "
        "https://docs.oracle.com/en/java/javase/17/docs/api/",
        "Oracle. (2024). Creating a GUI With Swing: The Swing Tutorial. "
        "https://docs.oracle.com/javase/tutorial/uiswing/",
        "Deitel, P., & Deitel, H. (2019). Java How to Program, Early Objects (11th ed.). Pearson.",
        "Fowler, M. (2003). UML Distilled: A Brief Guide to the Standard Object Modeling Language "
        "(3rd ed.). Addison-Wesley.",
        "Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). Design Patterns: Elements of "
        "Reusable Object-Oriented Software. Addison-Wesley.",
        "Pressman, R. S., & Maxim, B. R. (2020). Software Engineering: A Practitioner's Approach "
        "(9th ed.). McGraw-Hill.",
        "Universiti Malaya. (2024). Fundamentals of Programming (WIX1002) course portal. "
        "https://spectrum.um.edu.my",
        "Universiti Malaya. (2024). Faculty of Computer Science and Information Technology. "
        "https://fsktm.um.edu.my",
    ]
    for index, text in enumerate(refs, start=1):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(1.0)
        p.paragraph_format.first_line_indent = Cm(-1.0)
        p.paragraph_format.space_after = Pt(4)
        run = p.add_run("[%d]  %s" % (index, text))
        run.font.size = Pt(9.5)

    doc.add_page_break()
    heading(doc, "Appendix A - Run Guide and Test Pass", 1)
    para(doc, "The project is a plain Java 17 project with no external libraries. The submitted "
              "archive contains the sources, the data files and the run scripts.")
    code_block(doc,
               "1. Install JDK 17 or newer and add java/javac to PATH.\n"
               "2. Double-click run.bat (compiles on first run, then opens the GUI).\n"
               "3. Optional: run.bat --reset reloads the demo question bank.\n"
               "4. Command line equivalent:\n"
               "   javac -encoding UTF-8 -d build\\classes @build\\sources.txt\n"
               "   java -cp build\\classes tutor.ui.Application data")
    para(doc, "Demo accounts and data")
    table(doc,
          ["Item", "Value"],
          [["Students", "S2024001 Aina Sofea, S2024002 Daniel Tan, S2024003 Nurul Izzah, "
                        "S2024004 Arjun Nair, S2024005 Mei Ling Tan"],
           ["Lecturers", "E4410 Dr. Farah binti Osman, E4411 Mr. Lim Chee Keong"],
           ["Topics", "T01 Java Basics, T02 Loops and Arrays, T03 Object-Oriented Java, T04 "
                      "Exceptions and File I/O"],
           ["Bank", "24 questions (14 multiple choice, 5 true/false, 5 short answer), 11 concept "
                    "notes, 6 seeded attempts"]],
          [3.6, 13.4], font=8.5, caption="Table A.1 - Demo data set")
    para(doc, "Manual test pass performed on the final build:")
    table(doc,
          ["Action", "Expected result", "Actual"],
          [["Open the app on an empty data folder",
            "Demo bank seeded; dashboard shows 3 attempts for Aina.", "Pass"],
           ["Start a 15-question quiz in T04",
            "NotEnoughQuestionsException dialog (only 6 available).", "Pass"],
           ["Submit an answer twice",
            "InvalidInputException: already answered.", "Pass"],
           ["Submit an empty answer",
            "InvalidInputException: choose an answer first.", "Pass"],
           ["Finish before answering everything",
            "InvalidInputException: answer all questions.", "Pass"],
           ["Answer Q001 with A",
            "Feedback explains why var is wrong and quotes the note.", "Pass"],
           ["Finish a five-question quiz",
            "Attempt saved, score shown, dashboard and progress refresh.", "Pass"],
           ["Open the same attempt again", "AttemptClosedException on a second submit.", "Pass"],
           ["Ask \"explain Q014\"", "Explanation at 93% confidence.", "Pass"],
           ["Add a question as a student",
            "PermissionDeniedException.", "Pass"],
           ["Add a question as a lecturer", "Question saved to questions.txt and visible in the "
            "bank.", "Pass"],
           ["Close and reopen the program",
            "\"System started: loaded ...\" line; attempts still present.", "Pass"],
           ["Export study-summary.txt", "File created with totals, mastery and history.", "Pass"]],
          [6.4, 8.6, 2.0], font=8.5, caption="Table A.2 - Manual test pass")

    doc.add_page_break()
    heading(doc, "Appendix B - Video Presentation Plan (5-7 minutes)", 1)
    para(doc, "The video must explain the work and show the program running. This plan fits the "
              "required sections into 5-7 minutes.")
    table(doc,
          ["Time", "Content"],
          [["0:00-0:40", "Introduction: Team SGDW, Track 1 Student Learning & Education, the "
                         "problem of answer sheets that do not explain mistakes."],
           ["0:40-2:10", "Code walkthrough: the User and Question hierarchies and the overridden "
                          "isCorrect/misconceptionFor methods, the arrays and counters in "
                          "TutorData, the six exceptions and the text-file load/save."],
           ["2:10-3:20", "Implementation: quiz rules, scoring in finish(), the explanation engine "
                          "and how the Swing screens call TutorFacade."],
           ["3:20-4:40", "Live demonstration: start a five-question quiz, answer one question "
                          "wrongly and show the explanation, finish the quiz and show the "
                          "summary."],
           ["4:40-5:30", "Results: attempts.txt and activity.txt after the quiz, export "
                          "study-summary.txt, then close and reopen the program to show the "
                          "reload."],
           ["5:30-6:20", "Error handling on purpose: 15-question request, empty answer, double "
                          "submit, student adding a question."],
           ["6:20-6:50", "Contribution: each member explains the classes and screens they built, "
                          "then a short conclusion."]],
          [2.4, 14.6], font=8.5, caption="Table B.1 - Video plan")


def build():
    doc = setup()
    cover(doc)
    doc.add_page_break()
    toc_page(doc)
    doc.add_page_break()
    body(doc)
    doc.save(OUT)
    print("saved", OUT)


if __name__ == "__main__":
    build()
