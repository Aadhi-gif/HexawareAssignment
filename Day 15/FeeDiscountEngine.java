
import java.util.*;
import java.util.function.*;

// Custom Functional Interface
@FunctionalInterface
interface DiscountRule {

    double apply(double fee);

    // Default method
    default void displayDiscount(double fee) {
        System.out.println("Discounted Fee: " + apply(fee));
    }
}

// Student class
class Student {

    private int id;
    private String name;

    Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String toString() {
        return id + " - " + name;
    }
}

// Utility class for method references
class StudentUtils {

    // Static method reference
    static void printStudent(Student s) {
        System.out.println(s);
    }

    // Instance method
    void printDetails(Student s) {
        System.out.println("Student: " + s.getName());
    }
}

public class FeeDiscountEngine {

    // Finding student using Optional
    static Optional<Student> findStudentById(
            List<Student> students, int id) {

        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst();
    }

    public static void main(String[] args) {

        // --------------------------------
        // TASK 1: Create three discount rules
        // --------------------------------

        DiscountRule earlyBird = fee -> fee * 0.90;

        DiscountRule sibling = fee -> fee - 500;

        DiscountRule scholarship = fee -> fee * 0.80;

        double originalFee = 10000;

        System.out.println("Original Fee: " + originalFee);

        earlyBird.displayDiscount(originalFee);


        // --------------------------------
        // TASK 2: andThen() and compose()
        // --------------------------------

        Function<Double, Double> early =
                earlyBird::apply;

        Function<Double, Double> siblingDiscount =
                sibling::apply;

        Function<Double, Double> scholarshipDiscount =
                scholarship::apply;

        // andThen(): Early Bird -> Sibling -> Scholarship
        Function<Double, Double> andThenResult =
                early.andThen(siblingDiscount)
                     .andThen(scholarshipDiscount);

        System.out.println("\nandThen Result: "
                + andThenResult.apply(originalFee));

        // compose(): Scholarship -> Sibling -> Early Bird
        Function<Double, Double> composeResult =
                early.compose(siblingDiscount)
                     .compose(scholarshipDiscount);

        System.out.println("compose Result: "
                + composeResult.apply(originalFee));


        // --------------------------------
        // TASK 3: Refactoring using lambdas
        // --------------------------------

        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun"));
        students.add(new Student(102, "Bala"));
        students.add(new Student(103, "Kumar"));

        // Lambda expression
        students.forEach(s ->
                System.out.println(s.getName()));

        // --------------------------------
        // TASK 4: Four types of Method References
        // --------------------------------

        System.out.println("\nMETHOD REFERENCES");

        // 1. Static method reference
        Consumer<Student> staticRef =
                StudentUtils::printStudent;

        staticRef.accept(students.get(0));

        // 2. Bound instance method reference
        StudentUtils utils = new StudentUtils();

        Consumer<Student> boundRef =
                utils::printDetails;

        boundRef.accept(students.get(1));

        // 3. Unbound instance method reference
        Function<String, String> unboundRef =
                String::toUpperCase;

        System.out.println(unboundRef.apply("java"));

        // 4. Constructor method reference
        Function<String, Student> constructorRef =
                name -> new Student(104, name);

        Student newStudent =
                constructorRef.apply("Ravi");

        System.out.println(newStudent);


        // --------------------------------
        // TASK 5: Optional
        // --------------------------------

        System.out.println("\nOPTIONAL EXAMPLE");

        Optional<Student> result =
                findStudentById(students, 102);

        // Using map() and orElse()
        String studentName =
                result.map(Student::getName)
                      .orElse("Student Not Found");

        System.out.println("Student Name: " + studentName);

        // Using ifPresent()
        result.ifPresent(StudentUtils::printStudent);

        // Searching for a missing student
        Optional<Student> missing =
                findStudentById(students, 999);

        System.out.println(
                missing.map(Student::getName)
                       .orElse("Student Not Found")
        );
    }
}
