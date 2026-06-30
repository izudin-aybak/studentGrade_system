import java.io.Serializable;

public class Student implements Serializable {
    private String name;
    private String id;
    private String owner; // which user this record belongs to
    private int[] marks;  // 6 subjects

    public static final String[] SUBJECTS = {
            "Java II", "ADA", "Statistics",
            "Software Engineering", "POM", "Mobile App"
    };

    public Student(String name, String id, String owner, int[] marks) {
        this.name  = name;
        this.id    = id;
        this.owner = owner;
        this.marks = marks;
    }

    public String getName()    { return name; }
    public String getId()      { return id; }
    public String getOwner()   { return owner; }
    public int[]  getMarks()   { return marks; }
}
