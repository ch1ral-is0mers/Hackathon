package tutor.data;

import tutor.model.Difficulty;
import tutor.model.KnowledgeNote;
import tutor.model.Lecturer;
import tutor.model.MultipleChoiceQuestion;
import tutor.model.QuizAttempt;
import tutor.model.ShortAnswerQuestion;
import tutor.model.Student;
import tutor.model.Topic;
import tutor.model.TrueFalseQuestion;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Demo campus data used when the data folder is empty. */
public final class SeedData {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private SeedData() {
    }

    public static void populate(TutorData data) {
        seedUsers(data);
        seedTopics(data);
        seedNotes(data);
        seedQuestions(data);
        seedAttempts(data);
        seedActivity(data);
    }

    private static void seedUsers(TutorData data) {
        data.addStudent(new Student("S2024001", "Aina Sofea binti Rahman",
                "ainasofea@siswa.um.edu.my", "Information Systems", 2));
        data.addStudent(new Student("S2024002", "Daniel Tan Wei Ming",
                "danieltan@siswa.um.edu.my", "Computer Science", 1));
        data.addStudent(new Student("S2024003", "Nurul Izzah binti Azman",
                "nurulizzah@siswa.um.edu.my", "Software Engineering", 2));
        data.addStudent(new Student("S2024004", "Arjun Nair",
                "arjun.nair@siswa.um.edu.my", "Data Science", 1));
        data.addStudent(new Student("S2024005", "Mei Ling Tan",
                "meiling@siswa.um.edu.my", "Computer Science", 2));

        data.addLecturer(new Lecturer("E4410", "Dr. Farah binti Osman",
                "farah.osman@um.edu.my", "Faculty of Computer Science", "Room 3.12"));
        data.addLecturer(new Lecturer("E4411", "Mr. Lim Chee Keong",
                "lim.chee@um.edu.my", "Faculty of Computer Science", "Room 2.08"));
    }

    private static void seedTopics(TutorData data) {
        data.addTopic(new Topic("T01", "Java Basics",
                "Types, variables, operators and simple expressions."));
        data.addTopic(new Topic("T02", "Loops and Arrays",
                "for, while, do-while and single and two dimensional arrays."));
        data.addTopic(new Topic("T03", "Object-Oriented Java",
                "Classes, inheritance, overriding and abstract classes."));
        data.addTopic(new Topic("T04", "Exceptions and File I/O",
                "try/catch/finally, checked exceptions and text files."));
    }

