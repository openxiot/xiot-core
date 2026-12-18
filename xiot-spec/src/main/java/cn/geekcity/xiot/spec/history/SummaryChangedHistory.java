package cn.geekcity.xiot.spec.history;

import cn.geekcity.xiot.spec.summary.Summary;

/**
 * 一条摘要变更记录：timestamp + 该时刻的完整 {@link Summary} 快照
 * （type/online/cloudId/protocol/parentId/rootId/members/lastOnline/lastOffline）。
 *
 * @author ouyang
 */
public class SummaryChangedHistory {

    /** 记录时间（epoch 毫秒） */
    private Long timestamp;
    /** 该时刻的设备摘要快照 */
    private Summary summary;

    public SummaryChangedHistory(Long timestamp, Summary summary) {
        this.timestamp = timestamp;
        this.summary = summary;
    }

    public Long timestamp() {
        return timestamp;
    }

    public SummaryChangedHistory timestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public Summary summary() {
        return summary;
    }

    public SummaryChangedHistory summary(Summary summary) {
        this.summary = summary;
        return this;
    }
}
