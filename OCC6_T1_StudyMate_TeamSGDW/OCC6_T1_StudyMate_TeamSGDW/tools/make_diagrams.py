"""Draws the two UML class diagrams for the StudyMate report."""
from PIL import Image, ImageDraw, ImageFont

SCALE = 2
FONT_DIR = "C:/Windows/Fonts/"
NAVY = (23, 49, 79)
BORDER = (150, 172, 197)
HEADER = (232, 239, 252)
HEADER_ABS = (213, 227, 246)
WHITE = (255, 255, 255)
MUTED = (90, 110, 135)
ACCENT = (47, 111, 237)
TEXT = (40, 60, 84)

HEADER_H = 86
LINE_H = 32
PAD = 14


def font(name, size):
    return ImageFont.truetype(FONT_DIR + name, int(size * SCALE))


F_NAME = font("segoeuib.ttf", 33)
F_STEREO = font("segoeuii.ttf", 21)
F_MEMBER = font("segoeui.ttf", 24)
F_LEGEND = font("segoeui.ttf", 21)


def box_height(members, methods):
    return HEADER_H + PAD + (len(members) + len(methods)) * LINE_H + 20


def new_canvas(w, h):
    image = Image.new("RGB", (w * SCALE, h * SCALE), WHITE)
    return image, ImageDraw.Draw(image)


def box(draw, x, y, w, name, stereotype, members, methods, abstract=False):
    h = box_height(members, methods)
    X, Y, W, H = x * SCALE, y * SCALE, w * SCALE, h * SCALE
    hh = HEADER_H * SCALE
    draw.rounded_rectangle([X, Y, X + W, Y + H], radius=14 * SCALE,
                           fill=WHITE, outline=BORDER, width=2 * SCALE)
    draw.rounded_rectangle([X, Y, X + W, Y + hh], radius=14 * SCALE,
                           fill=HEADER_ABS if abstract else HEADER,
                           outline=BORDER, width=2 * SCALE)
    draw.rectangle([X + 1, Y + hh - 16 * SCALE, X + W - 1, Y + hh],
                   fill=HEADER_ABS if abstract else HEADER)
    draw.line([X, Y + hh, X + W, Y + hh], fill=BORDER, width=2 * SCALE)

    if stereotype:
        draw.text((X + W / 2, Y + 14 * SCALE), stereotype, font=F_STEREO,
                  fill=MUTED, anchor="ma")
        title_y = Y + 40 * SCALE
    else:
        title_y = Y + 26 * SCALE
    draw.text((X + W / 2, title_y), name, font=F_NAME, fill=NAVY, anchor="ma")

    ty = Y + hh + PAD * SCALE
    for member in members:
        draw.text((X + 18 * SCALE, ty), member, font=F_MEMBER, fill=TEXT)
        ty += LINE_H * SCALE
    for method in methods:
        draw.text((X + 18 * SCALE, ty), method, font=F_MEMBER, fill=ACCENT)
        ty += LINE_H * SCALE
    return h


def line(draw, points, dashed=False):
    pts = [(px * SCALE, py * SCALE) for px, py in points]
    if not dashed:
        draw.line(pts, fill=NAVY, width=2 * SCALE, joint="curve")
        return
    for i in range(len(pts) - 1):
        x1, y1 = pts[i]
        x2, y2 = pts[i + 1]
        length = ((x2 - x1) ** 2 + (y2 - y1) ** 2) ** 0.5
        pos = 0.0
        step = 16 * SCALE
        while pos < length:
            end = min(pos + step * 0.55, length)
            draw.line([(x1 + (x2 - x1) * pos / length, y1 + (y2 - y1) * pos / length),
                       (x1 + (x2 - x1) * end / length, y1 + (y2 - y1) * end / length)],
                      fill=NAVY, width=2 * SCALE)
            pos += step


