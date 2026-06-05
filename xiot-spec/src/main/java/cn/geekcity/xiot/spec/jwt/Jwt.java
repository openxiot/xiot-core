package cn.geekcity.xiot.spec.jwt;

public interface Jwt {

    enum Type {

        UNDEFINED("undefined"),
        SECRETS("secrets"),
        RSA("rsa"),
        ES("es");

        private final String string;

        Type(String string) {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }

        public static Type parse(String s) {
            if (s != null) {
                for (Type t : values()) {
                    if (t.toString().equals(s)) {
                        return t;
                    }
                }
            }

            return UNDEFINED;
        }
    }

    String DEFAULT_SECRETS_SIGNATURE_ALGORITHM = "HS256";
    String DEFAULT_RSA_SIGNATURE_ALGORITHM = "RS256";
    String DEFAULT_ES_SIGNATURE_ALGORITHM = "ES256";

    Type type();

    String algorithm();

    int expiresInSeconds();

    Jwt expiresInSeconds(int expiresInSeconds);
}
