public class Student {

  private String AlbumNumber;
  private String Name;
  private String Surname;
  private int Age;
  private String BirthDate;

  public Student(String albumNumber, String name, String surname, int age, String birthDate) {
    AlbumNumber = albumNumber;
    Name = name;
    Surname = surname;
    Age = age;
    BirthDate = birthDate;
  }

  public String GetAlbumNumber() { return AlbumNumber; }
  public String GetName() { return Name; }
  public String GetSurname() { return Surname; }
  public int GetAge() { return Age; }
  public String GetBirthDate() { return BirthDate; }

  public void SetName(String name) { Name = name; }
  public void SetSurname(String surname) { Surname = surname; }
  public void SetAge(int age) { Age = age; }
  public void SetBirthDate(String birthDate) { BirthDate = birthDate; }

  public String ToString() {
    return AlbumNumber + " " + Name + " " + Surname + " " + Integer.toString(Age) + " " + BirthDate;
  }

  public static Student Parse(String str) {
    String[] data = str.trim().split("\\s+");
    if (data.length != 5) {
      return new Student("BRAK", "Parse", "Error", -1, "brak");
    }
    try {
      return new Student(data[0], data[1], data[2], Integer.parseInt(data[3]), data[4]);
    } catch (NumberFormatException e) {
      return new Student("BRAK", "Parse", "Error", -1, "brak");
    }
  }
}