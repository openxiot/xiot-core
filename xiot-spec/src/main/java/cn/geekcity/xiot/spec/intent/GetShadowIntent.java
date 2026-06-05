package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.AbstractStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public class GetShadowIntent extends AbstractIntent {

    private final List<Shadow> shadows = new ArrayList<>();

    public GetShadowIntent(String did) {
        super(did);
    }

    public GetShadowIntent(String did, String token) {
        super(did, token);
    }

    public GetShadowIntent(String did, String token, String cloudId) {
        super(did, token,  cloudId);
    }

    public GetShadowIntent(String did, int status, String description) {
        super(did, status, description);
    }

    public GetShadowIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public GetShadowIntent(String did, Collection<Shadow> shadows) {
        super(did);

        if (shadows != null) {
            this.shadows.addAll(shadows);
        }
    }

    public List<Shadow> shadows() {
        return shadows;
    }

    public GetShadowIntent shadows(Collection<Shadow> shadows) {
        this.shadows.clear();

        if (shadows != null) {
            this.shadows.addAll(shadows);
        }

        return this;
    }

    @Override
    public GetShadowIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public GetShadowIntent description(String description) {
        super.description(description);
        return this;
    }
}
