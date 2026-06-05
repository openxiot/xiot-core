import {StanzaCodec, XcpControllerBase} from "@gkct/xiot-core-xcp-ts";

export default class XcpControllerImpl extends XcpControllerBase {

  constructor(stanzaCodec: StanzaCodec) {
    super(stanzaCodec);
  }

  protected override createWebSocket(url: string): any {
    return new WebSocket(url);
  }
}
