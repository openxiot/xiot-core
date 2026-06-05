package cn.geekcity.xiot.spec.summary;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author ouyang
 */
public class Summary {

    private static final DateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    protected Urn type;
    protected Boolean online;
    protected String cloudId;
    protected String protocol;
    protected String parentId;
    protected String rootId;
    protected final List<String> members = new ArrayList<>();
    protected Date lastOnline = new Date();
    protected Date lastOffline = new Date();

    public Summary() {
    }

    public Summary(Summary other) {
        this.type = other.type;
        this.online = other.online;
        this.cloudId = other.cloudId;
        this.protocol = other.protocol;
        this.parentId = other.parentId;
        this.rootId = other.rootId;
        this.members.addAll(other.members);
        this.lastOnline = other.lastOnline;
        this.lastOffline = other.lastOffline;
    }

    public Summary(String type) {
        this(type, false);
    }

    public Summary(Urn type) {
        this(type, false);
    }

    public Summary(String type, boolean online) {
        this(new Urn(Arrays.asList(UrnType.GROUP, UrnType.DEVICE), type), online);
    }

    public Summary(Urn type, boolean online) {
        this.type = type;
        this.online = online;
    }

    public Summary(String type, boolean online, String protocol, String parentId, String rootId) {
        this(type, online, protocol, parentId, rootId, new ArrayList<String>());
    }

    public Summary(String type, boolean online, String protocol, String parentId, String rootId, String[] members) {
        this(type, online, protocol, parentId, rootId, members == null ? null : Arrays.asList(members));
    }

    public Summary(String type, boolean online, String protocol, String parentId, String rootId, List<String> members) {
        this(new Urn(Arrays.asList(UrnType.GROUP, UrnType.DEVICE), type), online, protocol, parentId, rootId, members);
    }

    public Summary(Urn type, boolean online, String protocol, String parentId, String rootId, String[] members) {
        this(type, online, protocol, parentId, rootId, members == null ? null : Arrays.asList(members));
    }

    public Summary(Urn type, boolean online, String protocol, String parentId, String rootId, List<String> members) {
        this.type = type;
        this.online = online;
        this.protocol = protocol;
        this.parentId = parentId;
        this.rootId = rootId;

        if (members != null) {
            this.members.addAll(members);
        }
    }

    public Urn type() {
        return type;
    }

