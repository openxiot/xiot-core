package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.status.AbstractStatus;
import cn.geekcity.xiot.spec.summary.Summary;

/**
 * @author ouyang
 */
public class GetSummaryIntent extends AbstractIntent {

    private Summary summary;

    public GetSummaryIntent(String did) {
        super(did);
    }

    public GetSummaryIntent(String did, String token) {
        super(did, token);
    }

    public GetSummaryIntent(String did, String token, String platformId) {
        super(did, token, platformId);
    }

    public GetSummaryIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public GetSummaryIntent(String did, int status, String description) {
        super(did, status, description);
    }

    public GetSummaryIntent(String did, Summary summary) {
        super(did);
        this.summary = summary;
    }

    public Summary summary() {
        return summary;
    }

    public GetSummaryIntent summary(Summary summary) {
        this.summary = summary;
        return this;
    }

    @Override
    public GetSummaryIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public GetSummaryIntent description(String description) {
        super.description(description);
        return this;
    }

//    public String getLastEndpoint() {
//        if (summary().dependencies() != null) {
//            int count = summary().dependencies().size() ;
//            if (count > 0) {
//                return summary().dependencies().get(count - 1);
//            }
//        }
//
//        return this.did();
//    }
}
