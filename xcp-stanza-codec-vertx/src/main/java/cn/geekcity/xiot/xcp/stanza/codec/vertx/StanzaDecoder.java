package cn.geekcity.xiot.xcp.stanza.codec.vertx;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;

import java.util.List;

/**
 * @author ouyang
 */
public class StanzaDecoder extends ByteToMessageDecoder {

    private final StanzaCodec codec;

    public StanzaDecoder(StanzaCodec codec) {
        this.codec = codec;
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) {
        JsonObject object;

        try {
            try {
                byte[] b = new byte[in.readableBytes()];
                in.readBytes(b);
                object = new JsonObject(new String(b));
            } catch (DecodeException e) {
                e.printStackTrace();
                return;
            }

//            logger.debug("recv: {}", object.encode());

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