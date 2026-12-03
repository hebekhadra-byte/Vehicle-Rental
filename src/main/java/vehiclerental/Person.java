package vehiclerental;
public class Person {
    private String id;
    private String fullName;
    private String phone;
    private String email;
    public Person(String id, String fullName, String phone, String email) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }
    public String getId() {
        return id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public String getPhone() {
        return phone;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String displayInfo() {
        return "Full name is " + getFullName() + " and id is " + getId() + " and phone number is " + getPhone() + " and email is " + getEmail();
    }
}
