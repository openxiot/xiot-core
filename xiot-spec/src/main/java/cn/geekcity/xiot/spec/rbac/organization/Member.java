package cn.geekcity.xiot.spec.rbac.organization;

public class Member {

    public enum Status {
        UNDEFINED("undefined"),
        MANAGER("manager"),
        GENERIC("generic"),
        CANDIDATE("candidate");

        private final String string;

        Status(String string) {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }

        public static Status fromString(String s) {
            if (s != null) {
                for (Status t : values()) {
                    if (t.toString().equals(s)) {
                        return t;
                    }
                }
            }

            return UNDEFINED;
        }
    }

    private String organizationId;
    private int accountId;
    private Status status;
    private int role;

    public Member(String organizationId, int accountId, Status status, int role) {
        this.organizationId = organizationId;
        this.accountId = accountId;
        this.status = status;
        this.role = role;
    }

    public Member(String organizationId, int accountId, String status, int role) {
        this(organizationId, accountId, Status.fromString(status), role);
    }

    public String organizationId() {
        return organizationId;
    }

    public Member organizationId(String organizationId) {
        this.organizationId = organizationId;
        return this;
    }

    public int accountId() {
        return accountId;
    }

    public Member accountId(int accountId) {
        this.accountId = accountId;
        return this;
    }

    public Status status() {
        return status;
    }

    public Member status(String status) {
        this.status = Status.fromString(status);
        return this;
    }

    public Member status(Status status) {
        this.status = status;
        return this;
    }

    public boolean manager() {
        return this.status == Status.MANAGER;
    }

    public boolean generic() {
        return this.status == Status.GENERIC;
    }

    public boolean candidate() {
        return this.status == Status.CANDIDATE;
    }

    public int role() {
        return role;
    }

    public Member role(int role) {
        this.role = role;
        return this;
    }
}