    private static void seedNotes(TutorData data) {
        data.addNote(new KnowledgeNote("N01", "T01", "The final keyword",
                new String[] {"final", "constant", "reassign", "immutable"},
                "A final variable can be assigned only once. For an object the reference is "
                        + "final, not the object itself. Constants are usually static final and "
                        + "written in capitals."));
        data.addNote(new KnowledgeNote("N02", "T01", "Primitive and reference types",
                new String[] {"primitive", "reference", "string", "int", "char", "boolean"},
                "Java has eight primitive types (byte, short, int, long, float, double, char, "
                        + "boolean). Everything else, including String and arrays, is a reference "
                        + "type."));
        data.addNote(new KnowledgeNote("N03", "T02", "for, while and do-while",
                new String[] {"for", "while", "loop", "iteration", "condition"},
                "A for loop is used when the number of iterations is known, a while loop when it "
                        + "depends on a condition. while checks the condition first; do-while "
                        + "checks after the body, so it always runs once."));
        data.addNote(new KnowledgeNote("N04", "T02", "Array length and indexes",
                new String[] {"array", "length", "index", "element", "bounds"},
                "An array has a fixed length chosen at creation. Indexes start at 0 and the last "
                        + "valid index is length - 1; the length field tells you how many elements "
                        + "exist."));
        data.addNote(new KnowledgeNote("N05", "T02", "The enhanced for loop",
                new String[] {"enhanced", "for-each", "iterate", "array", "foreach"},
                "for (Type v : array) visits every element in order. v is a copy of the element, "
                        + "so assigning to v does not change the array itself."));
        data.addNote(new KnowledgeNote("N06", "T03", "Inheritance and super",
                new String[] {"extends", "inherit", "super", "parent", "constructor"},
                "extends creates an is-a relationship. super(...) calls the parent constructor and "
                        + "super.method() calls the parent version of an overridden method."));
        data.addNote(new KnowledgeNote("N07", "T03", "Overriding and overloading",
                new String[] {"override", "overload", "signature", "annotation"},
                "An override keeps the same name and parameter list as the parent method. An "
                        + "overload uses the same name with different parameters. @Override is "
                        + "optional but lets the compiler check the signature."));
        data.addNote(new KnowledgeNote("N08", "T03", "Abstract classes",
                new String[] {"abstract", "instantiate", "interface", "subclass"},
                "An abstract class cannot be instantiated with new. It can declare abstract methods "
                        + "that every concrete subclass must implement."));
        data.addNote(new KnowledgeNote("N09", "T04", "try, catch and finally",
                new String[] {"try", "catch", "finally", "exception", "block"},
                "try holds the risky code, catch handles a matching exception, and finally always "
                        + "runs. finally is the right place to close files or other resources."));
        data.addNote(new KnowledgeNote("N10", "T04", "Checked exceptions",
                new String[] {"checked", "unchecked", "runtime", "throws", "exception"},
                "Checked exceptions extend Exception but not RuntimeException; the compiler requires "
                        + "them to be caught or declared with throws. Unchecked exceptions extend "
                        + "RuntimeException."));
        data.addNote(new KnowledgeNote("N11", "T04", "Writing and reading text files",
                new String[] {"files", "writestring", "readstring", "path", "file"},
                "Files.writeString(path, text) writes and closes a text file in one call, and "
                        + "Files.readString(path) reads it back. Both take a Path and use UTF-8 by "
                        + "default in Java 11+."));
    }

