package cn.geekcity.xiot.spec.error;

public class HttpError extends Exception {

    private final int httpStatus;
    private final String msg;
    private final String description;

    public HttpError(int httpStatus, String msg, String description) {
        this.httpStatus = httpStatus;
        this.msg = msg;
        this.description = description;
    }

    public HttpError(String msg, String description) {
        this(404, msg, description);
    }

    public int httpStatus() {
        return httpStatus;
    }

    public String msg() {
        return msg;
    }

    public String description() {
        return description;
    }

    @Override
    public String toString() {
        return "XiotException{" +
                "msg=" + msg +
                ", description='" + description + '\'' +
                '}';
    }
}