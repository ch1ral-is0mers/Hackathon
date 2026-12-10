"""Builds the FOP project report (.docx) for CampusCare, Track 2."""
import json
import os

from docx import Document
from docx.enum.section import WD_ORIENT
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_TAB_ALIGNMENT, WD_TAB_LEADER
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOTS = os.path.join(ROOT, "docs", "screenshots")
FIGS = os.path.join(ROOT, "docs", "figures")
OUT = os.path.join(ROOT, "docs", "FOP_Project_Report_CampusCare.docx")
PAGE_MAP = os.path.join(ROOT, "tools", "toc_pages.json")

NAVY = RGBColor(0x1F, 0x38, 0x64)
BLUE = RGBColor(0x2F, 0x55, 0x97)
GREY = RGBColor(0x59, 0x59, 0x59)
BODY = "Calibri"


# ---------------------------------------------------------------------------
# low level helpers
# ---------------------------------------------------------------------------
def set_cell_bg(cell, hex_color):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hex_color)
    tc_pr.append(shd)


def set_cell_margins(cell, top=60, bottom=60, left=100, right=100):
    tc_pr = cell._tc.get_or_add_tcPr()
    mar = OxmlElement("w:tcMar")
    for tag, value in (("top", top), ("bottom", bottom), ("start", left), ("end", right)):
        node = OxmlElement("w:" + tag)
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")
        mar.append(node)
    tc_pr.append(mar)


def set_table_borders(table, color="C9D3E0", size=6):
    tbl = table._tbl
    tbl_pr = tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        element = OxmlElement("w:" + edge)
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), str(size))
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), color)
        borders.append(element)
    tbl_pr.append(borders)


def repeat_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    header = OxmlElement("w:tblHeader")
    header.set(qn("w:val"), "true")
    tr_pr.append(header)


def no_split(row):
    tr_pr = row._tr.get_or_add_trPr()
    cant = OxmlElement("w:cantSplit")
    cant.set(qn("w:val"), "true")
    tr_pr.append(cant)


def cell_text(cell, text, bold=False, size=9, color=None, align=WD_ALIGN_PARAGRAPH.LEFT):
    cell.text = ""
    paragraph = cell.paragraphs[0]
    paragraph.alignment = align
    paragraph.paragraph_format.space_after = Pt(0)
    paragraph.paragraph_format.space_before = Pt(0)
    run = paragraph.add_run(text)
    run.bold = bold
    run.font.size = Pt(size)
    run.font.name = BODY
    if color is not None:
        run.font.color.rgb = color
    set_cell_margins(cell)


def table(doc, headers, rows, widths, caption=None, font=9, header_fill="1F3864"):
    if caption:
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(3)
        run = p.add_run(caption)
        run.bold = True
        run.font.size = Pt(9)
        run.font.color.rgb = BLUE
    t = doc.add_table(rows=1, cols=len(headers))
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    t.autofit = False
    set_table_borders(t)
    for i, head in enumerate(headers):
        cell = t.rows[0].cells[i]
        set_cell_bg(cell, header_fill)
        cell_text(cell, head, bold=True, size=font, color=RGBColor(0xFF, 0xFF, 0xFF))
    repeat_header(t.rows[0])
    for r_index, row in enumerate(rows):
        cells = t.add_row().cells
        no_split(t.rows[-1])
        for i, value in enumerate(row):
            cell_text(cells[i], str(value), size=font)
            if r_index % 2 == 1:
                set_cell_bg(cells[i], "F3F6FB")
    total = sum(widths)
    scale = 16.4 / total if total else 1.0
    for row in t.rows:
        for i, width in enumerate(widths):
            row.cells[i].width = Cm(width * scale)
    doc.add_paragraph().paragraph_format.space_after = Pt(2)
    return t