    private static void seedQuestions(TutorData data) {
        data.addQuestion(new MultipleChoiceQuestion("Q001", "T01", Difficulty.EASY,
                "Which keyword declares a constant that cannot be reassigned?", "N01",
                "final marks a variable that can be assigned only once; a constant is usually "
                        + "static final.",
                new String[] {"var", "final", "const", "static"},
                new String[] {
                    "var infers a type but the variable can still be reassigned.",
                    "final is correct: the variable can be assigned only once.",
                    "const is a reserved word in Java but it is not used.",
                    "static gives one copy per class but does not stop reassignment."
                }, 'B'));

        data.addQuestion(new TrueFalseQuestion("Q002", "T01", Difficulty.EASY,
                "A String is a primitive type in Java.", "N02",
                "String is a class in java.lang, not a primitive.",
                false,
                "String looks primitive because of the literal syntax, but it is a reference type.",
                "Correct: String is a reference type; the eight primitives do not include String."));

        data.addQuestion(new MultipleChoiceQuestion("Q003", "T01", Difficulty.MEDIUM,
                "What is the value of x after int x = 7 / 2;", "N02",
                "Both operands are int, so the division truncates to 3.",
                new String[] {"3", "3.5", "4", "3.0"},
                new String[] {
                    "3 is correct: integer division truncates towards zero.",
                    "3.5 would require at least one double operand.",
                    "Integer division truncates, it never rounds up.",
                    "The expression type is int, so x cannot hold 3.0."
                }, 'A'));

        data.addQuestion(new ShortAnswerQuestion("Q004", "T01", Difficulty.EASY,
                "Which primitive type stores a single character?", "N02",
                "The char type stores one UTF-16 character such as 'A'.",
                new String[] {"char"}, "Four letters, starts with c."));

        data.addQuestion(new MultipleChoiceQuestion("Q005", "T01", Difficulty.MEDIUM,
                "Which statement creates an int array of length 3?", "N04",
                "new int[3] allocates the array and sets every element to 0.",
                new String[] {"int[] a = new int[3];", "int a[] = new int(3);",
                    "int a = new int[3];", "int[3] a;"},
                new String[] {
                    "Correct: new int[3] allocates the array.",
                    "Parentheses call a constructor; arrays use square brackets.",
                    "This declares a single int, not an array.",
                    "The size belongs in the constructor call, not the type."
                }, 'A'));

        data.addQuestion(new TrueFalseQuestion("Q006", "T01", Difficulty.EASY,
                "The expression 1 == 1.0 evaluates to true.", "N02",
                "Java promotes the int to double before comparing, so both sides are 1.0.",
                true,
                "Correct: numeric promotion makes the comparison true.",
                "Java widens 1 to 1.0 before comparing, so the values are equal."));

        data.addQuestion(new MultipleChoiceQuestion("Q007", "T02", Difficulty.EASY,
                "How many times does for (int i = 0; i < 5; i++) run?", "N03",
                "The condition is checked before each pass, so i takes the values 0 to 4.",
                new String[] {"4", "5", "6", "Forever"},
                new String[] {
                    "The loop runs once more: i = 0,1,2,3,4.",
                    "Correct: five passes, from i = 0 to i = 4.",
                    "Six passes would need i <= 5.",
                    "i increases every pass, so the condition eventually fails."
                }, 'B'));

        data.addQuestion(new MultipleChoiceQuestion("Q008", "T02", Difficulty.MEDIUM,
                "What is printed by int[] a = {2,4,6}; for (int v : a) System.out.print(v);",
                "N05", "The enhanced for loop prints each value with no separator.",
                new String[] {"246", "012", "Compile error", "24"},
                new String[] {
                    "Correct: the loop prints each value without a separator.",
                    "The enhanced loop gives values, not indexes.",
                    "The loop is valid for arrays of int.",
                    "All three elements are printed."
                }, 'A'));

        data.addQuestion(new TrueFalseQuestion("Q009", "T02", Difficulty.MEDIUM,
                "A while loop always executes its body at least once.", "N03",
                "while checks the condition before the body, so it may run zero times.",
                false,
                "A while loop checks first, so it can skip the body entirely.",
                "Correct: while checks first; do-while is the loop that always runs once."));

        data.addQuestion(new ShortAnswerQuestion("Q010", "T02", Difficulty.EASY,
                "Which field stores the number of elements in an array?", "N04",
                "Every array has a length field, for example a.length.",
                new String[] {"length"}, "It is a field, not a method call."));

        data.addQuestion(new MultipleChoiceQuestion("Q011", "T02", Difficulty.HARD,
                "What is printed by int i = 0; while (i < 3) { i++; } System.out.println(i);",
                "N03", "The loop stops when i reaches 3, so 3 is printed.",
                new String[] {"2", "3", "4", "0"},
                new String[] {
                    "i is incremented before the condition is checked again.",
                    "Correct: the loop stops when i becomes 3.",
                    "The loop stops as soon as i is no longer less than 3.",
                    "i changes inside the loop."
                }, 'B'));

        data.addQuestion(new MultipleChoiceQuestion("Q012", "T02", Difficulty.MEDIUM,
                "Which statement about the enhanced for loop is true?", "N05",
                "The loop variable is a copy of each element, so it cannot change the array size.",
                new String[] {"It cannot change the size of the array",
                    "It gives you the index of each element",
                    "It only works for arrays of int", "It always runs forever"},
                new String[] {
                    "Correct: the loop variable is a copy of each element.",
                    "There is no index in the enhanced loop.",
                    "It works for any array or Iterable type.",
                    "It ends when the last element is visited."
                }, 'A'));

        data.addQuestion(new MultipleChoiceQuestion("Q013", "T03", Difficulty.EASY,
                "Which keyword lets a subclass call the parent constructor?", "N06",
                "super(...) must be the first statement of the subclass constructor.",
                new String[] {"this", "super", "extends", "parent"},
                new String[] {
                    "this calls a constructor of the same class.",
                    "Correct: super(...) calls the parent constructor.",
                    "extends is used in the class declaration, not in a call.",
                    "There is no parent keyword in Java."
                }, 'B'));

        data.addQuestion(new MultipleChoiceQuestion("Q014", "T03", Difficulty.MEDIUM,
                "Overriding a method requires ...", "N07",
                "The signature must match the parent method exactly.",
                new String[] {"the same name and parameter list",
                    "the same name but different parameters",
                    "any method name", "the static keyword"},
                new String[] {
                    "Correct: the signature must match the parent method.",
                    "Different parameters create an overload, not an override.",
                    "The name must match.",
                    "Static methods are hidden, not overridden."
                }, 'A'));

        data.addQuestion(new TrueFalseQuestion("Q015", "T03", Difficulty.MEDIUM,
                "An abstract class can be instantiated with new.", "N08",
                "Abstract classes are incomplete, so only concrete subclasses can be created.",
                false,
                "Abstract classes are incomplete and cannot be instantiated.",
                "Correct: only concrete subclasses can be instantiated."));

        data.addQuestion(new ShortAnswerQuestion("Q016", "T03", Difficulty.MEDIUM,
                "Which keyword does a class use to inherit from another class?", "N06",
                "class Dog extends Animal { ... }",
                new String[] {"extends"}, "Seven letters, starts with e."));

        data.addQuestion(new MultipleChoiceQuestion("Q017", "T03", Difficulty.MEDIUM,
                "What does the @Override annotation do?", "N07",
                "It is optional, but asks the compiler to verify the signature.",
                new String[] {
                    "It asks the compiler to check that a method really overrides a parent method",
                    "It makes the method final", "It is required to override a method",
                    "It makes the method private"},
                new String[] {
                    "Correct: it is optional but catches signature mistakes.",
                    "final is a separate keyword.",
                    "The annotation is optional.",
                    "Visibility is not changed by the annotation."
                }, 'A'));

        data.addQuestion(new MultipleChoiceQuestion("Q018", "T03", Difficulty.HARD,
                "Animal a = new Dog(); a.speak(); where Dog overrides speak(). What happens?",
                "N06", "The object type decides which override runs (dynamic dispatch).",
                new String[] {"Animal.speak runs", "Dog.speak runs", "Compile error",
                    "Both methods run"},
                new String[] {
                    "The object type decides at run time.",
                    "Correct: dynamic dispatch runs the Dog version.",
                    "The call is legal because Dog is an Animal.",
                    "Only one method is called."
                }, 'B'));

        data.addQuestion(new MultipleChoiceQuestion("Q019", "T04", Difficulty.EASY,
                "Which block always executes whether or not an exception is thrown?", "N09",
                "finally runs after try and any matching catch.",
                new String[] {"try", "catch", "finally", "throw"},
                new String[] {
                    "The try block may be left early when an exception is thrown.",
                    "A catch block runs only for a matching exception.",
                    "Correct: finally always runs.",
                    "throw raises the exception."
                }, 'C'));

        data.addQuestion(new TrueFalseQuestion("Q020", "T04", Difficulty.MEDIUM,
                "A checked exception must be caught or declared.", "N10",
                "The compiler enforces catch or throws for checked exceptions.",
                true,
                "Correct: the compiler requires catch or a throws clause.",
                "The compiler enforces this for checked exceptions."));

        data.addQuestion(new ShortAnswerQuestion("Q021", "T04", Difficulty.MEDIUM,
                "Which exception does Integer.parseInt throw for non-numeric text?", "N10",
                "Integer.parseInt throws NumberFormatException, an unchecked exception.",
                new String[] {"NumberFormatException"}, "Starts with Number."));

        data.addQuestion(new MultipleChoiceQuestion("Q022", "T04", Difficulty.MEDIUM,
                "Which call writes a String to a file in one statement (Java 11+)?", "N11",
                "Files.writeString(path, text) writes and closes the file.",
                new String[] {"Files.writeString(path, text)", "FileWriter.write(path)",
                    "PrintStream.print(path)", "Scanner.nextLine(path)"},
                new String[] {
                    "Correct: Files.writeString writes and closes the file.",
                    "FileWriter is created with the path, then write(text) is called.",
                    "PrintStream prints to its target, not to a path.",
                    "Scanner reads text, it does not write."
                }, 'A'));

        data.addQuestion(new MultipleChoiceQuestion("Q023", "T04", Difficulty.HARD,
                "What is printed? try { throw new RuntimeException(\"x\"); } "
                        + "catch (RuntimeException e) { System.out.print(\"caught\"); } "
                        + "finally { System.out.print(\"done\"); }",
                "N09", "The catch block handles the exception, then finally runs.",
                new String[] {"caughtdone", "caught", "done", "xcaughtdone"},
                new String[] {
                    "Correct: catch runs first, then finally.",
                    "finally runs after the catch block.",
                    "The catch block runs too.",
                    "The exception message is not printed."
                }, 'A'));

        data.addQuestion(new ShortAnswerQuestion("Q024", "T04", Difficulty.EASY,
                "Which keyword declares that a method may throw a checked exception?", "N10",
                "The throws clause lists the checked exceptions a method may raise.",
                new String[] {"throws"}, "Plural of throw."));
    }

