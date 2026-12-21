import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class Service {

  private static final String DB_FILE = "db.txt";

  public void addStudent(Student student) throws IOException {
    if (findStudentByAlbumNumber(student.GetAlbumNumber()) != null) {
      throw new IllegalArgumentException("Student o podanym numerze albumu juz istnieje.");
    }
    try (var b = new BufferedWriter(new FileWriter(DB_FILE, true))) {
      b.append(student.ToString());
      b.newLine();
    }
  }

  public Collection<Student> getStudents() throws IOException {
    var ret = new ArrayList<Student>();
    var file = new File(DB_FILE);
    if (!file.exists()) {
      return ret;
    }
    try (var reader = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (line.trim().isEmpty()) {
          continue;
        }
        ret.add(Student.Parse(line));
      }
    }
    return ret;
  }

  public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
    if (albumNumber == null) {
      return null;
    }
    for (Student current : getStudents()) {
      if (current.GetAlbumNumber().equalsIgnoreCase(albumNumber)) {
        return current;
      }
    }
    return null;
  }

  public boolean removeStudentByAlbumNumber(String albumNumber) throws IOException {
    var students = getStudents();
    boolean removed = students.removeIf(
        current -> current.GetAlbumNumber().equalsIgnoreCase(albumNumber)
    );
    if (removed) {
      saveAll(students);
    }
    return removed;
  }

  public boolean updateStudent(String albumNumber, String newName, String newSurname, int newAge, String newBirthDate) throws IOException {
    var students = getStudents();
    boolean updated = false;
    for (Student current : students) {
      if (current.GetAlbumNumber().equalsIgnoreCase(albumNumber)) {
        current.SetName(newName);
        current.SetSurname(newSurname);
        current.SetAge(newAge);
        current.SetBirthDate(newBirthDate);
        updated = true;
        break;
      }
    }
    if (updated) {
      saveAll(students);
    }
    return updated;
  }

  private void saveAll(Collection<Student> students) throws IOException {
    try (var b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
      for (Student current : students) {
        b.append(current.ToString());
        b.newLine();
      }
    }
  }
}