import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;

public class Service {

  private static final String DB_FILE = "db.txt";
  private static final String REPORT_FILE = "report.txt";
  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

  public boolean isValidBirthDate(String birthDate) {
    if (birthDate == null || !birthDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
      return false;
    }
    try {
      LocalDate.parse(birthDate, DATE_FORMATTER);
      return true;
    } catch (DateTimeParseException e) {
      return false;
    }
  }

  private void validateFields(String albumNumber, String name, String surname, int age, String birthDate) {
    if (albumNumber == null || albumNumber.trim().isEmpty() || albumNumber.contains(" ")) {
      throw new IllegalArgumentException("Numer albumu nie moze byc pusty ani zawierac spacji.");
    }
    if (name == null || name.trim().isEmpty() || name.contains(" ")) {
      throw new IllegalArgumentException("Imie nie moze byc puste ani zawierac spacji.");
    }
    if (surname == null || surname.trim().isEmpty() || surname.contains(" ")) {
      throw new IllegalArgumentException("Nazwisko nie moze byc puste ani zawierac spacji.");
    }
    if (age < 16 || age > 100) {
      throw new IllegalArgumentException("Wiek musi byc liczba calkowita z przedzialu od 16 do 100.");
    }
    if (!isValidBirthDate(birthDate)) {
      throw new IllegalArgumentException("Data urodzenia musi byc poprawna data w formacie YYYY-MM-DD.");
    }
  }

  public void addStudent(Student student) throws IOException {
    validateFields(
        student.GetAlbumNumber(),
        student.GetName(),
        student.GetSurname(),
        student.GetAge(),
        student.GetBirthDate()
    );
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

  public ArrayList<Student> getSortedStudents(Comparator<Student> comparator) throws IOException {
    ArrayList<Student> list = new ArrayList<>(getStudents());
    list.sort(comparator);
    return list;
  }

  public ArrayList<Student> filterStudentsByAgeRange(int minAge, int maxAge) throws IOException {
    if (minAge > maxAge) {
      throw new IllegalArgumentException("Minimalny wiek nie moze byc wiekszy od maksymalnego.");
    }
    ArrayList<Student> result = new ArrayList<>();
    for (Student current : getStudents()) {
      int age = current.GetAge();
      if (age >= minAge && age <= maxAge) {
        result.add(current);
      }
    }
    return result;
  }

  public String generateReport() throws IOException {
    var students = getStudents();
    var sb = new StringBuilder();
    sb.append("=== RAPORT STUDENTOW ===\n");

    if (students.isEmpty()) {
      sb.append("Baza danych jest pusta.\n");
      sb.append("Liczba wszystkich studentow: 0\n");
      sb.append("Sredni wiek: brak danych\n");
      sb.append("Najmlodszy student/studenci: brak danych\n");
      sb.append("Najstarszy student/studenci: brak danych\n");
      sb.append("Liczba studentow ponizej 25 lat: 0\n");
    } else {
      int total = students.size();
      int sumAge = 0;
      int minAge = Integer.MAX_VALUE;
      int maxAge = Integer.MIN_VALUE;
      int below25 = 0;

      for (Student current : students) {
        int age = current.GetAge();
        sumAge += age;
        if (age < minAge) {
          minAge = age;
        }
        if (age > maxAge) {
          maxAge = age;
        }
        if (age < 25) {
          below25++;
        }
      }

      double averageAge = (double) sumAge / total;

      ArrayList<Student> youngest = new ArrayList<>();
      ArrayList<Student> oldest = new ArrayList<>();
      for (Student current : students) {
        if (current.GetAge() == minAge) {
          youngest.add(current);
        }
        if (current.GetAge() == maxAge) {
          oldest.add(current);
        }
      }

      sb.append("Liczba wszystkich studentow: ").append(total).append("\n");
      sb.append("Sredni wiek: ")
          .append(String.format(Locale.forLanguageTag("pl-PL"), "%.2f", averageAge))
          .append("\n");

      sb.append(youngest.size() == 1 ? "Najmlodszy student:\n" : "Najmlodsi studenci:\n");
      for (Student current : youngest) {
        sb.append("  - ").append(current.ToString()).append("\n");
      }

      sb.append(oldest.size() == 1 ? "Najstarszy student:\n" : "Najstarsi studenci:\n");
      for (Student current : oldest) {
        sb.append("  - ").append(current.ToString()).append("\n");
      }

      sb.append("Liczba studentow ponizej 25 lat: ").append(below25).append("\n");
    }

    String report = sb.toString();
    try (var b = new BufferedWriter(new FileWriter(REPORT_FILE, false))) {
      b.write(report);
    }
    return report;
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
    validateFields(albumNumber, newName, newSurname, newAge, newBirthDate);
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