    private static void seedAttempts(TutorData data) {
        data.addAttempt(new QuizAttempt("A-1001", "S2024001", "T01", "2026-12-02", "10:15", 3, 6,
                new String[] {"Q001:B", "Q002:TRUE", "Q003:A", "Q004:int", "Q005:A",
                    "Q006:FALSE"}));
        data.addAttempt(new QuizAttempt("A-1002", "S2024002", "T02", "2026-12-03", "14:05", 5, 6,
                new String[] {"Q007:B", "Q008:A", "Q009:TRUE", "Q010:length", "Q011:B",
                    "Q012:A"}));
        data.addAttempt(new QuizAttempt("A-1003", "S2024001", "T01", "2026-12-05", "09:40", 6, 6,
                new String[] {"Q001:B", "Q002:FALSE", "Q003:A", "Q004:char", "Q005:A",
                    "Q006:TRUE"}));
        data.addAttempt(new QuizAttempt("A-1004", "S2024003", "T03", "2026-12-06", "16:20", 3, 6,
                new String[] {"Q013:B", "Q014:B", "Q015:TRUE", "Q016:extend", "Q017:A",
                    "Q018:B"}));
        data.addAttempt(new QuizAttempt("A-1005", "S2024002", "T02", "2026-12-08", "11:10", 6, 6,
                new String[] {"Q007:B", "Q008:A", "Q009:FALSE", "Q010:length", "Q011:B",
                    "Q012:A"}));
        data.addAttempt(new QuizAttempt("A-1006", "S2024001", "T04", "2026-12-09", "15:30", 4, 6,
                new String[] {"Q019:C", "Q020:TRUE", "Q021:NumberFormatException", "Q022:B",
                    "Q023:A", "Q024:throw"}));
    }

    private static void seedActivity(TutorData data) {
        LocalDate today = LocalDate.now();
        data.addLog(today.minusDays(6) + " 10:20|Aina Sofea finished A-1001 (3/6)");
        data.addLog(today.minusDays(4) + " 14:10|Daniel Tan finished A-1002 (5/6)");
        data.addLog(today.minusDays(2) + " 09:45|Aina Sofea finished A-1003 (6/6)");
        data.addLog(today.minusDays(1) + " 16:25|Nurul Izzah finished A-1004 (3/6)");
        data.addLog(today + " 11:15|Tutor explained 2 wrong answer(s) of A-1004");
    }
}
