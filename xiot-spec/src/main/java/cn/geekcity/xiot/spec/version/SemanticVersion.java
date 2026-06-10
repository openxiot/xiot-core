package cn.geekcity.xiot.spec.version;

public class SemanticVersion implements Comparable<SemanticVersion> {

    private final int major;
    private final int minor;
    private final int patch;

    public SemanticVersion(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    public int getMajor() {
        return major;
    }

    public int getMinor() {
        return minor;
    }

    public int getPatch() {
        return patch;
    }

    public static SemanticVersion fromString(String version) {
        String[] split = version.split("\\.");
        try {
            int x = Integer.parseInt(split[0]);
            int y = Integer.parseInt(split[1]);
            int z = Integer.parseInt(split[2]);
            return new SemanticVersion(x,y,z);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException("invalid version '" + version + "'");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SemanticVersion)) {
            return false;
        }

        return compareTo((SemanticVersion) obj) == 0;
    }

    @Override
    public int compareTo(SemanticVersion o) {
        if (this.major != o.major) {
            return this.major - o.major;
        }

        if (this.minor != o.minor) {
            return this.minor - o.minor;
        }

        if (this.patch != o.patch) {
            return this.patch - o.patch;
        }

        return 0;
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
