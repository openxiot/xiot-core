package cn.geekcity.xiot.spec.rule;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.where.Somewhere;
import cn.geekcity.xiot.spec.where.Where;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Rule {

    private static final DateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private String id;
    private String name;
    private Map<String, String> description = new HashMap<>();
    private RuleFormat format = RuleFormat.RDL;
    private RuleContent content;
    private boolean enabled;
    private String actuator;
    private String appId;
    private String ownerId;
    private Date createAt = new Date();
    private Date updateAt = new Date();

    public Rule() {
    }

//    public Rule(Where where) {
//        super(where);
//    }

    public Rule(String id, String name, RuleContent content, boolean enabled) {
        this(id, name, content, enabled, null, null, null, null, null);
    }

//    public Rule(String id, String name, RuleContent content, boolean enabled, Where where) {
//        this(id, name, content, enabled, null, null, null, null, null, where);
//    }

    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator) {
        this(id, name, content, enabled, actuator, null, null, null, null);
    }

//    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator, Where where) {
//        this(id, name, content, enabled, actuator, null, null, null, null, where);
//    }

    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator, Date createAt, Date updateAt) {
        this(id, name, content, enabled, actuator, createAt, updateAt, null, null);
    }

//    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator, Date createAt, Date updateAt, Where where) {
//        this(id, name, content, enabled, actuator, createAt, updateAt, null, null, where);
//    }

    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator, Date createAt, Date updateAt, String appId, String ownerId) {
        this.id = id;
        this.name = name;
        this.content = content;
        this.enabled = enabled;
        this.actuator = actuator;
        this.appId = appId;
        this.ownerId = ownerId;
        this.createAt(createAt);
        this.updateAt(updateAt);
    }

//    public Rule(String id, String name, RuleContent content, boolean enabled, String actuator, Date createAt, Date updateAt, String appId, String ownerId, Where where) {
//        super(where);
//        this.id = id;
//        this.name = name;
//        this.content = content;
//        this.enabled = enabled;
//        this.actuator = actuator;
//        this.appId = appId;
//        this.ownerId = ownerId;
//        this.createAt(createAt);
//        this.updateAt(updateAt);
//    }

    public Rule(AbstractCondition condition, List<AbstractOperation> operations) {
        this.content = new RuleContent(condition, operations);
    }

    public Rule(List<AbstractOperation> operations) {
        this.content = new RuleContent(operations);
    }

    public boolean update(Rule other) {
        boolean changed = false;

        if (other != this) {
            return false;
        }

        if (id == null) {
            return false;
        }

        if (! id.equals(other.id())) {
            return false;
        }

        if (this.name == null) {
            if (other.name() != null) {
                this.name = other.name();
                changed = true;
            }
        } else {
            if (! this.name.equals(other.name())) {
                this.name = other.name();
                changed = true;
            }
        }

        this.description = other.description();

        if (this.content == null) {
            if (other.content() != null) {
                this.content = other.content();
                changed = true;
            }
        } else {
            if (other.content() != null) {
                if (!this.content.toString().equals(other.content().toString())) {
                    this.content = other.content();
                    changed = true;
                }
            } else {
                this.content = other.content();
                changed = true;
            }
        }

        if (this.createAt == null) {
            if (other.createAt() != null) {
                this.createAt = other.createAt();
                changed = true;
            }
        } else {
            if (!this.createAt.equals(other.createAt())) {
                this.createAt = other.createAt();
                changed = true;
            }
        }

        if (this.updateAt != null) {
            if (other.updateAt() != null) {
                this.updateAt = other.updateAt();
                changed = true;
            }
        } else {
            if (!this.updateAt.equals(other.updateAt())) {
                this.updateAt = other.updateAt();
                changed = true;
            }
        }

        if (this.enabled != other.enabled()) {
            this.enabled = other.enabled();
            changed = true;
        }

        if (this.actuator == null) {
            if (other.actuator() != null) {
                this.actuator = other.actuator();
                changed = true;
            }
        } else {
            if (! this.actuator.equals(other.actuator())) {
                this.actuator = other.actuator();
                changed = true;
            }
        }

        if (this.appId == null) {
            if (other.appId() != null) {
                this.appId = other.appId();
                changed = true;
            }
        } else {
            if (! this.appId.equals(other.appId())) {
                this.appId = other.appId();
                changed = true;
            }
        }

        if (this.ownerId == null) {
            if (other.ownerId() != null) {
                this.ownerId = other.ownerId();
                changed = true;
            }
        } else {
            if (! this.ownerId.equals(other.ownerId())) {
                this.ownerId = other.ownerId();
                changed = true;
            }
        }

        return changed;
    }

    public String id() {
        return this.id;
    }

    public Rule id(String id) {
        this.id = id;
        return this;
    }

    public String name() {
        return this.name;
    }

    public Rule name(String name) {
        this.name = name;
        return this;
    }

    public Map<String, String> description() {
        return this.description;
    }

    public Rule description(Map<String, String> description) {
        if (description != null) {
            this.description = description;
        }
        return this;
    }

    public RuleType type() {
        if (content.trigger() == null) {
            return RuleType.MANUAL;
        }

        return RuleType.AUTOMATION;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public Rule enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public String actuator() {
        return actuator;
    }

    public Rule actuator(String actuator) {
        this.actuator = actuator;
        return this;
    }

    public Rule format(RuleFormat format) {
        this.format = format;
        return this;
    }

    public RuleFormat format() {
        return format;
    }

    public RuleContent content() {
        return this.content;
    }

    public Rule content(RuleContent content) {
        this.content = content;
        return this;
    }

    public String appId() {
        return this.appId;
    }

    public Rule appId(String appId) {
        this.appId = appId;
        return this;
    }

    public String ownerId() {
        return this.ownerId;
    }

    public Rule ownerId(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public Date updateAt() {
        return updateAt;
    }

    public long updateAtTime() {
        if (updateAt == null) {
            return 0;
        }

        return updateAt.getTime();
    }

    public String updateAtString() {
        if (updateAt == null) {
            return null;
        }

        return FORMAT.format(updateAt);
    }

    public Rule updateAt(Date updateAt) {
        this.updateAt = updateAt;
        return this;
    }

    public Rule updateAt(long updateAt) {
        if (updateAt != 0) {
            this.updateAt = new Date(updateAt);
        }

        return this;
    }

    public Rule updateAt(String updateAt) {
        if (updateAt != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.updateAt = FORMAT.parse(updateAt.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("updateAt parser failed: " + e.getMessage());
                this.updateAt = null;
            }
        }

        return this;
    }

    public Date createAt() {
        return createAt;
    }

    public long createAtTime() {
        if (createAt == null) {
            return 0;
        }

        return createAt.getTime();
    }

    public String createAtString() {
        if (createAt == null) {
            return null;
        }

        return FORMAT.format(createAt);
    }

    public void createAt(Date createAt) {
        this.createAt = createAt;
    }

    public Rule createAt(long createAt) {
        if (createAt != 0) {
            this.createAt = new Date(createAt);
        }

        return this;
    }

    public Rule createAt(String createAt) {
        if (createAt != null) {
            try {
                // 从SQL里读取的timestamp字段值，中间有一个字符T，需要替换掉。
                this.createAt = FORMAT.parse(createAt.replace("T", " "));
            } catch (ParseException e) {
                System.out.println("createAt parser failed: " + e.getMessage());
                this.createAt = null;
            }
        }

        return this;
    }
}