def caption(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(10)
    run = p.add_run(text)
    run.italic = True
    run.font.size = Pt(9)
    run.font.color.rgb = GREY


def figure(doc, path, text, width_in=6.2):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(2)
    p.add_run().add_picture(path, width=Inches(width_in))
    caption(doc, text)


def code_block(doc, text):
    t = doc.add_table(rows=1, cols=1)
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    set_table_borders(t, color="DDE4EE", size=4)
    cell = t.rows[0].cells[0]
    set_cell_bg(cell, "F7F9FC")
    set_cell_margins(cell, top=100, bottom=100, left=140, right=120)
    cell.width = Cm(16.6)
    first = True
    for line in text.split("\n"):
        paragraph = cell.paragraphs[0] if first else cell.add_paragraph()
        first = False
        paragraph.paragraph_format.space_after = Pt(0)
        paragraph.paragraph_format.space_before = Pt(0)
        paragraph.paragraph_format.line_spacing = 1.0
        run = paragraph.add_run(line if line else " ")
        run.font.name = "Consolas"
        run.font.size = Pt(8)
        run.font.color.rgb = RGBColor(0x22, 0x33, 0x44)
    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(2)


def para(doc, text, size=10.5, space_after=6, italic=False, bold=False, align=None):
    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = 1.15
    if align is not None:
        p.alignment = align
    run = p.add_run(text)
    run.font.size = Pt(size)
    run.italic = italic
    run.bold = bold
    return p


def bullet(doc, text, bold_lead=None):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.space_after = Pt(3)
    p.paragraph_format.line_spacing = 1.1
    if bold_lead:
        run = p.add_run(bold_lead)
        run.bold = True
        run.font.size = Pt(10.5)
    run = p.add_run(text)
    run.font.size = Pt(10.5)
    return p


def numbered(doc, text):
    p = doc.add_paragraph(style="List Number")
    p.paragraph_format.space_after = Pt(3)
    p.paragraph_format.line_spacing = 1.1
    run = p.add_run(text)
    run.font.size = Pt(10.5)
    return p


def heading(doc, text, level=1):
    h = doc.add_heading(text, level=level)
    h.paragraph_format.keep_with_next = True
    for run in h.runs:
        run.font.name = BODY
        run.font.color.rgb = NAVY if level == 1 else BLUE
        run.font.size = Pt(15 if level == 1 else 12.5)
    if level == 1:
        h.paragraph_format.space_before = Pt(16)
        h.paragraph_format.space_after = Pt(8)
    else:
        h.paragraph_format.space_before = Pt(12)
        h.paragraph_format.space_after = Pt(5)
    return h


def add_page_number(paragraph):
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.append(begin)
    run._r.append(instr)
    run._r.append(end)


def add_toc(doc):
    p = doc.add_paragraph()
    run = p.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = ' TOC \\o "1-2" \\h \\z \\u '
    separate = OxmlElement("w:fldChar")
    separate.set(qn("w:fldCharType"), "separate")
    placeholder = OxmlElement("w:t")
    placeholder.text = "Right-click here and choose Update Field to build the table of contents."
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.append(begin)
    run._r.append(instr)
    run._r.append(separate)
    run._r.append(placeholder)
    run._r.append(end)


def enable_field_update(doc):
    settings = doc.settings.element
    update = OxmlElement("w:updateFields")
    update.set(qn("w:val"), "true")
    settings.append(update)


# ---------------------------------------------------------------------------
# document setup
# ---------------------------------------------------------------------------
def build():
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

    for name in ("List Bullet", "List Number"):
        style = doc.styles[name]
        style.font.name = BODY
        style.font.size = Pt(10.5)

    footer = section.footer.paragraphs[0]
    footer.text = ""
    footer.paragraph_format.tab_stops.add_tab_stop(Cm(16.6), 2)
    left = footer.add_run("FOP WIX1002  |  CampusCare: Campus Services Assistant")
    left.font.size = Pt(8)
    left.font.color.rgb = GREY
    footer.add_run("\t")
    add_page_number(footer)
    for run in footer.runs:
        run.font.size = Pt(8)
        run.font.color.rgb = GREY

    cover(doc)
    doc.add_page_break()
    toc_page(doc)
    doc.add_page_break()

    body(doc)
    appendices(doc)

    doc.save(OUT)
    print("saved", OUT)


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
    run = p.add_run("CampusCare: A Campus Services Assistant for Universiti Malaya")
    run.italic = True
    run.font.size = Pt(15)
    doc.add_paragraph()

    info = [
        ("Track", "2 - Campus Life & Student Services"),
        ("Group name / number", "[Group Name] / [Group No.]"),
        ("Lecturer", "[Lecturer Name]"),
        ("Backend", "Java (Java 17)"),
        ("Frontend tool", "Java Swing"),
        ("Submission date", "[DD/MM/YYYY]"),
        ("Video link", "[Paste unlisted video link here]"),
    ]
    t = doc.add_table(rows=0, cols=2)
    for label, value in info:
        cells = t.add_row().cells
        cells[0].width = Cm(5.0)
        cells[1].width = Cm(11.0)
        cell_text(cells[0], label, bold=True, size=10.5)
        cell_text(cells[1], value, size=10.5)
    doc.add_paragraph()

    p = doc.add_paragraph()
    run = p.add_run("Group Members")
    run.bold = True
    run.font.size = Pt(11)
    p.paragraph_format.space_before = Pt(6)

    headers = ["No.", "Full Name", "Matric No.", "Role"]
    rows = [
        ["1", "[Member 1 name]", "[Matric No.]", "Leader"],
        ["2", "[Member 2 name]", "[Matric No.]", "Member"],
        ["3", "[Member 3 name]", "[Matric No.]", "Member"],
        ["4", "[Member 4 name]", "[Matric No.]", "Member"],
    ]
    table(doc, headers, rows, [1.4, 7.6, 4.4, 3.4], font=10)


TOC_ENTRIES = [
    (1, "1. Introduction"),
    (2, "1.1 Project Overview"),
    (2, "1.2 Objectives"),
    (2, "1.3 Scope and User Roles"),
    (1, "2. System Design"),
    (2, "2.1 Class Diagram"),
    (2, "2.2 Class Descriptions"),
    (2, "2.3 Inheritance and Polymorphism"),
    (2, "2.4 Data Files"),
    (1, "3. Implementation Details"),
    (2, "3.1 Use of Arrays (No Collections)"),
    (2, "3.2 Key Methods and Business Rules"),
    (2, "3.3 Custom Exception Handling"),
    (2, "3.4 File Input and Output"),
    (2, "3.5 Frontend and Connection to the Backend"),
    (2, "3.6 AI Feature"),
    (1, "4. Screenshots of Output"),
    (1, "5. Requirements Checklist"),
    (1, "6. Challenges Faced"),
    (1, "7. Conclusion"),
    (1, "8. Individual Contribution"),
    (1, "9. References"),
    (1, "Appendix A - Run Guide and Test Pass"),
    (1, "Appendix B - Video Presentation Plan (5-7 minutes)"),
]


def toc_page(doc):
    pages = {}
    if os.path.exists(PAGE_MAP):
        with open(PAGE_MAP, encoding="utf-8") as handle:
            pages = json.load(handle)

    p = doc.add_paragraph()
    run = p.add_run("Table of Contents")
    run.bold = True
    run.font.size = Pt(16)
    run.font.color.rgb = NAVY
    p.paragraph_format.space_after = Pt(12)

    for level, text in TOC_ENTRIES:
        entry = doc.add_paragraph()
        fmt = entry.paragraph_format
        fmt.tab_stops.add_tab_stop(Cm(16.4), WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS)
        fmt.space_after = Pt(1 if level == 2 else 3)
        if level == 1:
            fmt.space_before = Pt(7)
        else:
            fmt.left_indent = Cm(0.8)
        label = entry.add_run(text)
        label.bold = level == 1
        label.font.size = Pt(10.5)
        if level == 1:
            label.font.color.rgb = NAVY
        entry.add_run("\t")
        number = entry.add_run(str(pages.get(text, "0")))
        number.font.size = Pt(10.5)
        number.bold = level == 1


# ---------------------------------------------------------------------------
# report body
# ---------------------------------------------------------------------------
def body(doc):
    heading(doc, "1. Introduction", 1)

    heading(doc, "1.1 Project Overview", 2)
    para(doc,
         "Campus life at Universiti Malaya is spread across many counters. Students queue at the "
         "library to add printing credit, walk to the residential college office to report a leaking "
         "tap, e-mail the sports centre to book a court and visit the ICT help desk when the Wi-Fi "
         "fails. Each service keeps its own record, requests raised by phone or messaging apps are "
         "easily lost, and a student has no single place to see what happened to a report.")
    para(doc,
         "CampusCare is a desktop application that brings these services together. A student can "
         "raise a maintenance report, send a print job to the campus printing counter or book a "
         "facility in one window, follow every request from Pending to Completed, and ask an "
         "assistant where to go for help. Service staff see a queue ordered by urgency, can advance "
         "a request, and can export a summary of fees and printing quota.")
    para(doc,
         "The project was built for the Fundamentals of Programming course under Track 2, Campus "
         "Life and Student Services. The backend is written entirely in Java 17: plain arrays with "
         "counters instead of collections, an abstract class hierarchy with overridden methods, "
         "custom exceptions and plain-text persistence. The front end is a Java Swing graphical "
         "interface that calls one backend facade for every operation, so no business rule lives in "
         "the GUI. The AI feature is a retrieval-based campus services assistant that answers "
         "questions from a knowledge base stored in knowledge.txt and reports its confidence, the "
         "keywords that matched and the service the student should open.")

    heading(doc, "1.2 Objectives", 2)
    for text in (
        "Provide one entry point where students can raise, track and cancel campus service requests "
        "(maintenance, printing and facility booking).",
        "Enforce the campus rules in the Java backend: a 300-page print quota, 60-page and 20-copy "
        "job limits, 08:00-22:00 booking slots, clash detection, two bookings per day, and the "
        "Pending -> In progress -> Completed workflow.",
        "Offer an offline AI assistant that answers common campus services questions, shows how "
        "confident it is and points the student to the right service.",
        "Store every table in human-readable text files and restore the complete state when the "
        "program restarts.",
        "Give service staff a prioritised queue, fee and quota reports, and a one-click text "
        "summary export.",
    ):
        numbered(doc, text)

    heading(doc, "1.3 Scope and User Roles", 2)
    para(doc,
         "CampusCare has two roles. The role switch in the header changes what the interface allows; "
         "the same rule is enforced again in the backend, so a user cannot bypass the interface.")
    table(doc,
          ["Role", "Who", "Can do"],
          [["Student",
            "Any registered student (demo accounts S10234-S10238)",
            "Search the service catalogue, raise maintenance / print / booking requests, cancel own "
            "pending requests, view own print quota, ask the assistant."],
           ["Service staff",
            "Front-desk staff (demo accounts E4410, E4411)",
            "See every request, advance status, read the reports and export summary.txt."]],
          [2.6, 6.4, 8.2], caption="Table 1.1 - User roles and permissions")
    para(doc, "The system enforces the following business rules. The right column names the code "
              "that applies each rule.")
    table(doc,
          ["#", "Business rule", "Enforced in"],
          [["BR1", "A request can only be raised for a registered student.",
            "CampusFacade.createMaintenance / createPrint / createBooking"],
           ["BR2", "Each student has 300 print pages per semester; a job that needs more is "
                   "rejected, and pages are refunded when a pending print job is cancelled.",
            "CampusFacade.createPrint, cancel; Student.chargePrintPages"],
           ["BR3", "A print job allows 1-60 pages per copy and 1-20 copies, at RM0.05 per mono page "
                   "or RM0.20 per colour page.",
            "PrintJobRequest.computeFee, CampusFacade.MAX_PAGES_PER_JOB"],
           ["BR4", "Facility bookings run 08:00-22:00 in 1-4 hour slots, at most 60 days ahead, at "
                   "most two per student per day; overlapping slots are rejected.",
            "CampusFacade.createBooking; FacilityBookingRequest.overlaps"],
           ["BR5", "Maintenance priority follows the category: water and electrical are HIGH, "
                   "network and furniture MEDIUM, cleaning LOW.",
            "MaintenanceCategory.priority; MaintenanceRequest.defaultPriority"],
           ["BR6", "Status only moves forward Pending -> In progress -> Completed, and only pending "
                   "requests can be cancelled.",
            "CampusFacade.advance, cancel"],
           ["BR7", "Only service staff can advance a request; only students can create one.",
            "CampusFacade.advance; AppShell role switch"],
           ["BR8", "A note may not contain '|' or a line break, because that would corrupt the text "
                   "file.",
            "CampusFacade.requireText"]],
          [1.3, 9.3, 6.6], caption="Table 1.2 - Business rules and where they are enforced")

    heading(doc, "2. System Design", 1)

    heading(doc, "2.1 Class Diagram", 2)
    para(doc,
         "The system is made of domain classes (the nouns of campus life), a persistence layer and "
         "the Swing front end. Figure 2.1 shows the domain hierarchy. User is the parent of Student "
         "and ServiceStaff; ServiceRequest is the abstract parent of the three request types; "
         "CampusService is the parent of FacilityService and SupportService.")
    figure(doc, os.path.join(FIGS, "class_diagram_domain.png"),
           "Figure 2.1 - Domain class diagram: two abstract hierarchies and their subclasses",
           width_in=6.5)
    para(doc,
         "Figure 2.2 shows the backend classes that hold the data arrays, read and write the text "
         "files, enforce the rules and run the assistant. The GUI depends only on CampusFacade.")
    figure(doc, os.path.join(FIGS, "class_diagram_backend.png"),
           "Figure 2.2 - Backend classes: facade, array store, text persistence and assistant",
           width_in=6.5)

    heading(doc, "2.2 Class Descriptions", 2)
    table(doc,
          ["Class", "Type", "Purpose / responsibility"],
          [["User", "Abstract class", "Shared identity (id, full name, e-mail) and two abstract "
                                      "behaviours, roleLabel() and canProcessRequests()."],
           ["Student", "Subclass of User", "Adds programme, year and print pages used; charges and "
                                          "refunds the quota."],
           ["ServiceStaff", "Subclass of User", "Front-desk identity (department, counter); may "
                                               "process requests."],
           ["CampusService", "Abstract class", "Catalogue entry with location, hours and the "
                                              "abstract methods serviceKind(), requiresBooking() "
                                              "and availabilityLine()."],
           ["FacilityService", "Subclass of CampusService", "Bookable venue with capacity and "
                                                           "hourly rate."],
           ["SupportService", "Subclass of CampusService", "Walk-in or appointment desk with a "
                                                          "response time."],
           ["ServiceRequest", "Abstract class", "Shared request data and the abstract methods "
                                               "computeFee(), defaultPriority(), detailRecord() "
                                               "and detailLines()."],
           ["MaintenanceRequest", "Subclass of ServiceRequest", "Defect report with category and "
                                                               "location; free of charge."],
           ["PrintJobRequest", "Subclass of ServiceRequest", "Pages, copies and colour flag; "
                                                            "computes the printing fee."],
           ["FacilityBookingRequest", "Subclass of ServiceRequest", "Venue, date and time slot; "
                                                                   "detects overlaps."],
           ["KnowledgeEntry", "Entity", "One FAQ: keyword array, question, answer and target "
                                       "service."],
           ["CampusData", "Repository", "Every table as a plain array plus a counter; add, find, "
                                       "remove and queue ordering."],
           ["TextStore", "Persistence", "Loads and saves the six text files, validates every line "
                                       "and writes through a temporary file."],
           ["CampusFacade", "Service layer", "The only API the GUI sees; rules, logging and saving."],
           ["AssistantEngine", "AI", "Tokenises a question, scores the knowledge base and applies "
                                    "the confidence threshold."],
           ["AssistantAnswer", "Value object", "Answer text, confidence, matched keywords, "
                                              "suggested service and fallback flag."]],
          [3.3, 3.6, 9.9], font=8.5,
          caption="Table 2.1 - Class descriptions")

    heading(doc, "2.3 Inheritance and Polymorphism", 2)
    para(doc,
         "User is an abstract class. Student and ServiceStaff inherit userId, fullName and email, "
         "and override roleLabel() and canProcessRequests(). The GUI header and the permission check "
         "therefore ask the object itself instead of checking a role string: "
         "staff.canProcessRequests() returns true only for ServiceStaff.")
    para(doc,
         "The request hierarchy is the main example of polymorphism. ServiceRequest declares "
         "computeFee(), defaultPriority(), serviceLabel(), detailRecord() and detailLines(), and "
         "each subclass supplies its own version. The facade never decides the fee with a chain of "
         "if statements; it simply calls the method on the parent type:")
    code_block(doc,
               "ServiceRequest request = data.findRequest(\"R-1002\");\n"
               "double fee = request.computeFee();          // PrintJobRequest's override runs\n"
               "Priority p = request.defaultPriority();     // MEDIUM above 40 pages\n"
               "String line = request.record();             // type specific detail fields")
    para(doc,
         "MaintenanceRequest returns 0 and takes the priority from its category; PrintJobRequest "
         "multiplies pages by copies by the mono or colour rate; FacilityBookingRequest multiplies "
         "hours by the rate captured when the booking was made. Adding a new request type means one "
         "new subclass and one line in ServiceRequest.parse, and every screen keeps working because "
         "it only uses the parent methods.")
    para(doc,
         "CampusService follows the same pattern. requiresBooking() is true for FacilityService and "
         "false for SupportService, so the booking form and the assistant can filter the catalogue "
         "without knowing concrete classes. The only instanceof tests are the two places that need "
         "subclass fields: the booking clash scan, which needs the facility id and hour range, and "
         "the fee report, which groups rows by type.")

    heading(doc, "2.4 Data Files", 2)
    para(doc,
         "All state lives in six pipe-delimited text files in the data folder. The first column is a "
         "record type, which makes the files self-documenting and lets the loader reject a line that "
         "does not belong to that file.")
    table(doc,
          ["File", "Format", "Example line"],
          [["students.txt", "STUDENT|matric|name|email|programme|year|quota|pagesUsed",
            "STUDENT|S10234|Ahmad Fariz bin Ismail|ahmad.fariz@siswa.um.edu.my|Computer Science|2|"
            "300|48"],
           ["staff.txt", "STAFF|id|name|email|department|counter",
            "STAFF|E4410|Nurul Aina binti Hassan|aina.hassan@um.edu.my|Facilities Management|"
            "Counter 2"],
           ["services.txt", "SERVICE|kind|id|name|department|location|hours|field1|field2",
            "SERVICE|FACILITY|FAC_DTC|Dewan Tunku Canselor|Facilities Management|Main Campus, Kuala "
            "Lumpur|Mon-Fri 08:00-22:00|1200|15.00"],
           ["requests.txt", "REQUEST|type|id|matric|status|priority|date|time|fee|note|detail...",
            "REQUEST|PRINT|R-1002|S10235|IN_PROGRESS|LOW|2026-12-10|08:40|1.20|Lecture notes for "
            "week 9, double sided if possible.|12|2|NO"],
           ["knowledge.txt", "FAQ|id|keywords|question|answer|serviceId",
            "FAQ|FAQ01|print, printing, photocopy, printer, quota, pages|How many pages can I print "
            "each semester?|Every student gets 300 pages...|SVC_PRINT"],
           ["activity.txt", "LOG|timestamp|message",
            "LOG|2026-12-10 09:12|R-1003 booking for Discussion Room 12 on 2026-12-11 created by "
            "S10234"]],
          [2.9, 5.6, 8.3], font=8,
          caption="Table 2.2 - Text tables, formats and example records")
    para(doc,
         "The loader checks the field count of every line and wraps a bad record in a "
         "DataFileException that names the file and the line number, so a broken file stops the "
         "program with a useful message instead of silently losing data. Saving writes the new "
         "content to a .tmp file and then replaces the old file with a move, so a crash during a "
         "save cannot leave a half-written table. A summary.txt file is added when the staff export "
         "the report.")

    heading(doc, "3. Implementation Details", 1)

    heading(doc, "3.1 Use of Arrays (No Collections)", 2)
    para(doc,
         "Every table in CampusData is a plain array plus an int counter that records how many slots "
         "are in use. There is no ArrayList, HashMap or any other java.util collection anywhere in "
         "the project. When an array is full, it is copied into an array twice the size:")
    code_block(doc,
               "private Student[] students = new Student[4];\n"
               "private int studentCount;\n\n"
               "public void addStudent(Student student) {\n"
               "    if (studentCount == students.length) {\n"
               "        Student[] bigger = new Student[students.length * 2];\n"
               "        for (int i = 0; i < students.length; i++) {\n"
               "            bigger[i] = students[i];\n"
               "        }\n"
               "        students = bigger;\n"
               "    }\n"
               "    students[studentCount] = student;\n"
               "    studentCount++;\n"
               "}")
    para(doc,
         "Lookup is a loop from 0 to count, removal shifts the following elements one slot to the "
         "left and clears the last slot, and the staff queue is ordered with an insertion sort on a "
         "copied array (CampusData.queueOrder). The GUI never receives the internal arrays: methods "
         "such as allStudents(), allRequests() and queueOrder() return a fresh copy, so a screen "
         "cannot change the database behind the facade's back. The same rule was applied to the "
         "table model: ArrayTableModel stores a String[][] built from the backend arrays.")

    heading(doc, "3.2 Key Methods and Business Rules", 2)
    table(doc,
          ["Method", "What it does / which rule it enforces"],
          [["CampusFacade.createPrint",
            "Checks 1-60 pages and 1-20 copies, compares the total with the remaining quota, "
            "charges the student, builds the request and saves (BR2, BR3)."],
           ["CampusFacade.createBooking",
            "Resolves the facility, validates the date window, 08:00-22:00 hours, 1-4 hour "
            "duration, the two-per-day limit and every existing booking for an overlap (BR4)."],
           ["CampusFacade.advance",
            "Rejects non-staff, moves Pending to In progress and In progress to Completed, and "
            "records the staff name (BR6, BR7)."],
           ["CampusFacade.cancel",
            "Only the owner and only pending requests; refunds the print pages of a cancelled "
            "print job (BR2, BR6)."],
           ["CampusFacade.ask",
            "Delegates to AssistantEngine, then logs the question and the confidence to "
            "activity.txt."],
           ["CampusData.queueOrder",
            "Copies the request array and insertion sorts it by status, then priority rank, then "
            "age."],
           ["CampusFacade.exportSummary",
            "Writes counts, fees, print quota and the open queue to summary.txt."],
           ["TextStore.save",
            "Serialises all six tables and replaces the old files through temporary files."]],
          [4.6, 12.4], font=8.5, caption="Table 3.1 - Key methods and the rules they enforce")
    para(doc, "The booking clash check is the clearest example of a rule that needs several fields "
              "and must run before anything is written:")
    code_block(doc,
               "for (int i = 0; i < all.length; i++) {\n"
               "    ServiceRequest other = all[i];\n"
               "    if (other instanceof FacilityBookingRequest\n"
               "            && other.getStatus() != Status.CANCELLED) {\n"
               "        FacilityBookingRequest booking = (FacilityBookingRequest) other;\n"
               "        if (booking.overlaps(facility.getServiceId(), date.toString(),\n"
               "                startHour, endHour)) {\n"
               "            throw new BookingConflictException(facility.getServiceId(),\n"
               "                    date.toString(), startHour, facility.getName()\n"
               "                    + \" is already booked on \" + date + \" from \"\n"
               "                    + String.format(\"%02d:00\", booking.getStartHour())\n"
               "                    + \" to \" + String.format(\"%02d:00\", booking.getEndHour())\n"
               "                    + \" (\" + booking.getRequestId() + \").\");\n"
               "        }\n"
               "    }\n"
               "}")

    heading(doc, "3.3 Custom Exception Handling", 2)
    para(doc,
         "Five custom exceptions extend a common CampusException base class, so the GUI can catch "
         "one type and still show a specific message. Each exception carries the data that the "
         "message needs: the quota exception knows the remaining pages and the requested pages, the "
         "booking conflict knows the facility, date and hour.")
    table(doc,
          ["Exception", "When it is thrown", "Where it is caught / handled"],
          [["QuotaExceededException",
            "A print job needs more pages than the student has left (for example 60 requested with "
            "14 left).",
            "CampusFacade.createPrint; caught by RequestsPanel / NewRequestDialog and shown in the "
            "error dialog."],
           ["BookingConflictException",
            "The facility, date and hour range overlap an active booking.",
            "CampusFacade.createBooking; caught by the request form."],
           ["InvalidInputException",
            "Empty field, bad date, out-of-range pages or copies, cancelling a completed request, "
            "a student trying to advance a request.",
            "Every validation method in CampusFacade; caught by each panel action."],
           ["RecordNotFoundException",
            "Unknown request id, facility id or student.",
            "CampusFacade.requireRequest / createBooking; caught by the panels."],
           ["DataFileException",
            "Missing file, malformed line, unwritable data folder.",
            "TextStore.load / save; Application start-up and the Data files screen."],
           ["CampusException", "Base class for all of the above.",
            "Dialogs.error(Component, CampusException) in the UI."]],
          [4.2, 7.0, 5.8], font=8.5,
          caption="Table 3.2 - Custom exceptions and where they are handled")
    para(doc, "Every GUI action follows the same catch pattern, and the dialog prints the concrete "
              "exception class so a marker can see that the custom type was really thrown:")
    code_block(doc,
               "try {\n"
               "    ServiceRequest updated = shell.facade().advance(staffViewer, requestId);\n"
               "    shell.refreshAll();\n"
               "    shell.toast(updated.getRequestId() + \" is now \" + updated.getStatus().label(), true);\n"
               "} catch (CampusException ex) {\n"
               "    Dialogs.error(this, ex);      // shows the message + exception class name\n"
               "}")

    heading(doc, "3.4 File Input and Output", 2)
    para(doc,
         "On start-up CampusFacade.initialize asks TextStore to load the six files. If the data "
         "folder is empty the program seeds a demo campus with five students, two staff members, "
         "eleven services, ten requests and ten FAQs, and saves it. After loading, the facade adds a "
         "log line such as \"System started: loaded 5 students, 11 services, 10 requests from data\" "
         "and saves again, so the activity list itself proves that the state was restored.")
    para(doc,
         "Every mutation calls commit(), which appends an activity line and calls TextStore.save. "
         "The save method builds the text of each table with a StringBuilder, writes it to a "
         "temporary file and then moves it over the target file; the move is attempted as an atomic "
         "move first and falls back to a normal replace. Reading uses Files.readAllLines and splits "
         "the text into a String[] so that no collection object is involved.")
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
         "(Dashboard, Requests, AI assistant, Services, Reports, Data files) held in a CardLayout; a "
         "header shows the page title, the role switch and the date; a status bar reports the result "
         "of the last action. Rounded panels, hand-painted buttons and vector glyphs give the "
         "interface a consistent look without any image files.")
    para(doc,
         "The connection to the backend is deliberately narrow. Panels never touch CampusData or the "
         "text files; they call CampusFacade methods, receive arrays of model objects and render "
         "them. A button press therefore travels through five layers:")
    for text in (
        "The Swing control calls a facade method, for example createBooking(shell.viewer(), ...).",
        "CampusFacade validates the input and enforces the rules, throwing a custom exception when "
        "a rule fails.",
        "On success it creates the model object, adds it to the CampusData arrays and calls "
        "TextStore.save.",
        "It returns the saved object (or the updated state) to the panel.",
        "The panel calls shell.refreshAll(), which rebuilds the tables from fresh array copies and "
        "shows a confirmation in the status bar.",
    ):
        numbered(doc, text)
    para(doc,
         "Because the facade returns models, not strings, the same data drives the table, the "
         "detail card, the reports and the assistant. The role switch changes only what the "
         "interface enables; CampusFacade.advance still refuses a student and createPrint still "
         "refuses a staff member, which is the evidence that the front end is a view and not the "
         "brain of the system.")
    para(doc,
         "The interface was tested on a 150% Windows display. That exposed a scaling problem: HTML "
         "labels measure their wrap width in device pixels, so the first screenshots clipped the "
         "last word of several paragraphs. The fix was to give every wrapped label an explicit body "
         "width and to capture screenshots at the screen's device scale; Figure 4.14 shows the "
         "final result.")

    heading(doc, "3.6 AI Feature", 2)
    para(doc,
         "The AI feature is a retrieval-based assistant that runs entirely inside the Java backend, "
         "so it works offline and needs no API key. The knowledge base is knowledge.txt: ten "
         "question/answer pairs, each with a keyword list and the id of the service it belongs to.")
    for text in (
        "Normalise the question: lower case, punctuation to spaces, split into tokens.",
        "Remove common stop words (how, can, the, my, ...) and fold a trailing plural s, so "
        "\"pages\" matches \"page\".",
        "Score every FAQ: one point per keyword found in the question, plus a small coverage bonus "
        "for a short keyword list.",
        "Confidence = 0.30 + 0.20 x matched + 0.10 x coverage, capped at 0.96. Below 0.50 the "
        "assistant does not guess: it replies with a clarifying question and the closest FAQs.",
    ):
        numbered(doc, text)
    para(doc,
         "A confident answer contains the stored answer, a practical next step computed from the "
         "service catalogue, a confidence badge, the matched keywords and a button that opens the "
         "suggested service. That is what makes the result explainable: the student sees why the "
         "assistant answered and where the answer came from.")
    table(doc,
          ["Question", "Result"],
          [["How many pages can I print this semester?",
            "FAQ01 matched on print + page, 73% confidence, Printing & Reprography suggested."],
           ["Can I book Dewan Tunku Canselor for a club event?",
            "FAQ04 matched on book, dewan, tunku, canselor, event, club, 96% confidence, DTC "
            "suggested."],
           ["Who won the football match yesterday?",
            "No keyword match, 25% confidence, clarifying question listing the supported topics."]],
          [7.0, 10.0], font=8.5, caption="Table 3.3 - Example assistant inputs and outputs")
    para(doc,
         "The limitation is that the matcher is lexical: a question that uses completely different "
         "words from the knowledge base falls back to the clarifying reply. A natural next step is "
         "to replace the keyword score with sentence embeddings, or to call a hosted language model "
         "through the Java HTTP client while keeping the same AssistantAnswer contract.")

    heading(doc, "4. Screenshots of Output", 1)
    para(doc,
         "All screenshots were captured from the running application with the demo data set: five "
         "students, two staff members, eleven services, ten requests and ten FAQs. The dashboard "
         "gives an overview of the queue, today's bookings, recent activity and printing quota.")
    figure(doc, os.path.join(SHOTS, "01_dashboard.png"),
           "Figure 4.1 - Dashboard in Student view: KPI cards, priority queue, bookings, activity "
           "and print quota", width_in=6.2)
    para(doc,
         "The Requests screen lists every request with its type, student, priority, status and fee. "
         "Selecting a row fills the detail card, where a student can cancel a pending request.")
    figure(doc, os.path.join(SHOTS, "02_requests_student.png"),
           "Figure 4.2 - Requests screen in Student view with the detail card for booking R-1003",
           width_in=6.2)
    para(doc,
         "Switching to Staff view re-sorts the queue (pending first, then priority, then age) and "
         "enables the Advance status button.")
    figure(doc, os.path.join(SHOTS, "03_requests_staff.png"),
           "Figure 4.3 - Staff view of the queue, with the status action enabled",
           width_in=6.2)
    para(doc,
         "A new request is created from one form with three tabs. The summary line under the form "
         "shows the fee, the page count, the remaining quota and the priority before anything is "
         "saved.")
    figure(doc, os.path.join(SHOTS, "08_new_request_form.png"),
           "Figure 4.4 - Print job form with the live fee, quota and priority summary",
           width_in=4.6)
    para(doc, "When a rule fails, the backend throws a custom exception and the GUI shows its "
              "message and class name.")
    figure(doc, os.path.join(SHOTS, "09_error_quota.png"),
           "Figure 4.5 - QuotaExceededException: Lim Wei Jian has only 14 pages left",
           width_in=4.3)
    figure(doc, os.path.join(SHOTS, "10_error_booking.png"),
           "Figure 4.6 - BookingConflictException: Discussion Room 12 already booked at that slot",
           width_in=4.3)
    figure(doc, os.path.join(SHOTS, "11_error_input.png"),
           "Figure 4.7 - InvalidInputException: maintenance request with a blank location",
           width_in=4.3)
    para(doc,
         "The assistant answers campus services questions with a confidence badge, the matched "
         "keywords and a shortcut to the service.")
    figure(doc, os.path.join(SHOTS, "04_assistant_printing.png"),
           "Figure 4.8 - Assistant answering the printing quota question at 73% confidence",
           width_in=6.2)
    figure(doc, os.path.join(SHOTS, "05_assistant_booking.png"),
           "Figure 4.9 - Assistant recommending the facility booking flow at 96% confidence",
           width_in=6.2)
    para(doc,
         "Questions the assistant cannot match get a clarifying answer instead of a made-up reply.")
    figure(doc, os.path.join(SHOTS, "06_assistant_fallback.png"),
           "Figure 4.10 - Low-confidence fallback with suggested topics",
           width_in=6.2)
    para(doc, "The Services screen lists the catalogue the assistant answers from; a facility can "
              "be booked directly from its profile.")
    figure(doc, os.path.join(SHOTS, "07_services.png"),
           "Figure 4.11 - Service catalogue with the Dewan Tunku Canselor profile",
           width_in=6.2)
    para(doc, "The Reports screen totals fees per service type, shows the printing quota of every "
              "student and exports summary.txt.")
    figure(doc, os.path.join(SHOTS, "12_reports.png"),
           "Figure 4.12 - Fee and printing quota reports",
           width_in=6.2)
    para(doc,
         "The Data files screen proves the file I/O: it lists the six tables with their record "
         "counts and shows the raw text of the selected one.")
    figure(doc, os.path.join(SHOTS, "13_data_files.png"),
           "Figure 4.13 - Live view of requests.txt with ten records",
           width_in=6.2)
    para(doc,
         "Finally, Figure 4.14 is the dashboard after a restart. The activity list begins with the "
         "\"System started: loaded 5 students, 11 services, 10 requests from data\" line, which is "
         "written after the files are parsed, so the data really was reloaded and not re-seeded.")
    figure(doc, os.path.join(SHOTS, "14_dashboard_after_restart.png"),
           "Figure 4.14 - Dashboard after restart: state restored from the text files",
           width_in=6.2)

    doc.add_page_break()
    heading(doc, "5. Requirements Checklist", 1)
    para(doc, "Table 5.1 maps each requirement from the brief to the evidence in this report.")
    table(doc,
          ["#", "Requirement", "Done?", "Evidence (figure / section)"],
          [["1", "Backend written in Java", "Yes",
            "src/campus (model, data, service, ai, ui); all rules in CampusFacade (Section 3.2)."],
           ["2", "GUI frontend connected to the backend", "Yes",
            "Java Swing; Figures 4.1-4.3; one facade call per action (Section 3.5)."],
           ["3", "Plain arrays with counters (no Collections)", "Yes",
            "CampusData; code in Section 3.1; no java.util collection in the source."],
           ["4", "Inheritance and polymorphism", "Yes",
            "User, CampusService and ServiceRequest hierarchies; Figures 2.1-2.2; Section 2.3."],
           ["5", "Custom exceptions thrown and caught", "Yes",
            "Five exceptions plus a base class; Table 3.2; Figures 4.5-4.7."],
           ["6", "Data saved to and reloaded from files", "Yes",
            "TextStore; Table 2.2; Figures 4.13 and 4.14."],
           ["7", "AI feature", "Yes",
            "AssistantEngine; Figures 4.8-4.10; Section 3.6."],
           ["8", "All planned features working", "Yes",
            "Manual test pass in Appendix A: all screens, all rules and the demo data set."]],
          [1.0, 5.2, 1.8, 9.0], font=8.5,
          caption="Table 5.1 - Requirements checklist")

    heading(doc, "6. Challenges Faced", 1)
    table(doc,
          ["Challenge", "How it was solved"],
          [["Keeping the print quota correct when a pending print job is cancelled.",
            "The quota is a property of Student: createPrint charges it and cancel refunds the "
            "pages, while the request stays in the file as CANCELLED for the report."],
           ["Detecting booking clashes without collections or a database.",
            "FacilityBookingRequest.overlaps compares the four hour boundaries; the facade scans the "
            "request array once and rejects the booking before it is added."],
           ["Protecting the text files from corrupting the demo data.",
            "requireText rejects '|' and line breaks, the loader validates every line with the file "
            "and line number, and save replaces the files through a temporary file."],
           ["Layout and screenshot quality on a 150% display.",
            "Wrapped HTML labels now use an explicit body width, BoxLayout rows have fixed heights, "
            "and the capture tool renders at the screen's device scale."]],
          [7.2, 9.8], font=8.5, caption="Table 6.1 - Main challenges and solutions")

    heading(doc, "7. Conclusion", 1)
    para(doc,
         "CampusCare meets the FOP requirements with a Java backend and a Swing front end: the "
         "domain is modelled with three inheritance hierarchies, all tables are plain arrays with "
         "counters, six custom exception types protect the rules, and the complete state survives a "
         "restart through six text files. The application covers the whole life of a campus request, "
         "from the student's form to the staff queue, the fee report and the exported summary.")
    para(doc,
         "The AI feature adds practical value without leaving Java: the assistant answers the "
         "questions students ask most often about printing, the library and hostel repairs, shows "
         "its confidence and links the answer to a real service. In future work the keyword matcher "
         "could be replaced by an embedding model, a password-based login could replace the demo "
         "role switch, and the text store could be swapped for SQLite while keeping the same facade "
         "API.")

    heading(doc, "8. Individual Contribution", 1)
    table(doc,
          ["Member name", "Matric No.", "Tasks / classes completed"],
          [["[Member 1 name]", "[Matric No.]",
            "Leader: domain model (User, Student, ServiceStaff, ServiceRequest family), facade rules, "
            "integration and final testing."],
           ["[Member 2 name]", "[Matric No.]",
            "Dashboard, Requests and New request screens; table models and dialogs."],
           ["[Member 3 name]", "[Matric No.]",
            "Assistant engine, knowledge base, Services screen and AI explanation."],
           ["[Member 4 name]", "[Matric No.]",
            "TextStore persistence, Reports screen, screenshots, README and video editing."]],
          [4.4, 3.6, 9.0], font=8.5,
          caption="Table 8.1 - Individual contribution")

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
        "Universiti Malaya. (2024). Za'ba Memorial Library. https://umlib.um.edu.my",
        "Universiti Malaya. (2024). Student Affairs Division. https://hea.um.edu.my",
    ]
    for index, text in enumerate(refs, start=1):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(1.0)
        p.paragraph_format.first_line_indent = Cm(-1.0)
        p.paragraph_format.space_after = Pt(4)
        run = p.add_run("[%d]  %s" % (index, text))
        run.font.size = Pt(9.5)


