package models;

public class Admin extends User {
    private int adminID;

    public Admin(String userId, String name, String email, String password, int adminID) {
        super(userId, name, email, password, "Admin");
        this.adminID = adminID;
    }

    public int getAdminID() {
        return adminID;
    }

    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }

    @Override
    public String getDashBoardTitle() {
        return "Admin Control Panel - " + getName();
    }
}