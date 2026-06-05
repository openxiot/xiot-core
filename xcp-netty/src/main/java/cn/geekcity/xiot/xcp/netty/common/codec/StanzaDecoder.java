package cn.geekcity.xiot.xcp.netty.common.codec;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.json.JSONObject;

import java.util.List;

/**
 * @author ouyang
 */
public class StanzaDecoder extends ByteToMessageDecoder {

    private final StanzaCodec codec;

    /**
     * StanzaDecoder
     * @param codec codec
     */
    public StanzaDecoder(StanzaCodec codec) {
        this.codec = codec;
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) throws Exception {
        JSONObject object;

        try {
            byte[] b = new byte[in.readableBytes()];
            in.readBytes(b);
            object = new JSONObject(new String(b));

//            System.out.println("recv: " + object);

            try {
                out.add(codec.decode(object));
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}