    public Summary type(String type) {
        this.type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), type);
        return this;
    }

    public Summary type(Urn type) {
        this.type = type;
        return this;
    }

    public Boolean online() {
        return online;
    }

    public Summary online(Boolean online) {
        this.online = online;
        return this;
    }

    public String parentId() {
        return parentId;
    }

    public Summary parentId(String parentId) {
        this.parentId = parentId;
        return this;
    }

    public String rootId() {
        return rootId;
    }

    public Summary rootId(String rootId) {
        this.rootId = rootId;
        return this;
    }

    public List<String> members() {
        return members;
    }

    public Summary members(List<String> members) {
        this.members.clear();

        if (members != null) {
            this.members.addAll(members);
        }

        return this;
    }

    public String protocol() {
        return protocol;
    }

    public Summary protocol(String protocol) {
        this.protocol = protocol;
        return this;
    }

    public String cloudId() {
        return cloudId;
    }

    public Summary cloudId(String cloudId) {
        this.cloudId = cloudId;
        return this;
    }

    public Date lastOnline() {
        return lastOnline;
    }

    public long lastOnlineTime() {
        if (lastOnline == null) {
            return 0;
        }

        return lastOnline.getTime();
    }

    public String lastOnlineString() {
        if (lastOnline == null) {
            return null;
        }

        return FORMAT.format(lastOnline);
    }

    public Summary lastOnline(Date lastOnline) {
        this.lastOnline = lastOnline;
        return this;
    }

    public Summary lastOnline(long lastOnline) {
        this.lastOnline = new Date(lastOnline);
        return this;
    }

    public Summary lastOnline(String lastOnline) {
        if (lastOnline != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.lastOnline = FORMAT.parse(lastOnline.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("lastOnline parser failed: " + e.getMessage());
                this.lastOnline = null;
            }
        }

        return this;
    }

    public Date lastOffline() {
        return lastOffline;
    }

    public long lastOfflineTime() {
        if (lastOffline == null) {
            return 0;
        }

        return lastOffline.getTime();
    }

    public String lastOfflineString() {
        if (lastOffline == null) {
            return null;
        }

        return FORMAT.format(lastOffline);
    }

    public Summary lastOffline(Date lastOffline) {
        this.lastOffline = lastOffline;
        return this;
    }

    public Summary lastOffline(long lastOffline) {
        this.lastOffline = new Date(lastOffline);
        return this;
    }

    public Summary lastOffline(String lastOffline) {
        if (lastOffline != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.lastOffline = FORMAT.parse(lastOffline.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("lastOffline parser failed: " + e.getMessage());
                this.lastOffline = null;
            }
        }

        return this;
    }

    public boolean change(Summary other) {
        if (this == other) {
            return false;
        }

        boolean typeChanged = changeType(other.type);
        boolean onlineChanged = changeOnline(other.online);
        boolean rootIdChanged = changeRootId(other.rootId);
        boolean parentIdChanged = changeParentId(other.parentId);
        boolean cloudIdChanged = changeCloudId(other.cloudId);
        boolean protocolChanged = changeProtocol(other.protocol);
        boolean membersChanged = changeMembers(other.members);
        boolean lastOnlineChanged = changeLastOnline(other.lastOnlineTime());
        boolean lastOfflineChanged = changeLastOnline(other.lastOfflineTime());

        return typeChanged || onlineChanged || rootIdChanged || parentIdChanged || cloudIdChanged ||
                protocolChanged || membersChanged || lastOnlineChanged || lastOfflineChanged;
    }

    protected boolean changeType(Urn type) {
        if (Objects.equals(this.type, type)) {
            return false;
        }

        this.type = type;
        return true;
    }

    protected boolean changeOnline(boolean online) {
        if (Objects.equals(this.online, online)) {
            return false;
        }

        this.online = online;
        return true;
    }

    protected boolean changeRootId(String rootId) {
        if (Objects.equals(this.rootId, rootId)) {
            return false;
        }

        this.rootId = rootId;
        return true;
    }

    protected boolean changeParentId(String parentId) {
        if (Objects.equals(this.parentId, parentId)) {
            return false;
        }

        this.parentId = parentId;
        return true;
    }

    protected boolean changeCloudId(String cloudId) {
        if (Objects.equals(this.cloudId, cloudId)) {
            return false;
        }

        this.cloudId = cloudId;
        return true;
    }

    protected boolean changeProtocol(String protocol) {
        if (Objects.equals(this.protocol, protocol)) {
            return false;
        }

        this.protocol = protocol;
        return true;
    }

    protected boolean changeMembers(List<String> members) {
        boolean changed = false;

        if (members.size() != this.members.size()) {
            this.members(members);
            changed = true;
        } else {
            for (int i = 0; i < this.members.size(); i++) {
                if (! this.members.get(i).equals(members.get(i))) {
                    this.members.set(i, members.get(i));
                    changed = true;
                }
            }
        }

        return changed;
    }

    protected boolean changeLastOnline(Date lastOnline) {
        if (lastOnline == null) {
            return false;
        }

        return changeLastOnline(lastOnline.getTime());
    }

    protected boolean changeLastOnline(long lastOnline) {
        if (lastOnline == 0) {
            return false;
        }

        if (this.lastOfflineTime() == lastOnline) {
            return false;
        }

        this.lastOnline = new Date(lastOnline);
        return true;
    }

    protected boolean changeLastOffline(Date lastOffline) {
        if (lastOffline == null) {
            return false;
        }

        return changeLastOffline(lastOffline.getTime());
    }

    protected boolean changeLastOffline(long lastOffline) {
        if (lastOffline == 0) {
            return false;
        }

        if (this.lastOfflineTime() == lastOffline) {
            return false;
        }

        this.lastOffline = new Date(lastOffline);
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Summary)) {
            return false;
        }

        Summary summary = (Summary) o;
        return online == summary.online
                && Objects.equals(type, summary.type)
                && Objects.equals(cloudId, summary.cloudId)
                && Objects.equals(protocol,summary.protocol)
                && Objects.equals(parentId, summary.parentId)
                && Objects.equals(rootId, summary.rootId)
                && Objects.equals(members, summary.members)
                && Objects.equals(lastOnline, summary.lastOnline)
                && Objects.equals(lastOffline, summary.lastOffline);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, online, cloudId, protocol, parentId, rootId, members, lastOnline, lastOffline);
    }
}