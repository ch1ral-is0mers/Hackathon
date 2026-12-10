package tutor.model;

/** A study topic, for example "Java Basics" or "Loops and Arrays". */
public class Topic {

    private final String topicId;
    private final String name;
    private final String description;

    public Topic(String topicId, String name, String description) {
        this.topicId = topicId;
        this.name = name;
        this.description = description;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String record() {
        return "TOPIC|" + topicId + "|" + name + "|" + description;
    }

    @Override
    public String toString() {
        return name;
    }
}
