package tutor.model;

/** One concept note that the AI tutor can quote when it explains an answer. */
public class KnowledgeNote {

    private final String noteId;
    private final String topicId;
    private final String title;
    private final String[] keywords;
    private final String body;

    public KnowledgeNote(String noteId, String topicId, String title, String[] keywords,
            String body) {
        this.noteId = noteId;
        this.topicId = topicId;
        this.title = title;
        this.keywords = keywords;
        this.body = body;
    }

    public String getNoteId() {
        return noteId;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getTitle() {
        return title;
    }

    public String[] getKeywords() {
        return keywords;
    }

    public String getBody() {
        return body;
    }

    public String record() {
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < keywords.length; i++) {
            if (i > 0) {
                words.append(',');
            }
            words.append(keywords[i]);
        }
        return "NOTE|" + noteId + "|" + topicId + "|" + title + "|" + words + "|" + body;
    }
}
