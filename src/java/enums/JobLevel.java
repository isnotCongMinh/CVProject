package enums;

public enum JobLevel {

    INTERN("Thực tập sinh"),
    FRESHER("Mới tốt nghiệp"),
    JUNIOR("Nhân viên mới"),
    MIDDLE("Nhân viên có kinh nghiệm"),
    SENIOR("Nhân viên cấp cao"),
    LEADER("Trưởng nhóm"),
    TEAM_LEADER("Trưởng bộ phận"),
    MANAGER("Quản lý"),
    DIRECTOR("Giám đốc");
    

    private final String value;

    JobLevel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}