# ---------------------------------------------------------------------------
# appendices
# ---------------------------------------------------------------------------
def appendices(doc):
    doc.add_page_break()
    heading(doc, "Appendix A - Run Guide and Test Pass", 1)
    para(doc, "The project is a plain Java 17 project with no external libraries. The submitted "
              "archive contains the sources, the data files and the run scripts.")
    code_block(doc,
               "1. Install JDK 17 or newer and add java/javac to PATH.\n"
               "2. Double-click run.bat (compiles on first run, then opens the GUI).\n"
               "3. Optional: run.bat --reset reloads the demo campus data.\n"
               "   Or: delete the data folder and start again.\n"
               "4. Command line equivalent:\n"
               "   javac -encoding UTF-8 -d build\\classes @build\\sources.txt\n"
               "   java -cp build\\classes campus.ui.Application data")
    para(doc, "Demo accounts and data")
    table(doc,
          ["Item", "Value"],
          [["Students", "S10234 Ahmad Fariz, S10235 Nur Aisyah, S10236 Lim Wei Jian (14 pages "
                        "left), S10237 Priya Raman, S10238 Muhammad Haziq"],
           ["Staff", "E4410 Nurul Aina (Facilities), E4411 Ravi Kumaran (Student Affairs)"],
           ["Facilities", "FAC_DTC Dewan Tunku Canselor (RM15/h), FAC_DR12 Discussion Room 12 "
                          "(RM8/h), FAC_SPORT Sports Complex Court 3 (RM10/h)"],
           ["Seed requests", "R-1001 to R-1010 across Pending, In progress, Completed and Cancelled"]],
          [3.6, 13.4], font=8.5, caption="Table A.1 - Demo data set")
    para(doc, "Manual test pass performed on the final build:")
    table(doc,
          ["Action", "Expected result", "Actual"],
          [["Open the app on an empty data folder",
            "Demo campus seeded and saved; dashboard shows 4 open requests.", "Pass"],
           ["Print 60 pages as S10236",
            "QuotaExceededException dialog; no request saved.", "Pass"],
           ["Book FAC_DR12 on the next day 14:00-16:00",
            "BookingConflictException naming R-1003.", "Pass"],
           ["Submit maintenance with a blank location",
            "InvalidInputException dialog.", "Pass"],
           ["Create a booking for a free slot",
            "New request saved, table refreshed, activity line added.", "Pass"],
           ["Cancel a pending print job",
            "Status becomes Cancelled and the pages return to the quota.", "Pass"],
           ["Advance a request as staff",
            "Pending -> In progress -> Completed; student advance is refused.", "Pass"],
           ["Ask the assistant a known question",
            "Answer with confidence >= 50% and a suggested service.", "Pass"],
           ["Ask an unrelated question", "Fallback answer at 25%.", "Pass"],
           ["Close and reopen the program",
            "\"System started: loaded ...\" line; all requests still present.", "Pass"],
           ["Export summary.txt", "File created in the data folder with counts, fees and queue.",
            "Pass"]],
          [6.4, 8.6, 2.0], font=8.5, caption="Table A.2 - Manual test pass")

    doc.add_page_break()
    heading(doc, "Appendix B - Video Presentation Plan (5-7 minutes)", 1)
    para(doc, "The FOP video must explain the work and show the program running. This plan keeps "
              "each required section inside the 5-7 minute limit.")
    table(doc,
          ["Time", "Content"],
          [["0:00-0:40", "Introduction: group members, Track 2 Campus Life & Student Services, the "
                         "problem and the purpose of CampusCare."],
           ["0:40-2:10", "Code walkthrough: the two abstract hierarchies and the overridden methods "
                          "(Figure 2.1), the arrays and counters in CampusData, the six custom "
                          "exceptions, and the text-file load/save."],
           ["2:10-3:20", "Implementation: booking rules and the clash check, the print quota, the "
                          "assistant scoring, and how the Swing screens call CampusFacade."],
           ["3:20-4:40", "Live demonstration: dashboard, create a print job, trigger the quota and "
                          "clash errors, advance a request as staff, ask the assistant two "
                          "questions and show the fallback."],
           ["4:40-5:30", "Results: requests.txt and activity.txt after the actions, export "
                          "summary.txt, then close and reopen the program to show the reload."],
           ["5:30-6:20", "Error handling on purpose: blank field, 60-page job, overlapping booking; "
                          "each exception is caught and shown."],
           ["6:20-6:50", "Contribution: each member explains the classes and screens they built, "
                          "then a short conclusion."]],
          [2.4, 14.6], font=8.5, caption="Table B.1 - Video plan")


if __name__ == "__main__":
    build()
