import java.util.Collection;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Service {

  public void addStudent(Student student) throws IOException {
    var f = new FileWriter("db.txt", true);
    var b = new BufferedWriter(f);
    b.append(student.ToString());
    b.newLine();
    b.close();
  }

  public Collection<Student> getStudents() throws IOException {
    var ret = new ArrayList<Student>();
    var f = new FileReader("db.txt");
    var reader = new BufferedReader(f);
    String line = "";
    while (true) {
      line = reader.readLine();
      if (line == null)
        break;
      ret.add(Student.Parse(line));
    }
    reader.close();
    return ret;
  }

  public Student findStudentByName(String name) throws IOException {
    var students = getStudents();
    for (Student current : students) {
      if (current.GetName().equals(name)) {
        return current;
      }
    }
    return null;
  }

  public boolean removeStudent(String name, String surname) throws IOException {
    var students = getStudents();
    boolean removed = students.removeIf(
        current -> current.GetName().equals(name) && current.GetSurname().equals(surname)
    );

    if (removed) {
      // Drugi parametr false czysci plik db.txt i zapisuje go od nowa
      var f = new FileWriter("db.txt", false);
      var b = new BufferedWriter(f);
      for (Student current : students) {
        b.append(current.ToString());
        b.newLine();
      }
      b.close();
    }

    return removed;
  }
}