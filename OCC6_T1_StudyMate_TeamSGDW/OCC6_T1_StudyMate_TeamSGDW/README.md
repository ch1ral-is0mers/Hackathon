# StudyMate - Smart Quiz & Study Tutor (FOP Track 1)

A desktop study tutor for **Track 1: Student Learning & Education**.
Students practise Java questions by topic, get an **AI explanation for every wrong
answer**, and track mastery per topic. Lecturers maintain the question bank.

* Backend: **Java 17** (no libraries, no Collections Framework)
* Frontend: **Java Swing** (the GUI calls one backend facade)
* Storage: **plain .txt files** in `data/`

---

## 快速开始

1. 安装 JDK 17 或更新版本，把 `java` / `javac` 加入 PATH。
2. 双击 **`run.bat`**（第一次会自动编译），打开 StudyMate 窗口。
3. 重置演示数据：`run.bat --reset`，或删除 `data` 文件夹后重新运行。
4. 重新生成报告截图：双击 **`screenshots.bat`**。

---

## 1. Run it

| Action | Command |
|---|---|
| Compile | `build.bat` |
| Start | `run.bat` |
| Reset demo data | `run.bat --reset` |
| Screenshots | `screenshots.bat` |

From an IDE: open the project folder, mark `src` as the source root, main class
`tutor.ui.Application`, program arguments `data`, JDK 17.

By hand:

```bat
javac -encoding UTF-8 -d build\classes @build\sources.txt
java -cp build\classes tutor.ui.Application data
```

## 2. Folder map

```
StudyTutor\
  src\tutor\
    model\      User/Student/Lecturer, Question + 3 subclasses, Topic,
                KnowledgeNote, QuizAttempt, Difficulty
    exception\  LearningException + 6 custom exceptions
    data\       TutorData (arrays + counters), TextStore, SeedData
    service\    TutorFacade, QuizSession, AnswerResult, stats
    ai\         TutorEngine (explanations + note retrieval), TutorReply
    ui\         Swing screens, dialogs, Application
    tools\      ScreenshotTool
  data\         students, lecturers, topics, questions, notes, attempts, activity
  docs\         report (.docx/.pdf), screenshots, figures
  tools\        make_diagrams.py, make_report.py
```

## 3. Using the app

* **Student view**: Dashboard -> Practice (choose topic, difficulty, 5-15 questions) ->
  answer -> the tutor explains a wrong answer immediately -> finish -> summary.
* **Lecturer view**: the Question bank shows an **Add question** button; questions
  are saved to `questions.txt` straight away.
* **AI tutor**: ask concept questions ("What does the final keyword do?"), type
  `explain Q014`, or press **Explain my last attempt** to review every mistake.
* **Progress**: attempt history, mastery bars, and `study-summary.txt` export.

Demo accounts: students S2024001-S2024005, lecturers E4410/E4411.

Try the error handling:

* Start a 15-question quiz in *Exceptions and File I/O* (only 6 exist) ->
  `NotEnoughQuestionsException`.
* In Lecturer view, switch to Student view and try to add a question ->
  `PermissionDeniedException` (blocked in the backend as well).
* Submit twice or finish early -> `InvalidInputException` / `AttemptClosedException`.

## 4. Data files

One record per line, `|` between fields, `#` starts a comment. Do not put `|` or
`;` inside a record; the loader reports the file and line of a bad record.

| File | Format |
|---|---|
| students.txt | `STUDENT\|matric\|name\|email\|programme\|year` |
| lecturers.txt | `LECTURER\|id\|name\|email\|department\|office` |
| topics.txt | `TOPIC\|id\|name\|description` |
| questions.txt | `QUESTION\|type\|id\|topicId\|difficulty\|prompt\|conceptId\|explanation\|detail` |
| notes.txt | `NOTE\|id\|topicId\|title\|keywords\|body` |
| attempts.txt | `ATTEMPT\|id\|matric\|topicId\|date\|time\|correct\|total\|answers` |
| activity.txt | `LOG\|timestamp\|message` |

## 5. Report material

* Report: `docs\FOP_Project_Report_StudyMate.docx` (and `.pdf`).
* Screenshots: `screenshots.bat` -> `docs\screenshots`.
* UML diagrams: `python tools\make_diagrams.py` -> `docs\figures`.
* Rebuild the report: `python tools\make_report.py`, then update the page numbers
  in `tools\toc_pages.json` from the generated PDF if the text changed.

## 6. Submission checklist

1. Fill the video link on the cover (group OCC6, Team SGGW, lecturer Nurul Binti Japar are already filled in).
2. Record the 5-7 minute video following Appendix B of the report.
3. Submit the archive as `OCC6_T1_StudyMate_TeamSGGW.zip`.
4. Submit the archive and the report (.docx or .pdf).

## 7. Troubleshooting

| Symptom | Fix |
|---|---|
| `javac` not found | Install JDK 17+ and add `bin` to PATH. |
| Window does not open | Run `build.bat` and check the messages. |
| "Missing data file" | Delete `data\` and run `run.bat` to reseed. |
