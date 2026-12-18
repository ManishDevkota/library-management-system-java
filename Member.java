import java.io.Serializable;
import java.time.LocalDate;

public class Member implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String phone;
    private LocalDate membershipDate;

    public Member(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = LocalDate.now();
    }

    @Override
    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getMembershipDate() { return membershipDate; }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | member since %s",
                id, name, email, phone, membershipDate);
    }
}
