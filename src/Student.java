
public class Student {
    // Private fields for encapsulation
    private int id;
    private String name;
    private int age;
    private String course;

    // Constructor to initialize Student object
    public Student(int id, String name, int age, String course) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.course = course;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    // Overriding toString() for easy display
    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Age: " + age + " | Course: " + course;
    }

    // Manual JSON conversion for the web interface
    public String toJson() {
        return String.format("{\"id\":%d, \"name\":\"%s\", \"age\":%d, \"course\":\"%s\"}", 
                             id, name, age, course);
    }
}