def arrow(draw, x, y, direction, hollow=True):
    x, y = x * SCALE, y * SCALE
    size = 12 * SCALE
    if direction == "up":
        pts = [(x, y), (x - size, y + size), (x + size, y + size)]
    elif direction == "down":
        pts = [(x, y), (x - size, y - size), (x + size, y - size)]
    elif direction == "right":
        pts = [(x, y), (x - size, y - size), (x - size, y + size)]
    else:
        pts = [(x, y), (x + size, y - size), (x + size, y + size)]
    if hollow:
        draw.polygon(pts, fill=WHITE, outline=NAVY)
        draw.line(pts + [pts[0]], fill=NAVY, width=2 * SCALE)
    else:
        draw.polygon(pts, fill=NAVY)


def legend(draw, x, y, notes):
    ty = y * SCALE
    for text in notes:
        draw.text((x * SCALE, ty), text, font=F_LEGEND, fill=MUTED)
        ty += 28 * SCALE


def domain_diagram(path):
    image, draw = new_canvas(2100, 1740)
    user_h = box_height([], ["+ roleLabel() : String", "+ canManageQuestions() : boolean"])
    question_h = box_height(["- questionId : String", "- difficulty : Difficulty",
                             "- conceptId : String"],
                            ["+ isCorrect(String) : boolean", "+ correctAnswerText() : String",
                             "+ misconceptionFor(String) : String"])

    line(draw, [(430, 300), (430, 268), (980, 268)])
    line(draw, [(980, 268), (980, 20 + user_h)])
    line(draw, [(1180, 300), (1180, 268)])

    line(draw, [(330, 1000), (330, 958), (960, 958)])
    line(draw, [(960, 958), (960, 640 + question_h)])
    line(draw, [(1510, 1000), (1510, 958)])

    box(draw, 680, 20, 600, "User", "{abstract}", [],
        ["+ roleLabel() : String", "+ canManageQuestions() : boolean"], abstract=True)
    box(draw, 140, 300, 580, "Student", None,
        ["- programme : String", "- yearOfStudy : int"],
        ["+ canManageQuestions() : boolean"])
    box(draw, 890, 300, 580, "Lecturer", None,
        ["- department : String", "- office : String"],
        ["+ canManageQuestions() : boolean"])

    box(draw, 620, 640, 680, "Question", "{abstract}",
        ["- questionId : String", "- difficulty : Difficulty", "- conceptId : String"],
        ["+ isCorrect(String) : boolean", "+ correctAnswerText() : String",
         "+ misconceptionFor(String) : String"], abstract=True)
    box(draw, 60, 1000, 540, "MultipleChoiceQuestion", None,
        ["- options : String[]", "- correctIndex : int", "- misconception : String[]"],
        ["+ isCorrect(String) : boolean", "+ detailRecord() : String"])
    box(draw, 660, 1000, 540, "TrueFalseQuestion", None,
        ["- correct : boolean", "- trueReason : String"],
        ["+ isCorrect(String) : boolean"])
    box(draw, 1260, 1000, 540, "ShortAnswerQuestion", None,
        ["- accepted : String[]", "- hint : String"],
        ["+ isCorrect(String) : boolean"])

    box(draw, 120, 1330, 600, "QuizAttempt", None,
        ["- attemptId : String", "- studentMatric : String", "- correct : int", "- total : int"],
        ["+ getScorePercent() : double", "+ record() : String"])
    box(draw, 800, 1330, 520, "KnowledgeNote", None,
        ["- noteId : String", "- keywords : String[]", "- body : String"],
        ["+ record() : String"])
    box(draw, 1400, 1330, 520, "Topic", None,
        ["- topicId : String", "- name : String"],
        ["+ record() : String"])

    line(draw, [(420, 1350), (420, 1290), (960, 1290), (960, 1000 + 0)], dashed=True)
    arrow(draw, 960, 1298, "up", hollow=False)
    line(draw, [(1660, 1350), (1660, 1300), (1060, 1300)], dashed=True)
    arrow(draw, 1062, 1300, "left", hollow=False)

    arrow(draw, 980, 20 + user_h, "up")
    arrow(draw, 960, 640 + question_h, "up")

    legend(draw, 60, 1680, [
        "Hollow triangle = inheritance (extends).",
        "MultipleChoiceQuestion, TrueFalseQuestion and ShortAnswerQuestion override isCorrect()."])
    image.save(path)
    print("saved", path, image.size)


