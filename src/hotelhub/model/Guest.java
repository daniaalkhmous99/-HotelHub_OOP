package hotelhub.model;

public class Guest {

    private final String name;
    private final Email email;
    private final String phone;              // optional, can be null
    private final MembershipLevel level;

    public Guest(String name, Email email, String phone, MembershipLevel level) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public MembershipLevel getLevel() {
        return level;
    }

    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
}