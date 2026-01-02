package moviesapp.model;

import java.util.List;
import java.util.Objects;

public class Credits {

    private boolean adult;
    private int gender;
    private int id;
    private String known_For_Department;
    private String name;
    private String original_Name;
    private double popularity;
    private String profile_Path;
    private int cast_Id;
    private String character;
    private String credit_Id;
    private int order;

    public Credits(boolean adult, int gender, int id, String known_For_Department, String name,
                   String original_Name, double popularity, String profile_Path, int cast_Id,
                   String character, String credit_Id, int order) {
        this.adult = adult;
        this.gender = gender;
        this.id = id;
        this.known_For_Department = known_For_Department;
        this.name = name;
        this.original_Name = original_Name;
        this.popularity = popularity;
        this.profile_Path = profile_Path;
        this.cast_Id = cast_Id;
        this.character = character;
        this.credit_Id = credit_Id;
        this.order = order;
    }


    public boolean isAdult() {
        return adult;
    }

    public void setAdult(boolean adult) {
        this.adult = adult;
    }

    public int getGender() {
        return gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKnown_For_Department() {
        return known_For_Department;
    }

    public void setKnown_For_Department(String known_For_Department) {
        this.known_For_Department = known_For_Department;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOriginal_Name() {
        return original_Name;
    }

    public void setOriginalName(String original_Name) {
        this.original_Name = original_Name;
    }

    public double getPopularity() {
        return popularity;
    }

    public void setPopularity(double popularity) {
        this.popularity = popularity;
    }

    public String getProfile_Path() {
        return profile_Path;
    }

    public void setProfile_Path(String profile_Path) {
        this.profile_Path = profile_Path;
    }

    public int getCast_Id() {
        return cast_Id;
    }
    private List<Credits> credits;


    public void setCredits(List<Credits> credits) {
        this.credits = credits;
    }

    public List<Credits> getCredits() {
        return credits;
    }

    public void setCastId(int cast_Id) {
        this.cast_Id = cast_Id;
    }

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public String getCredit_Id() {
        return credit_Id;
    }

    public void setCredit_Id(String credit_Id) {
        this.credit_Id = credit_Id;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    // Méthodes equals, hashCode, toString

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credits that = (Credits) o;
        return adult == that.adult && gender == that.gender && id == that.id && Double.compare(that.popularity, popularity) == 0 && cast_Id == that.cast_Id && order == that.order && Objects.equals(known_For_Department, that.known_For_Department) && Objects.equals(name, that.name) && Objects.equals(original_Name, that.original_Name) && Objects.equals(profile_Path, that.profile_Path) && Objects.equals(character, that.character) && Objects.equals(credit_Id, that.credit_Id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adult, gender, id, known_For_Department, name, original_Name, popularity, profile_Path, cast_Id, character, credit_Id, order);
    }

    @Override
    public String toString() {
        return "Credits{" +
                "adult=" + adult +
                ", gender=" + gender +
                ", id=" + id +
                ", known_For_Department='" + known_For_Department + '\'' +
                ", name='" + name + '\'' +
                ", original_Name='" + original_Name + '\'' +
                ", popularity=" + popularity +
                ", profile_Path='" + profile_Path + '\'' +
                ", castId=" + cast_Id +
                ", character='" + character + '\'' +
                ", credit_Id='" + credit_Id + '\'' +
                ", order=" + order +
                '}';
    }
}
