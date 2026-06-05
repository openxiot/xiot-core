package cn.geekcity.xiot.spec.version;

public class Version implements Comparable<Version> {

    private final int major;
    private final int minor;
    private final int patch;

    public Version(int major, int minor, int patch) {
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

    public static Version fromString(String version) {
        String[] split = version.split("\\.");
        try {
            int x = Integer.parseInt(split[0]);
            int y = Integer.parseInt(split[1]);
            int z = Integer.parseInt(split[2]);
            return new Version(x,y,z);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new IllegalArgumentException("invalid version '" + version + "'");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Version)) {
            return false;
        }

        return compareTo((Version) obj) == 0;
    }

    @Override
    public int compareTo(Version o) {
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
