package cn.geekcity.xiot.spec.device;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;

import java.util.List;
import java.util.Objects;

/**
 * @author ouyang
 */
public class Device {

    protected String did;
    protected String token;
    protected Summary summary;
    protected Somewhere somewhere;

    public Device(String did) {
        this.did = did;
    }

    public Device(String did, Summary summary) {
        this.did = did;
        this.summary = summary;
    }

    public Device(String did, Somewhere somewhere) {
        this.did = did;
        this.somewhere = somewhere;
    }

    public Device(String did, String token, Summary summary) {
        this.did = did;
        this.token = token;
        this.summary = summary;
    }

    public Device(String did, String token, Summary summary, Somewhere somewhere) {
        this.did = did;
        this.token = token;
        this.summary = summary;
        this.somewhere = somewhere;
    }

    public Device(String did, Summary summary, Somewhere somewhere) {
        this.did = did;
        this.summary = summary;
        this.somewhere = somewhere;
    }

    public Device(
            String did,
            String type,
            boolean online,
            String protocol,
            String parentId,
            String rootId
    ) {
        this.did = did;
        this.summary = new Summary(type, online, protocol, parentId, rootId);
    }

    public Device(
            String did,
            String type,
            boolean online,
            String protocol,
            String parentId,
            String rootId,
            List<String> members
    ) {
        this.did = did;
        this.summary = new Summary(type, online, protocol, parentId, rootId, members);
    }

    public Device(
            String did,
            String type,
            boolean online,
            String protocol,
            String parentId,
            String rootId,
            String[] members
    ) {
        this.did = did;
        this.summary = new Summary(type, online, protocol, parentId, rootId, members);
    }

    public Device(
            String did,
            Urn type,
            boolean online,
            String protocol,
            String parentId,
            String rootId,
            List<String> members
    ) {
        this.did = did;
        this.summary = new Summary(type, online, protocol, parentId, rootId, members);
    }

    public Device(
            String did,
            Urn type,
            boolean online,
            String protocol,
            String parentId,
            String rootId,
            String[] members
    ) {
        this.did = did;
        this.summary = new Summary(type, online, protocol, parentId, rootId, members);
    }

    public String did() {
        return did;
    }

    public Device did(String did) {
        this.did = did;
        return this;
    }

    public Summary summary() {
        return summary;
    }

    public Device summary(Summary summary) {
        this.summary = summary;
        return this;
    }

    public String token() {
        return token;
    }

    public Device token(String token) {
        this.token = token;
        return this;
    }

    public Somewhere somewhere() {
        return somewhere;
    }

    public Device somewhere(Somewhere somewhere) {
        this.somewhere = somewhere;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Device)) {
            return false;
        }

        Device device = (Device) o;
        return Objects.equals(did, device.did)
                && Objects.equals(token, device.token)
                && Objects.equals(summary, device.summary)
                && Objects.equals(somewhere, device.somewhere);
    }

    @Override
    public int hashCode() {
        return Objects.hash(did, token, summary, somewhere);
    }
}