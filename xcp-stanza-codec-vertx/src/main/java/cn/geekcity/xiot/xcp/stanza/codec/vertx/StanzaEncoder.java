package cn.geekcity.xiot.xcp.stanza.codec.vertx;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import io.vertx.core.json.JsonObject;

import java.util.List;

/**
 * @author ouyang
 */
@ChannelHandler.Sharable
public class StanzaEncoder extends MessageToMessageEncoder<IQ> {

    private static StanzaEncoder INSTANCE;
    private static final Object OBJECT = new Object();
    private final StanzaCodec codec;

    public static StanzaEncoder getInstance(StanzaCodec codec) {
        synchronized (OBJECT) {
            if (INSTANCE == null) {
                INSTANCE = new StanzaEncoder(codec);
            }

            return INSTANCE;
        }
    }

    private StanzaEncoder(StanzaCodec codec) {
        this.codec = codec;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, IQ msg, List<Object> out) throws Exception {
        out.add(doEncode(ctx.alloc(), msg));
    }

    private ByteBuf doEncode(ByteBufAllocator allocator, IQ message) {
        JsonObject object = codec.encode(message);
//        logger.debug("send: {}", object.encode());
        byte[] bytes = object.toBuffer().getBytes();
        ByteBuf buf = allocator.buffer(bytes.length);
        buf.writeBytes(bytes);
        return buf;
    }
}