def backend_diagram(path):
    image, draw = new_canvas(1500, 1120)
    facade_h = box_height(
        ["- data : TutorData", "- store : TextStore", "- engine : TutorEngine"],
        ["+ startQuiz(...) : QuizSession", "+ answer(...) : AnswerResult",
         "+ finish(...) : QuizAttempt", "+ askTutor(...) : TutorReply",
         "+ explainAttempt(...) : TutorReply"])
    data_h = box_height(
        ["- students : Student[]", "- questions : Question[]", "- notes : KnowledgeNote[]",
         "- attempts : QuizAttempt[]"],
        ["+ addQuestion(Question)", "+ findQuestion(String)",
         "+ questionsFor(String, Difficulty)"])

    line(draw, [(380, 40 + facade_h), (380, 440)], dashed=True)
    line(draw, [(700, 140), (778, 140)], dashed=True)
    line(draw, [(380, 810), (380, 440 + data_h)], dashed=True)
    line(draw, [(1000, 290), (1000, 330)], dashed=True)
    line(draw, [(1420, 170), (1462, 170), (1462, 700), (1422, 700)], dashed=True)
    line(draw, [(60, 240), (22, 240), (22, 900), (58, 900)], dashed=True)

    box(draw, 60, 40, 640, "TutorFacade", None,
        ["- data : TutorData", "- store : TextStore", "- engine : TutorEngine"],
        ["+ startQuiz(...) : QuizSession", "+ answer(...) : AnswerResult",
         "+ finish(...) : QuizAttempt", "+ askTutor(...) : TutorReply",
         "+ explainAttempt(...) : TutorReply"])
    box(draw, 60, 440, 640, "TutorData", None,
        ["- students : Student[]", "- questions : Question[]", "- notes : KnowledgeNote[]",
         "- attempts : QuizAttempt[]"],
        ["+ addQuestion(Question)", "+ findQuestion(String)",
         "+ questionsFor(String, Difficulty)"])
    box(draw, 60, 810, 640, "TextStore", None,
        ["- dataDir : Path"],
        ["+ load(TutorData) : boolean", "+ save(TutorData) : void"])

    box(draw, 780, 40, 640, "TutorEngine", None,
        ["- data : TutorData"],
        ["+ explain(Question, String) : TutorReply", "+ ask(String) : TutorReply",
         "+ explainAttempt(...) : TutorReply"])
    box(draw, 780, 330, 640, "TutorReply", None,
        ["- text : String", "- confidence : double", "- matchedKeywords : String[]"],
        ["+ explanationOfMatch() : String"])
    box(draw, 780, 640, 640, "KnowledgeNote", None,
        ["- noteId : String", "- keywords : String[]", "- body : String"],
        ["+ record() : String"])

    arrow(draw, 380, 40 + facade_h, "down", hollow=False)
    arrow(draw, 700, 140, "right", hollow=False)
    arrow(draw, 380, 440 + data_h, "up", hollow=False)
    arrow(draw, 1000, 328, "down", hollow=False)
    arrow(draw, 1422, 700, "left", hollow=False)
    arrow(draw, 60, 900, "right", hollow=False)

    legend(draw, 60, 1040, [
        "Dashed arrow = depends on / uses. The Swing screens only call TutorFacade."])
    image.save(path)
    print("saved", path, image.size)


if __name__ == "__main__":
    domain_diagram("docs/figures/class_diagram_domain.png")
    backend_diagram("docs/figures/class_diagram_backend.png")
